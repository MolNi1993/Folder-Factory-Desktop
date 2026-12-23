package app.folderfactory;

import java.io.IOException;

/** An expected failure whose explanation is shown to the user in the current interface language. */
final class UserException extends IOException {
    final transient Msg msg;

    UserException(String key, Object... args) {
        super(new Msg(key, args).render(Texts.ENGLISH));
        msg = new Msg(key, args);
    }

    /** The explanation of a list that cannot be turned into folders. */
    static Msg explain(PlanException ex) {
        return switch (ex.code) {
            case PlanException.TOO_MANY_FOLDERS -> new Msg("err_too_many");
            case PlanException.TOO_MANY_TARGETS -> new Msg("err_too_many_targets");
            case PlanException.INVALID_NAME -> new Msg(Dirs.WINDOWS ? "err_invalid_name_windows" : "err_invalid_name", ex.name);
            case PlanException.NEED_MAIN_FOLDERS -> new Msg("err_need_main");
            case PlanException.MISSING_PARENT -> new Msg("err_missing_parent", ex.level);
            case PlanException.SELECTION_GONE -> new Msg("err_selection_gone", ex.level);
            default -> new Msg("err_invalid_job");
        };
    }

    /** The system's own description of an error; for many file errors Java's message is only the path. */
    static String describe(Throwable error) { return error.getMessage() == null ? error.toString() : error.getClass().getSimpleName() + ": " + error.getMessage(); }
}
