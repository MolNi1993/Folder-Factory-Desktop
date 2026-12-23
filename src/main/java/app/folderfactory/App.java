package app.folderfactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** The state of the app and the job that runs in its own thread, independent of any window. */
final class App {
    final Dirs dirs;
    final Settings settings;
    /** The folder lists and selections, kept for the next start. */
    final Settings lists;
    final RunLog log;
    final JobState job = new JobState();
    volatile Texts texts;
    private volatile Path destination;
    private volatile boolean cancel;
    private volatile Thread worker;

    App(Dirs dirs) {
        this.dirs = dirs;
        try { Files.createDirectories(dirs.cache); } catch (IOException ex) { ex.printStackTrace(); }
        System.setProperty("pdfbox.fontcache", dirs.cache.toString()); // otherwise PDFBox writes a file into the home folder
        settings = new Settings(dirs.data, "settings.properties");
        lists = new Settings(dirs.data, "lists.properties");
        texts = new Texts(settings.get("language", Texts.DEFAULT));
        log = new RunLog(dirs.logs(), settings);
        destination = settings.path("destination");
        log.app("App started; language " + texts.language.code() + "; destination " + (destination == null ? "not chosen" : destination));
        if (settings.is("running", false)) {
            job.interrupted();
            settings.put("running", null);
            log.app("The previous job ended unexpectedly");
        }
    }

    // ----- Settings -----

    void setLanguage(String code) {
        texts = new Texts(code);
        settings.putAll("language", code, "languageChosen", true);
        log.app("Interface language: " + code);
    }

    boolean needsLanguageChoice() { return !settings.is("languageChosen", false); }

    /** The folder in which the main folders are created, or null if none was chosen yet. */
    Path destination() { return destination; }

    void setDestination(Path folder) {
        destination = folder;
        settings.put("destination", folder);
        if (folder != null) log.app("Destination folder chosen: " + folder);
    }

    // ----- Job -----

    boolean isRunning() { return job.snapshot().running(); }

    /** Checks the lists and starts the job in its own thread. */
    synchronized void start(String[][] names, List<Set<String>> targets) throws PlanException {
        if (isRunning() || destination == null) return;
        FolderPlan plan = FolderPlan.build(names, targets, NameRules.CURRENT);
        Path target = destination;
        cancel = false;
        job.start(plan.total);
        settings.put("running", true);
        RunLog.Job jobLog = log.job();
        log.app("Job started: " + plan.total + " folders" + (jobLog == null ? "" : "; job log " + jobLog.name()));
        worker = new Thread(() -> work(plan, target, jobLog), "folder-worker");
        worker.start();
    }

    private void work(FolderPlan plan, Path target, RunLog.Job jobLog) {
        JobState.Result result;
        Object detail = null;
        try (KeepAwake _ = new KeepAwake(log)) {
            if (jobLog != null) jobLog.line("Job: " + plan.total + " folders over up to five levels; destination: " + target);
            if (!Files.isDirectory(target)) throw new UserException("err_folder_gone");
            FolderExecutor.Stats stats = new FolderExecutor<Path>().execute(plan, target, App::ensure, () -> cancel, (now, path, outcome) -> {
                if (jobLog != null) jobLog.line(outcome + ": " + path);
                job.progress(now);
            });
            result = stats.cancelled ? JobState.Result.CANCELLED : JobState.Result.DONE;
        } catch (UserException ex) {
            result = JobState.Result.ERROR;
            detail = ex.msg;
        } catch (Throwable ex) {
            log.error("Job", ex);
            result = JobState.Result.ERROR;
            detail = UserException.describe(ex);
        }
        job.finish(result, detail);
        settings.put("running", null);
        JobState.Snapshot end = job.snapshot();
        String summary = switch (result) {
            case DONE -> "Finished";
            case CANCELLED -> "Cancelled";
            default -> "Stopped by error: " + end.detailText(Texts.ENGLISH);
        } + ": " + end.created() + " created, " + end.existing() + " already existed, " + end.failed() + " errors, "
            + end.done() + " / " + end.total() + " processed in " + Progress.duration(end.elapsed(), Locale.ROOT);
        if (jobLog != null) { jobLog.line(summary); jobLog.close(); }
        log.app(summary);
    }

    /** Creates a folder or finds the existing one. Nothing is ever overwritten. */
    static FolderExecutor.Result<Path> ensure(Path parent, String name) throws IOException {
        Path folder = parent.resolve(name);
        try {
            Files.createDirectory(folder);
            return new FolderExecutor.Result<>(folder, true);
        } catch (IOException ex) {
            // Asking afterwards also covers systems that report "access denied" for a folder that is already there.
            if (Files.isDirectory(folder)) return new FolderExecutor.Result<>(folder, false);
            if (Files.exists(folder)) throw new IOException("name is taken by a file", ex);
            throw new IOException(UserException.describe(ex), ex);
        }
    }

    void cancel() {
        if (!isRunning()) return;
        log.app("Cancel requested");
        cancel = true;
    }

    void awaitWorker(long millis) {
        Thread thread = worker;
        if (thread != null) try { thread.join(millis); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
    }
}
