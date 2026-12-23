package app.folderfactory;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Debug log as UTF-8 text files in the app's data folder; {@link LogRules} decides when it is active.
 * One file per app start (only if logging is active) and one per folder job that starts while logging is active.
 * Log lines are English so that logs stay comparable in every interface language. Nothing is uploaded.
 */
final class RunLog {
    private static final int MAX_FILES = 100;
    private static final long MAX_AGE_MS = 30 * LogRules.DAY_MS;
    private static final String PREFIX = "FolderFactory_", JOB_PREFIX = "FolderFactory_job_";
    private static final DateTimeFormatter FILE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss-SSS", Locale.ROOT);
    private static final DateTimeFormatter LINE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS", Locale.ROOT);

    private final Path folder;
    private final Settings settings;
    private final long firstStart, startWall = System.currentTimeMillis(), startNanos = System.nanoTime();
    private Path session;

    RunLog(Path folder, Settings settings) {
        this.folder = folder;
        this.settings = settings;
        if (settings.number("firstStart", 0) <= 0) settings.put("firstStart", startWall);
        firstStart = settings.number("firstStart", startWall);
        try { Files.createDirectories(folder); } catch (IOException ex) { ex.printStackTrace(); }
        cleanup();
    }

    // ----- Rules -----

    int windowMinutes() {
        int value = (int) settings.number("logMinutesAfterStart", LogRules.DEFAULT_WINDOW_MINUTES);
        return LogRules.validWindow(value) ? value : LogRules.DEFAULT_WINDOW_MINUTES;
    }

    synchronized void setWindowMinutes(int minutes) {
        if (!LogRules.validWindow(minutes)) return;
        settings.put("logMinutesAfterStart", minutes);
        app("Logging period after start set to " + (minutes == LogRules.PERMANENT ? "permanent" : minutes + " min"));
    }

    boolean instant() { return settings.is("logInstant", false); }

    synchronized void setInstant(boolean on) {
        if (!on) app("Instant logging switched off");
        settings.put("logInstant", on ? true : null);
        if (on) app("Instant logging switched on");
    }

    int reason() {
        return LogRules.reason(System.currentTimeMillis(), firstStart, instant(), windowMinutes(), (System.nanoTime() - startNanos) / 1_000_000);
    }

    /** End of the current logging period for {@link LogRules#FIRST_DAY} and {@link LogRules#AFTER_START}. */
    long activeUntil() {
        return switch (reason()) {
            case LogRules.FIRST_DAY -> firstStart + LogRules.DAY_MS;
            case LogRules.AFTER_START -> startWall + windowMinutes() * 60000L;
            default -> 0;
        };
    }

    // ----- Writing -----

    /** Writes one line to the log of this app start, if logging is active. */
    synchronized void app(String line) {
        if (reason() == LogRules.OFF) return;
        try {
            String text = stamp() + " | " + line + System.lineSeparator();
            if (session == null) {
                session = folder.resolve(PREFIX + FILE_TIME.format(LocalDateTime.now()) + ".txt");
                text = header("app start") + text;
            }
            Files.writeString(session, text, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ex) { ex.printStackTrace(); }
    }

    void error(String where, Throwable error) {
        StringWriter trace = new StringWriter();
        error.printStackTrace(new PrintWriter(trace, true));
        app(where + " error: " + trace.toString().stripTrailing());
    }

    /** Opens a log for one folder job, or returns null if logging is not active now. */
    synchronized Job job() {
        if (reason() == LogRules.OFF) return null;
        try { return new Job(folder.resolve(JOB_PREFIX + FILE_TIME.format(LocalDateTime.now()) + ".txt"), header("folder job")); }
        catch (IOException ex) { error("Job log", ex); return null; }
    }

    /** The log of one job. It is written until the job ends, even if the logging period is over by then. */
    static final class Job {
        private final Path file;
        private final BufferedWriter out;
        private long lastFlush;

        private Job(Path file, String header) throws IOException {
            this.file = file;
            out = Files.newBufferedWriter(file);
            out.write(header);
            out.flush();
        }

        synchronized void line(String line) {
            try {
                out.write(stamp() + " | " + line + System.lineSeparator());
                long now = System.nanoTime();
                if (now - lastFlush >= 500_000_000) { out.flush(); lastFlush = now; }
            } catch (IOException ignored) { /* a full disk must not stop the job */ }
        }

        synchronized void close() { try { out.close(); } catch (IOException ignored) { /* nothing left to do */ } }

        String name() { return file.getFileName().toString(); }
    }

    private static String reasonText(int reason) {
        return switch (reason) {
            case LogRules.INSTANT -> "instant logging switched on manually";
            case LogRules.ALWAYS -> "permanent logging";
            case LogRules.FIRST_DAY -> "first 24 hours after installation";
            case LogRules.AFTER_START -> "logging period after app start";
            default -> "off";
        };
    }

    private String header(String kind) {
        int minutes = windowMinutes();
        return String.join(System.lineSeparator(), Main.NAME + " debug log (" + kind + ")",
            "App: version " + Main.VERSION + ", desktop edition",
            "System: " + System.getProperty("os.name") + " " + System.getProperty("os.version") + " " + System.getProperty("os.arch") + ", Java " + System.getProperty("java.version"),
            "Interface language: " + settings.get("language", Texts.DEFAULT),
            "Logging: " + reasonText(reason()) + ", period after start: " + (minutes == LogRules.PERMANENT ? "permanent" : minutes + " min"),
            "----------------------------------------", "");
    }

    private static String stamp() { return LINE_TIME.format(LocalDateTime.now()); }

    // ----- Files -----

    /** This app start's log file, or null if nothing was written yet. */
    synchronized Path current() { return session != null && Files.isRegularFile(session) ? session : null; }

    /** All logs, newest first. */
    List<Path> files() {
        try (var all = Files.list(folder)) {
            return all.filter(f -> f.toString().endsWith(".txt") && Files.isRegularFile(f)).sorted((a, b) -> time(b).compareTo(time(a))).toList();
        } catch (IOException ex) { return List.of(); }
    }

    /** The start time is part of the name. */
    static String time(Path file) { return file.getFileName().toString().replace(JOB_PREFIX, "").replace(PREFIX, ""); }

    static boolean isJob(Path file) { return file.getFileName().toString().startsWith(JOB_PREFIX); }

    synchronized int deleteAll() {
        int count = 0;
        for (Path file : files()) try { Files.delete(file); count++; } catch (IOException ex) { ex.printStackTrace(); }
        session = null;
        return count;
    }

    private void cleanup() {
        List<Path> files = files();
        long limit = System.currentTimeMillis() - MAX_AGE_MS;
        for (int i = 0; i < files.size(); i++) try {
            if (i >= MAX_FILES || Files.getLastModifiedTime(files.get(i)).toMillis() < limit) Files.delete(files.get(i));
        } catch (IOException ignored) { /* tried again at the next start */ }
    }
}
