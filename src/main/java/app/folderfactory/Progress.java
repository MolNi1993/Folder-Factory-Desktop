package app.folderfactory;

import java.util.Locale;

/** Progress arithmetic shared by the window, the notification area and the tests. */
public final class Progress {
    /** Remaining time is shown only after this much work time, so the first estimate is not wild. */
    public static final long MIN_ELAPSED_FOR_ESTIMATE_MS = 1500;

    private Progress() {}

    public static int percent(int done, int total) {
        if (total <= 0) return 0;
        return (int) Math.min(100, Math.max(0, done * 100L / total));
    }

    public static int permille(int done, int total) {
        if (total <= 0) return 0;
        return (int) Math.min(1000, Math.max(0, done * 1000L / total));
    }

    /** Linear estimate of the remaining time in milliseconds, or -1 while no estimate is possible. */
    public static long remaining(long elapsedMs, int done, int total) {
        if (done <= 0 || total <= done || elapsedMs < MIN_ELAPSED_FOR_ESTIMATE_MS) return -1;
        return elapsedMs * (total - done) / done;
    }

    /** m:ss below one hour, otherwise h:mm:ss. */
    public static String duration(long ms, Locale locale) {
        long seconds = Math.max(0, ms) / 1000;
        long h = seconds / 3600, m = (seconds % 3600) / 60, s = seconds % 60;
        return h > 0 ? String.format(locale, "%d:%02d:%02d", h, m, s) : String.format(locale, "%d:%02d", m, s);
    }
}
