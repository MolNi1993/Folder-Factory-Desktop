package app.folderfactory;

import java.awt.EventQueue;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/** Entry point. A folder on the command line becomes the destination, a list file fills the main folders. */
public final class Main {
    static final String NAME = "Folder Factory", VERSION = version();
    /** Holds the lock of this process as long as it lives. */
    private static SingleInstance instance;

    private Main() {}

    private static String version() {
        Properties build = new Properties();
        try (var in = Main.class.getResourceAsStream("build.properties")) { build.load(in); }
        catch (IOException ex) { throw new UncheckedIOException(ex); }
        return build.getProperty("version");
    }

    public static void main(String[] args) throws IOException {
        if (args.length == 1 && args[0].equals("--version")) { System.out.println(NAME + " " + VERSION); return; }
        List<String> files = new ArrayList<>();
        for (String arg : args) if (!arg.isBlank() && !arg.startsWith("--")) {
            try { files.add(Path.of(arg).toAbsolutePath().toString()); }
            catch (InvalidPathException ex) { System.err.println("Not a path: " + arg); }
        }
        Dirs dirs = Dirs.find();
        instance = new SingleInstance(dirs.data);
        if (!instance.isFirst()) { instance.send(files); return; }
        App app = new App(dirs);
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            app.log.error("Unexpected (" + thread.getName() + ")", error);
            error.printStackTrace();
        });
        EventQueue.invokeLater(() -> {
            Ui.install(app.texts);
            if (app.needsLanguageChoice()) {
                String code = LanguageDialog.choose(app.texts);
                if (code == null) System.exit(0);
                app.setLanguage(code);
                Ui.apply(app.texts);
            }
            MainWindow window = new MainWindow(app, instance);
            window.setVisible(true);
            window.open(files);
        });
    }
}
