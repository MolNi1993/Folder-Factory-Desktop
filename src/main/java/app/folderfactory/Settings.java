package app.folderfactory;

import java.io.IOException;
import java.io.Reader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.Properties;

/** Values that are kept for the next start, stored in a UTF-8 text file. Safe to use from every thread. */
final class Settings {
    private final Path file;
    private final Properties values = new Properties();

    Settings(Path folder, String name) {
        file = folder.resolve(name);
        try { Files.createDirectories(folder); } catch (IOException ex) { ex.printStackTrace(); }
        if (Files.isRegularFile(file)) try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) { values.load(in); }
        catch (IOException | IllegalArgumentException ex) { ex.printStackTrace(); }
    }

    synchronized String get(String key) { return values.getProperty(key); }
    synchronized String get(String key, String fallback) { return values.getProperty(key, fallback); }
    synchronized boolean is(String key, boolean fallback) { String v = get(key); return v == null ? fallback : Boolean.parseBoolean(v); }

    synchronized long number(String key, long fallback) {
        try { return Long.parseLong(get(key, "")); } catch (NumberFormatException ex) { return fallback; }
    }

    synchronized Path path(String key) {
        String v = get(key);
        try { return v == null ? null : Path.of(v); } catch (RuntimeException ex) { return null; }
    }

    /** Stores one value; null removes it. */
    synchronized void put(String key, Object value) { set(key, value); save(); }

    /** Stores several values at once: key, value, key, value … */
    synchronized void putAll(Object... pairs) {
        for (int i = 0; i < pairs.length; i += 2) set((String) pairs[i], pairs[i + 1]);
        save();
    }

    private void set(String key, Object value) { if (value == null) values.remove(key); else values.setProperty(key, value.toString()); }

    /** Replaces the whole content; nothing is written if it stays the same. */
    synchronized void replace(Map<String, String> content) {
        if (values.equals(content)) return;
        values.clear();
        values.putAll(content);
        save();
    }

    private void save() {
        Path next = file.resolveSibling(file.getFileName() + ".new");
        try {
            StringWriter text = new StringWriter();
            values.store(text, "Folder Factory");
            Files.writeString(next, text.toString(), StandardCharsets.UTF_8);
            Files.move(next, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) { ex.printStackTrace(); }
    }
}
