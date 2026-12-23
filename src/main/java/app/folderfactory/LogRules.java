package app.folderfactory;

/** Rules that decide whether the debug log is active. */
public final class LogRules {
    public static final long DAY_MS = 24L * 60 * 60 * 1000;
    /** Window value meaning "log after every start, permanently". */
    public static final int PERMANENT = -1;
    public static final int DEFAULT_WINDOW_MINUTES = 1;
    public static final int MAX_WINDOW_MINUTES = 100000;

    public static final int OFF = 0;
    public static final int INSTANT = 1;
    public static final int ALWAYS = 2;
    public static final int FIRST_DAY = 3;
    public static final int AFTER_START = 4;

    private LogRules() {}

    /**
     * @param now               current wall-clock time
     * @param firstInstall      wall-clock time of the first start (0 if unknown)
     * @param instant           manual instant logging, stays on until switched off
     * @param windowMinutes     minutes logged after every app start, or {@link #PERMANENT}
     * @param sinceAppStartMs   time since the app was started
     */
    public static int reason(long now, long firstInstall, boolean instant, int windowMinutes, long sinceAppStartMs) {
        if (instant) return INSTANT;
        if (windowMinutes == PERMANENT) return ALWAYS;
        if (firstInstall > 0 && now >= firstInstall && now < firstInstall + DAY_MS) return FIRST_DAY;
        if (windowMinutes > 0 && sinceAppStartMs < windowMinutes * 60000L) return AFTER_START;
        return OFF;
    }

    public static boolean validWindow(int minutes) {
        return minutes == PERMANENT || (minutes >= 1 && minutes <= MAX_WINDOW_MINUTES);
    }
}
