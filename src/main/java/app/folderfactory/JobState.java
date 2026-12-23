package app.folderfactory;

import java.util.Locale;

/** State of the current or last folder job. The worker thread writes it, the window reads it. */
final class JobState {
    enum Result { NONE, DONE, CANCELLED, ERROR, INTERRUPTED }

    private boolean running;
    private int total, done, created, existing, failed;
    private long started, finished;
    private Result result = Result.NONE;
    /** A {@link Msg}, or a text from the system. */
    private Object detail;

    private static long now() { return System.nanoTime() / 1_000_000; }

    synchronized void start(int jobTotal) {
        clear();
        running = true;
        total = jobTotal;
        started = now();
    }

    synchronized void progress(FolderExecutor.Stats stats) {
        done = stats.done;
        created = stats.created;
        existing = stats.existing;
        failed = stats.failed;
    }

    synchronized void finish(Result finalResult, Object finalDetail) {
        running = false;
        result = finalResult;
        detail = finalDetail;
        finished = now();
    }

    synchronized void interrupted() { clear(); result = Result.INTERRUPTED; }

    synchronized void clear() {
        running = false;
        total = done = created = existing = failed = 0;
        started = finished = 0;
        result = Result.NONE;
        detail = null;
    }

    synchronized Snapshot snapshot() {
        return new Snapshot(running, total, done, created, existing, failed, started == 0 ? 0 : (running ? now() : finished) - started, result, detail);
    }

    record Snapshot(boolean running, int total, int done, int created, int existing, int failed, long elapsed, Result result, Object detail) {
        int percent() { return Progress.percent(done, total); }

        /** "37 % · 370 / 1000" */
        String progressLine(Texts texts) { return String.format(texts.locale(), "%d %% · %d / %d", percent(), done, total); }

        private String remaining(Texts texts) {
            long ms = Progress.remaining(elapsed, done, total);
            return ms < 0 ? texts.get("time_estimating") : duration(ms, texts.locale());
        }

        String timeLine(Texts texts) {
            String time = duration(elapsed, texts.locale());
            return running ? texts.get("time_line", time, remaining(texts)) : texts.get("duration_line", time);
        }

        /** For the notification area. */
        String shortLine(Texts texts) { return texts.get("notif_progress", percent(), done, total, remaining(texts)); }

        private static String duration(long ms, Locale locale) { return Progress.duration(ms, locale); }

        String detailText(Texts texts) { return detail instanceof Msg msg ? msg.render(texts) : String.valueOf(detail); }

        /** The result of the last job, or null if there is none. */
        String resultLine(Texts texts) {
            return switch (result) {
                case NONE -> null;
                case DONE -> texts.get("result_done", created, existing, failed);
                case CANCELLED -> texts.get("result_cancelled", created, existing, failed);
                case ERROR -> texts.get("result_error", detailText(texts));
                case INTERRUPTED -> texts.get("result_interrupted");
            };
        }
    }
}
