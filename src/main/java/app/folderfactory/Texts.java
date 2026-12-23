package app.folderfactory;

import java.awt.ComponentOrientation;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

/** The interface texts of one language. All languages are listed in {@link #LANGUAGES}. */
final class Texts {
    record Language(String code, String nativeName) {
        Locale locale() { return "zh".equals(code) ? Locale.SIMPLIFIED_CHINESE : Locale.of(code); }
        @Override public String toString() { return nativeName; }
    }

    static final List<Language> LANGUAGES = List.of(
            new Language("en", "English"), new Language("de", "Deutsch"), new Language("zh", "中文（简体）"),
            new Language("hi", "हिन्दी"), new Language("es", "Español"), new Language("fr", "Français"),
            new Language("ar", "العربية"), new Language("bn", "বাংলা"), new Language("pt", "Português"),
            new Language("ru", "Русский"), new Language("ur", "اردو"));
    static final String DEFAULT = "en";
    /** Used for logs, so that bug reports look the same in every language. */
    static final Texts ENGLISH = new Texts("en");

    final Language language;
    private final Locale locale;
    private final Properties values = new Properties();

    Texts(String code) {
        language = language(code);
        locale = language.locale();
        try (var in = Texts.class.getResourceAsStream("strings/" + language.code() + ".properties")) {
            if (in == null) throw new IllegalStateException("Texts missing: " + language.code());
            values.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException ex) { throw new UncheckedIOException(ex); }
    }

    static Language language(String code) {
        for (Language l : LANGUAGES) if (l.code().equals(code)) return l;
        return LANGUAGES.getFirst();
    }

    String get(String key, Object... args) {
        String value = values.getProperty(key);
        if (value == null) throw new IllegalArgumentException("Unknown text: " + key);
        if (args.length == 0) return value;
        Object[] shown = args.clone();
        // In Arabic and Urdu, names and paths need isolation marks, or their parts end up in the wrong order.
        if (!orientation().isLeftToRight()) for (int i = 0; i < shown.length; i++) if (!(shown[i] instanceof Number)) shown[i] = "\u2068" + shown[i] + "\u2069";
        return String.format(locale, value, shown);
    }

    Locale locale() { return locale; }

    ComponentOrientation orientation() { return ComponentOrientation.getOrientation(locale); }
}
