package app.folderfactory;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/** Which folder names the operating system accepts. Checked before a job starts, so that no job fails halfway because of a name. */
public enum NameRules {
    WINDOWS {
        /** Device names are reserved in every folder, also with an extension. */
        private static final Pattern RESERVED = Pattern.compile("(?i)(CON|PRN|AUX|NUL|CONIN\\$|CONOUT\\$|(COM|LPT)[0-9\u00b9\u00b2\u00b3]) *(\\..*)?");
        private static final Pattern FORBIDDEN = Pattern.compile("[<>:\"|?*]");

        @Override boolean invalidHere(String name) {
            return name.endsWith(".") || name.endsWith(" ") || FORBIDDEN.matcher(name).find() || RESERVED.matcher(name).matches();
        }
    },
    LINUX {
        /** File systems count bytes: a Latin letter needs one, a Cyrillic letter two and a Chinese character three. */
        @Override boolean invalidHere(String name) { return name.getBytes(StandardCharsets.UTF_8).length > 255; }
    };

    public static final NameRules CURRENT = Dirs.WINDOWS ? WINDOWS : LINUX;
    private static final Pattern CONTROL = Pattern.compile("\\p{Cntrl}");

    abstract boolean invalidHere(String name);

    public boolean invalid(String name) {
        return name.equals(".") || name.equals("..") || name.contains("/") || name.contains("\\")
            || name.length() > 240 || CONTROL.matcher(name).find() || invalidHere(name);
    }
}
