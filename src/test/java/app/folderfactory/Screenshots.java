package app.folderfactory;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.RootPaneContainer;

/**
 * Draws the pictures in docs/screenshots with invented folder names. All of them have the same size.
 * Needs a screen of at least 2100 x 1700 pixels, for example Xvfb. The drawing runs at twice the normal size, so the pictures are sharp.
 * Usage: java -Dflatlaf.uiScale=2 -cp target/classes:target/test-classes:target/lib/* app.folderfactory.Screenshots docs/screenshots en de fr ru zh hi
 */
final class Screenshots {
    private static final int SCALE = 2, WIDTH = 1000 * SCALE, HEIGHT = 800 * SCALE;

    /** @param sub subfolders, of which the first one gets the names of level 3 */
    private record Example(String destination, String main, String sub, String deeper) {}

    private static final Map<String, Example> EXAMPLES = Map.of(
            "en", new Example("Documents/Projects", "2025\n2026\n2027", "Documents\nPictures\nVideos", "Drafts\nFinal\nArchive"),
            "de", new Example("Dokumente/Projekte", "2025\n2026\n2027", "Dokumente\nBilder\nVideos", "Entwürfe\nEndfassung\nArchiv"),
            "fr", new Example("Documents/Projets", "2025\n2026\n2027", "Documents\nImages\nVidéos", "Brouillons\nVersion finale\nArchives"),
            "ru", new Example("Документы/Проекты", "2025\n2026\n2027", "Документы\nФото\nВидео", "Черновики\nГотовое\nАрхив"),
            "zh", new Example("文档/项目", "2025\n2026\n2027", "文档\n图片\n视频", "草稿\n定稿\n归档"),
            "hi", new Example("दस्तावेज़/परियोजनाएँ", "2025\n2026\n2027", "दस्तावेज़\nचित्र\nवीडियो", "मसौदा\nअंतिम\nसंग्रह"),
            "ar", new Example("المستندات/المشاريع", "2025\n2026\n2027", "المستندات\nالصور\nالفيديو", "مسودات\nنهائي\nأرشيف"));

    private Screenshots() {}

    public static void main(String[] args) {
        try { run(args); } catch (Exception ex) { ex.printStackTrace(); System.exit(1); }
        System.exit(0);
    }

    private static void run(String[] args) throws Exception {
        Path target = Path.of(args[0]);
        for (int i = 1; i < args.length; i++) {
            Path program = Files.createTempDirectory("screenshots-" + args[i]);
            Files.createDirectory(program.resolve("data"));
            System.setProperty("app.dir", program.toString());
            Files.createDirectories(target.resolve(args[i]));
            shoot(target.resolve(args[i]), args[i]);
        }
    }

    private static void shoot(Path target, String language) throws Exception {
        App app = new App(Dirs.find());
        Example example = EXAMPLES.getOrDefault(language, EXAMPLES.get("en"));
        EventQueue.invokeAndWait(() -> Ui.install(app.texts));
        app.setLanguage(language);
        app.setDestination(Path.of("/home/demo").resolve(example.destination));
        Map<String, String> lists = new LinkedHashMap<>(Map.of("names0", example.main, "names1", example.sub, "names2", example.deeper, "names3", "", "names4", ""));
        app.lists.replace(lists);
        EventQueue.invokeAndWait(() -> Ui.apply(app.texts));

        // 1 Main window
        MainWindow[] window = new MainWindow[1];
        EventQueue.invokeAndWait(() -> {
            window[0] = new MainWindow(app, new SingleInstance(app.dirs.data));
            window[0].setVisible(true);
            window[0].setSize(WIDTH + window[0].getInsets().left + window[0].getInsets().right, HEIGHT + window[0].getInsets().top + window[0].getInsets().bottom);
        });
        Thread.sleep(900);
        save(target.resolve("1-main.png"), window[0], null);

        // 2 Destinations of level 3
        String first = example.sub.lines().findFirst().orElseThrow();
        EventQueue.invokeLater(() -> TargetsDialog.choose(window[0], app.texts, example.sub.lines().toList(), Set.of(first)));
        save(target.resolve("2-destinations.png"), window[0], await());

        // 3 Progress, with level 3 opened
        lists.put("targets2", first);
        lists.put("expanded2", "true");
        EventQueue.invokeAndWait(() -> {
            app.lists.replace(lists);
            try {
                var restore = MainWindow.class.getDeclaredMethod("restoreLists");
                restore.setAccessible(true);
                restore.invoke(window[0]);
            } catch (ReflectiveOperationException ex) { throw new IllegalStateException(ex); }
        });
        app.job.start(1840);
        set(app.job, "started", (Long) get(app.job, "started") - 21_000);
        FolderExecutor.Stats stats = new FolderExecutor.Stats();
        stats.done = 1140;
        stats.created = 1140;
        app.job.progress(stats);
        Thread.sleep(700);
        save(target.resolve("3-progress.png"), window[0], null);

        // 4 Settings
        app.job.clear();
        EventQueue.invokeLater(() -> new SettingsDialog(window[0], app, () -> {}).setVisible(true));
        save(target.resolve("4-settings.png"), window[0], await());
        EventQueue.invokeAndWait(window[0]::dispose);
    }

    private static JDialog await() throws InterruptedException {
        for (int i = 0; i < 200; i++) {
            Thread.sleep(50);
            for (Window w : Window.getWindows()) if (w instanceof JDialog d && d.isShowing()) { Thread.sleep(400); return d; }
        }
        throw new IllegalStateException("No dialog");
    }

    private static void save(Path file, JFrame window, JDialog dialog) throws Exception {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        EventQueue.invokeAndWait(() -> {
            Graphics2D g = image.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            window.getRootPane().paint(g);
            if (dialog != null) {
                g.setColor(new Color(0x661A2A49, true));
                g.fillRect(0, 0, WIDTH, HEIGHT);
                var pane = ((RootPaneContainer) dialog).getRootPane();
                int w = pane.getWidth(), h = pane.getHeight(), x = (WIDTH - w) / 2, y = (HEIGHT - h) / 2;
                Graphics2D part = (Graphics2D) g.create();
                part.translate(x, y);
                part.setColor(new Color(0x22000000, true));
                part.fillRoundRect(-6, 0, w + 12, h + 12, 24, 24);
                part.clipRect(0, 0, w, h);
                pane.paint(part);
                part.dispose();
                g.setColor(new Color(0x9DAAC6));
                g.setStroke(new BasicStroke(SCALE));
                g.drawRect(x - 1, y - 1, w + 1, h + 1);
                dialog.dispose();
            }
            g.dispose();
        });
        ImageIO.write(image, "png", file.toFile());
    }

    private static Object get(Object target, String field) throws ReflectiveOperationException {
        Field f = target.getClass().getDeclaredField(field);
        f.setAccessible(true);
        return f.get(target);
    }

    private static void set(Object target, String field, Object value) throws ReflectiveOperationException {
        Field f = target.getClass().getDeclaredField(field);
        f.setAccessible(true);
        f.set(target, value);
    }
}
