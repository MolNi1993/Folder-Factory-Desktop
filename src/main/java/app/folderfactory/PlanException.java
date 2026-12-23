package app.folderfactory;

/** A folder plan that cannot be executed. The code selects the translated message shown to the user. */
public final class PlanException extends IllegalArgumentException {
    public static final int TOO_MANY_FOLDERS = 1;
    public static final int TOO_MANY_TARGETS = 2;
    public static final int INVALID_NAME = 3;
    public static final int NEED_MAIN_FOLDERS = 4;
    public static final int MISSING_PARENT = 5;
    public static final int SELECTION_GONE = 6;
    public static final int INVALID_JOB = 7;

    public final int code;
    /** Offending folder name for {@link #INVALID_NAME}, otherwise empty. */
    public final String name;
    /** One-based level for {@link #MISSING_PARENT} and {@link #SELECTION_GONE}, otherwise 0. */
    public final int level;

    PlanException(int code, String name, int level, String message) {
        super(message);
        this.code = code;
        this.name = name == null ? "" : name;
        this.level = level;
    }
}
