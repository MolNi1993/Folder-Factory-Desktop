package app.folderfactory;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** The main window: the folder lists of all five levels, and below them the destination and the running job. */
final class MainWindow extends JFrame {
    private static final int LEVELS = FolderPlan.LEVELS;
    private final App app;
    private final Background background;
    private Texts texts;
    // Index 0 = main folders, 1 = subfolders, 2 to 4 = deeper levels, which can be collapsed.
    private final ListField[] fields = new ListField[LEVELS];
    private final Ui.Text[] counts = new Ui.Text[LEVELS], targetLabels = new Ui.Text[LEVELS];
    private final JButton[] targetButtons = new JButton[LEVELS], expandButtons = new JButton[LEVELS];
    private final JPanel[] panels = new JPanel[LEVELS];
    /** Selected destinations of the deeper levels; empty = all. */
    private final List<Set<String>> targets = new ArrayList<>();
    private final List<List<String>> availableTargets = new ArrayList<>();
    private JButton openButton, createButton, stopButton;
    private JProgressBar progress;
    private JLabel progressText, timeText;
    private Ui.Text folderLabel, status;
    /** What an import has to say; a new job replaces it. */
    private Msg note;
    private int importGeneration;
    private boolean wasRunning, pendingReset;

    MainWindow(App app, SingleInstance instance) {
        super(Main.NAME);
        this.app = app;
        for (int depth = 0; depth < LEVELS; depth++) { targets.add(new LinkedHashSet<>()); availableTargets.add(List.of()); }
        setIconImages(Ui.icons());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { exit(); }
            @Override public void windowOpened(WindowEvent e) { fields[0].focus(); }
        });
        background = new Background(app, this);
        build();
        restoreLists();
        restoreBounds();
        new Timer(150, e -> render()).start();
        new Timer(1500, e -> saveLists()).start();
        new Timer(500, e -> {
            List<String> files = instance.poll();
            if (files == null) return;
            background.restore();
            open(files);
        }).start();
    }

    // ----- Layout -----

    private void build() {
        texts = app.texts;

        // Header
        JButton menu = Ui.button("", false, e -> showMenu((Component) e.getSource()));
        menu.setIcon(new Ui.MenuIcon());
        menu.putClientProperty("FlatLaf.style", "background: #1C4295; hoverBackground: #2650AE; pressedBackground: #163A83; focusedBackground: #2650AE; borderWidth: 0; margin: 7,8,7,8");
        menu.setToolTipText(texts.get("menu_more"));
        menu.getAccessibleContext().setAccessibleName(texts.get("menu_more"));
        Box menuHolder = Box.createVerticalBox();
        menuHolder.add(Box.createVerticalGlue());
        menuHolder.add(menu);
        menuHolder.add(Box.createVerticalGlue());
        JPanel header = new JPanel(new BorderLayout(Ui.px(12), 0));
        header.setBackground(Ui.BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(Ui.px(10), Ui.px(20), Ui.px(10), Ui.px(16)));
        header.add(new JLabel(Ui.icon(38)), BorderLayout.LINE_START);
        header.add(Ui.label(Main.NAME, 8, java.awt.Color.WHITE, true));
        header.add(menuHolder, BorderLayout.LINE_END);

        // Main folders
        JPanel main = listCard(0, 7, "main_title", "main_hint", "import_main");
        // Subfolders and the three deeper levels
        JPanel sub = listCard(1, 4, "sub_title", "sub_hint", "import_sub");
        JPanel deeper = Ui.card();
        for (int depth = 2; depth < LEVELS; depth++) addDeeperLevel(deeper, depth);
        JPanel end = Ui.column(12, sub, deeper);
        ((Ui.Column) end.getLayout()).stretch(sub);
        Lists lists = new Lists(main, end);
        lists.setBorder(BorderFactory.createEmptyBorder(Ui.px(14), Ui.px(20), Ui.px(12), Ui.px(20)));
        JScrollPane scroll = new JScrollPane(lists, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().putClientProperty("FlatLaf.style", "track: #F4F7FF");
        scroll.getVerticalScrollBar().setUnitIncrement(Ui.px(18));

        // Destination and start; while a job is running, the cancel button takes the place of the start button.
        folderLabel = Ui.text("", 0, Ui.INK, true).selectable();
        openButton = Ui.button(texts.get("open_folder"), false, e -> openDestination());
        JButton choose = Ui.button(texts.get("choose_folder"), false, e -> chooseDestination());
        createButton = Ui.button(texts.get("create"), true, e -> start());
        createButton.setToolTipText(java.awt.event.InputEvent.getModifiersExText(Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()) + "+Enter");
        stopButton = Ui.button(texts.get("stop"), false, e -> app.cancel());
        stopButton.putClientProperty("FlatLaf.style", "background: #D5E0FB; foreground: #1C4295; hoverBackground: #C5D3F6; pressedBackground: #B5C6F2; borderWidth: 0; font: bold +1; margin: 11,16,11,16");
        stopButton.setVisible(false);
        JPanel left = Ui.column(8, folderLabel, new Ui.Row(choose, openButton), createButton, stopButton);

        // Progress
        progress = new JProgressBar(0, 1000);
        progressText = Ui.label("", 1, Ui.INK, true);
        timeText = Ui.label("", 0, Ui.INK, false);
        status = Ui.text("", 0, Ui.INK, false).selectable();
        JPanel right = Ui.column(6, Ui.above(progress, 4), Ui.above(progressText, 2), timeText, status);
        JPanel job = Ui.card(new Halves(left, right));
        JPanel jobHolder = new JPanel(new BorderLayout());
        jobHolder.setBorder(BorderFactory.createEmptyBorder(0, Ui.px(20), Ui.px(4), Ui.px(20)));
        jobHolder.add(job);

        // Footer
        Box buttons = Box.createHorizontalBox();
        buttons.add(Ui.button(texts.get("reset"), false, e -> reset()));
        buttons.add(Box.createHorizontalStrut(Ui.px(8)));
        buttons.add(Ui.button(texts.get("menu_settings"), false, e -> showSettings()));
        buttons.add(Box.createHorizontalStrut(Ui.px(8)));
        buttons.add(Ui.button(texts.get("exit"), false, e -> exit()));
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBorder(BorderFactory.createEmptyBorder(Ui.px(8), Ui.px(21), Ui.px(14), Ui.px(20)));
        footer.add(Ui.label(texts.get("version", Main.VERSION), -1, Ui.MUTED, false), BorderLayout.LINE_START);
        footer.add(buttons, BorderLayout.LINE_END);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(jobHolder);
        bottom.add(footer, BorderLayout.SOUTH);
        JPanel content = new JPanel(new BorderLayout());
        content.add(header, BorderLayout.NORTH);
        content.add(scroll);
        content.add(bottom, BorderLayout.SOUTH);
        setContentPane(content);
        getRootPane().registerKeyboardAction(e -> start(), KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        FileDrop.install(getRootPane(), this::dropped);
        Ui.orient(this, texts);
        showDestination();
        render();
        revalidate();
        repaint();
    }

    private String[] formats(int depth) { return depth == 0 ? new String[]{"txt", "docx", "pdf", "sdocx"} : new String[]{"txt", "pdf"}; }

    private ListField field(int depth, int rows, String name) {
        counts[depth] = Ui.text("", 0, Ui.BLUE, true);
        return fields[depth] = new ListField(texts, rows, name, this::refreshCounts, paths -> droppedOnList(depth, paths));
    }

    private JButton importButton(int depth, String key) {
        JButton button = Ui.button(texts.get(key), false, e -> {
            Path file = Choosers.file(this, texts.get(key), app.settings.path("importFolder"), formats(depth));
            if (file != null) importFile(depth, file);
        });
        return button;
    }

    private JPanel listCard(int depth, int rows, String title, String hint, String importKey) {
        ListField field = field(depth, rows, texts.get(title));
        JPanel card = Ui.card(Ui.label(texts.get(title), 3, Ui.INK, true), Ui.text(texts.get(hint), 0, Ui.MUTED, false), Ui.above(field, 4), counts[depth],
                Ui.above(importButton(depth, importKey), 2));
        ((Ui.Column) card.getLayout()).stretch(field);
        return card;
    }

    private String levelHeader(int depth) { return texts.get("level_header", texts.get(depth == 2 ? "level3" : depth == 3 ? "level4" : "level5"), depth + 1); }

    private void addDeeperLevel(JPanel card, int depth) {
        JButton expand = Ui.button(levelHeader(depth), false, e -> { setExpanded(depth, !panels[depth].isVisible()); reveal(depth); });
        expand.setHorizontalAlignment(SwingConstants.LEADING);
        expand.setIconTextGap(Ui.px(8));
        expandButtons[depth] = expand;
        targetLabels[depth] = Ui.text("", 0, Ui.INK, false);
        targetButtons[depth] = Ui.button("", false, e -> chooseTargets(depth));
        ListField field = field(depth, 5, levelHeader(depth));
        boolean open = panels[depth] != null && panels[depth].isVisible(); // kept when the language changes
        panels[depth] = Ui.column(6, Ui.text(texts.get("level_hint"), 0, Ui.MUTED, false), Ui.above(targetLabels[depth], 4), targetButtons[depth], Ui.above(field, 4), counts[depth],
                Ui.above(importButton(depth, "import_list"), 2));
        panels[depth].setBorder(BorderFactory.createEmptyBorder(Ui.px(4), Ui.px(4), Ui.px(10), Ui.px(4)));
        card.add(expand);
        card.add(panels[depth]);
        setExpanded(depth, open);
    }

    private void setExpanded(int depth, boolean expanded) {
        panels[depth].setVisible(expanded);
        expandButtons[depth].setIcon(new Ui.ArrowIcon(expanded));
        expandButtons[depth].getParent().revalidate();
    }

    private void reveal(int depth) {
        if (panels[depth].isVisible()) SwingUtilities.invokeLater(() -> panels[depth].scrollRectToVisible(new Rectangle(0, 0, 1, panels[depth].getHeight())));
    }

    /** Two parts of the same width next to each other. */
    private static final class Halves extends JPanel implements Ui.HeightForWidth {
        Halves(JPanel start, JPanel end) { super(null); setOpaque(false); add(start); add(end); }

        private static int height(Component c, int width) { return ((Ui.Column) ((JPanel) c).getLayout()).height((JPanel) c, width); }
        private int half(int width) { return (width - Ui.px(28)) / 2; }

        @Override public int heightFor(int width) { return Math.max(height(getComponent(0), half(width)), Math.max(height(getComponent(1), half(width)), Ui.px(118))); }
        @Override public Dimension getPreferredSize() { int width = getWidth() > 0 ? getWidth() : Ui.px(600); return new Dimension(width, heightFor(width)); }

        @Override public void doLayout() {
            boolean ltr = getComponentOrientation().isLeftToRight();
            int half = half(getWidth());
            getComponent(ltr ? 0 : 1).setBounds(0, 0, half, getHeight());
            getComponent(ltr ? 1 : 0).setBounds(getWidth() - half, 0, half, getHeight());
        }
    }

    /** The lists: main folders on one side, deeper levels on the other; one below the other in a narrow window. */
    private static final class Lists extends JPanel implements Scrollable {
        private final JPanel start, end;

        Lists(JPanel start, JPanel end) { super(null); this.start = start; this.end = end; add(start); add(end); }

        private int inner(int width) { Insets in = getInsets(); return width - in.left - in.right; }
        private boolean narrow(int width) { return width < Ui.px(700); }
        private static int height(JPanel panel, int width) { return ((Ui.Column) panel.getLayout()).height(panel, width); }

        private int height(int width) {
            Insets in = getInsets();
            int w = inner(width), gap = Ui.px(14), half = (w - gap) / 2;
            return in.top + in.bottom + (narrow(width) ? height(start, w) + gap + height(end, w) : Math.max(height(start, half), height(end, half)));
        }

        @Override public Dimension getPreferredSize() {
            int width = getParent() == null || getParent().getWidth() == 0 ? Ui.px(1000) : getParent().getWidth();
            return new Dimension(width, height(width));
        }

        @Override public void doLayout() {
            Insets in = getInsets();
            int w = inner(getWidth()), gap = Ui.px(14), half = (w - gap) / 2;
            if (narrow(getWidth())) {
                int h = height(start, w);
                start.setBounds(in.left, in.top, w, h);
                end.setBounds(in.left, in.top + h + gap, w, height(end, w));
            } else {
                int h = getHeight() - in.top - in.bottom, view = getParent().getHeight() - in.top - in.bottom;
                boolean ltr = getComponentOrientation().isLeftToRight();
                int first = ltr ? in.left : in.left + half + gap, second = ltr ? in.left + half + gap : in.left;
                // Open levels make the page long; the main list then keeps the height of the visible part.
                start.setBounds(first, in.top, half, Math.max(height(start, half), Math.min(h, view)));
                end.setBounds(second, in.top, half, h);
            }
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int orientation, int direction) { return Ui.px(18); }
        @Override public int getScrollableBlockIncrement(Rectangle r, int orientation, int direction) { return r.height * 9 / 10; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return getParent().getHeight() > height(getParent().getWidth()); }
    }

    private void restoreBounds() {
        setMinimumSize(new Dimension(Ui.px(680), Ui.px(560)));
        String[] saved = app.settings.get("window", "").split(",");
        if (saved.length == 4) try {
            Rectangle r = new Rectangle(Integer.parseInt(saved[0]), Integer.parseInt(saved[1]), Integer.parseInt(saved[2]), Integer.parseInt(saved[3]));
            for (var device : java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices()) {
                Rectangle visible = device.getDefaultConfiguration().getBounds().intersection(r);
                if (visible.width > 200 && visible.height > 200) { setBounds(r); return; } // the screen may have been unplugged
            }
        } catch (NumberFormatException ignored) { /* use the default size */ }
        pack();
        GraphicsConfiguration screen = getGraphicsConfiguration();
        Insets bars = Toolkit.getDefaultToolkit().getScreenInsets(screen);
        Rectangle area = screen.getBounds();
        setSize(Math.min(Ui.px(1000), area.width - bars.left - bars.right), Math.min(Ui.px(800), area.height - bars.top - bars.bottom));
        setLocationRelativeTo(null);
    }

    // ----- Lists -----

    private void restoreLists() {
        for (int depth = 0; depth < LEVELS; depth++) {
            fields[depth].restore(app.lists.get("names" + depth, ""));
            if (depth < 2) continue;
            targets.get(depth).addAll(FolderPlan.parse(app.lists.get("targets" + depth, "")));
            setExpanded(depth, app.lists.is("expanded" + depth, false));
        }
        refreshCounts();
    }

    private void saveLists() {
        Map<String, String> content = new LinkedHashMap<>();
        for (int depth = 0; depth < LEVELS; depth++) {
            content.put("names" + depth, fields[depth].text());
            if (depth < 2) continue;
            content.put("targets" + depth, String.join("\n", targets.get(depth)));
            content.put("expanded" + depth, String.valueOf(panels[depth].isVisible()));
        }
        app.lists.replace(content);
    }

    private void refreshCounts() {
        counts[0].setText(texts.get("main_count", fields[0].names().size()));
        List<String> parents = fields[1].names();
        counts[1].setText(texts.get("sub_count", parents.size()));
        for (int depth = 2; depth < LEVELS; depth++) {
            availableTargets.set(depth, new ArrayList<>(parents));
            Set<String> selected = targets.get(depth);
            selected.retainAll(new LinkedHashSet<>(parents));
            StringBuilder text = new StringBuilder();
            if (parents.isEmpty()) text.append(texts.get("targets_none", depth));
            else {
                List<String> shown = selected.isEmpty() ? parents : new ArrayList<>(selected);
                text.append(selected.isEmpty() ? texts.get("targets_all", parents.size()) : texts.get("targets_some", selected.size(), parents.size()));
                for (int x = 0; x < Math.min(8, shown.size()); x++) text.append("\n• \u2068").append(shown.get(x)).append('\u2069');
                if (shown.size() > 8) text.append('\n').append(texts.get("targets_more"));
            }
            targetLabels[depth].setText(text.toString());
            targetButtons[depth].setEnabled(!parents.isEmpty());
            targetButtons[depth].setText(texts.get("targets_button", parents.size()));
            ArrayList<String> children = fields[depth].names();
            counts[depth].setText(texts.get("level_count", children.size()));
            expandButtons[depth].setText(levelHeader(depth) + (children.isEmpty() ? "" : "  ·  " + String.format(texts.locale(), "%d", children.size())));
            try { parents = FolderPlan.expand(parents, children, selected); }
            catch (PlanException ex) {
                parents = List.of();
                targetLabels[depth].setText(UserException.explain(ex).render(texts));
            }
        }
    }

    private void chooseTargets(int depth) {
        List<String> choices = availableTargets.get(depth);
        if (choices.isEmpty()) { Ui.toast(this, texts.get("fill_parent_first")); return; }
        Set<String> chosen = TargetsDialog.choose(this, texts, choices, targets.get(depth));
        if (chosen == null) return;
        targets.get(depth).clear();
        for (String choice : choices) if (chosen.contains(choice)) targets.get(depth).add(choice);
        refreshCounts();
    }

    // ----- Import and drop -----

    private static boolean matches(Path file, String... extensions) {
        String name = file.toString().toLowerCase(Locale.ROOT);
        for (String extension : extensions) if (name.endsWith("." + extension)) return true;
        return false;
    }

    private void importFile(int depth, Path file) {
        String name = file.getFileName().toString();
        if (depth > 0 && !matches(file, formats(depth))) { Ui.toast(this, texts.get("txt_pdf_only")); return; }
        int generation = importGeneration;
        app.settings.put("importFolder", file.getParent());
        note = new Msg("reading", name);
        render();
        Thread thread = new Thread(() -> {
            try {
                String text = ImportReader.read(file);
                app.log.app("Imported: " + name + " (" + text.length() + " characters)");
                SwingUtilities.invokeLater(() -> {
                    if (generation != importGeneration) return;
                    fields[depth].replace(text);
                    fields[depth].focus(); // Ctrl+Z brings the previous list back
                    note = new Msg("imported", name);
                });
            } catch (Throwable ex) {
                app.log.error("Import of " + name, ex);
                Msg reason = ex instanceof UserException user ? user.msg : new Msg("err_read_failed", UserException.describe(ex));
                SwingUtilities.invokeLater(() -> {
                    if (generation != importGeneration) return;
                    note = null;
                    tell("import_failed", reason);
                });
            }
        }, "import");
        thread.setDaemon(true);
        thread.start();
    }

    private void droppedOnList(int depth, List<Path> paths) {
        Path first = paths.getFirst();
        if (Files.isDirectory(first)) setDestination(first); else SwingUtilities.invokeLater(() -> importFile(depth, first));
    }

    private void dropped(List<Path> paths) {
        Path first = paths.getFirst();
        if (Files.isDirectory(first)) setDestination(first); else Ui.toast(this, texts.get("drop_on_list"));
    }

    /** Files of the command line: a folder becomes the destination, a list file fills the main folders. */
    void open(List<String> files) {
        for (String file : files) {
            Path path = Path.of(file);
            if (Files.isDirectory(path)) setDestination(path); else importFile(0, path);
        }
    }

    // ----- Destination -----

    private void chooseDestination() {
        Path folder = Choosers.folder(this, texts.get("choose_folder"), app.destination());
        if (folder != null) setDestination(folder);
    }

    private void setDestination(Path folder) {
        app.setDestination(folder);
        showDestination();
    }

    private void showDestination() {
        Path folder = app.destination();
        String text = folder == null ? texts.get("folder_none") : texts.get("folder_chosen", folder);
        folderLabel.setText(text);
        folderLabel.setFont(Ui.fontFor(text, folderLabel.getFont()));
        openButton.setEnabled(folder != null);
    }

    private void openDestination() {
        Path folder = app.destination();
        try {
            if (!Files.isDirectory(folder)) throw new UserException("err_folder_gone");
            Shell.open(folder);
        } catch (IOException | RuntimeException ex) {
            app.log.error("Open folder", ex);
            Ui.toast(this, texts.get("err_folder_gone"));
        }
    }

    // ----- Job -----

    private void tell(String title, Msg message) {
        Ui.ask(this, texts, texts.get(title), message.render(texts), JOptionPane.WARNING_MESSAGE, 0, texts.get("ok"));
    }

    private void start() {
        if (app.isRunning()) return;
        String[][] names = new String[LEVELS][];
        for (int depth = 0; depth < LEVELS; depth++) names[depth] = fields[depth].names().toArray(String[]::new);
        if (names[0].length == 0) { Ui.toast(this, texts.get("need_names")); return; }
        if (app.destination() == null) { Ui.toast(this, texts.get("need_folder")); return; }
        refreshCounts(); // the last key press may not have been evaluated yet
        List<Set<String>> selection = new ArrayList<>();
        for (Set<String> level : targets) selection.add(new LinkedHashSet<>(level));
        saveLists();
        try {
            app.start(names, selection);
            note = null;
            wasRunning = true;
        } catch (PlanException ex) {
            app.log.app("Job rejected: " + ex.getMessage());
            tell("check_lists", UserException.explain(ex));
        }
        render();
    }

    private void reset() {
        importGeneration++;
        if (app.isRunning()) {
            pendingReset = true;
            app.cancel();
            render();
        } else resetNow();
    }

    private void resetNow() {
        pendingReset = false;
        for (int depth = 0; depth < LEVELS; depth++) {
            fields[depth].replace("");
            targets.get(depth).clear();
            if (depth >= 2) setExpanded(depth, false);
        }
        refreshCounts();
        saveLists();
        setDestination(null);
        app.job.clear();
        note = null;
        app.log.app("Inputs reset");
        render();
    }

    private void render() {
        JobState.Snapshot state = app.job.snapshot();
        boolean running = state.running(), hasJob = running || state.result() != JobState.Result.NONE;
        if (pendingReset && !running) { resetNow(); return; }
        progress.setValue(Progress.permille(state.done(), state.total()));
        visible(progressText, hasJob && state.total() > 0);
        visible(timeText, hasJob && state.total() > 0);
        progressText.setText(state.progressLine(texts));
        timeText.setText(state.timeLine(texts));
        String message;
        if (pendingReset) message = texts.get("resetting");
        else if (running) message = texts.get(state.done() == 0 ? "status_preparing" : "status_running");
        else if (note != null) message = note.render(texts);
        else if (hasJob) {
            message = state.resultLine(texts);
            if (state.failed() > 0) message += "\n" + texts.get("errors_hint");
        } else message = texts.get("status_ready") + "\n\n" + texts.get("footer");
        status.setText(message);
        status.setForeground(hasJob || note != null ? Ui.INK : Ui.MUTED);
        if (stopButton.isVisible() != running) {
            boolean focused = createButton.isFocusOwner() || stopButton.isFocusOwner();
            visible(stopButton, running);
            visible(createButton, !running);
            if (focused) (running ? stopButton : createButton).requestFocusInWindow();
        }
        if (running || wasRunning) background.update(state);
        if (wasRunning && !running) background.finished(state);
        wasRunning = running;
    }

    private static void visible(Component c, boolean visible) { if (c.isVisible() != visible) { c.setVisible(visible); c.getParent().revalidate(); } }

    // ----- Menu, settings, exit -----

    private void showSettings() {
        new SettingsDialog(this, app, () -> {
            saveLists();
            Ui.apply(app.texts);
            build();
            restoreLists();
            fields[0].focus();
        }).setVisible(true);
    }

    private void showMenu(Component anchor) {
        JPopupMenu menu = new JPopupMenu();
        menu.add(texts.get("menu_logs")).addActionListener(e -> new LogsDialog(this, app).setVisible(true));
        menu.add(texts.get("menu_export_current")).addActionListener(e -> {
            Path current = app.log.current();
            if (current == null) Ui.toast(this, texts.get("no_current_log")); else LogsDialog.export(this, app, current);
        });
        menu.add(texts.get(app.log.instant() ? "menu_instant_off" : "menu_instant_on")).addActionListener(e -> {
            boolean on = !app.log.instant();
            app.log.setInstant(on);
            Ui.toast(this, texts.get(on ? "instant_on_toast" : "instant_off_toast"));
        });
        menu.add(texts.get("menu_settings")).addActionListener(e -> showSettings());
        menu.addSeparator();
        menu.add(texts.get("menu_about")).addActionListener(e -> Ui.ask(this, texts, Main.NAME + " · " + texts.get("version", Main.VERSION),
                texts.get("about_message") + "\n\nApache License 2.0", JOptionPane.INFORMATION_MESSAGE, 0, texts.get("ok")));
        menu.add(texts.get("exit")).addActionListener(e -> exit());
        Ui.orient(menu, texts);
        int x = getComponentOrientation().isLeftToRight() ? anchor.getWidth() - menu.getPreferredSize().width : 0;
        menu.show(anchor, x, anchor.getHeight() + Ui.px(4));
    }

    /** Closes the app. While a job is running, the user decides what happens to it. */
    private void exit() {
        if (app.isRunning()) {
            int choice = Ui.ask(this, texts, texts.get("exit_running_title"), texts.get("exit_running_msg"), JOptionPane.QUESTION_MESSAGE, 0,
                    texts.get("exit_background"), texts.get("exit_cancel"), texts.get("back"));
            if (choice == 0) {
                if (app.isRunning()) { app.log.app("Window closed; job continues in the background"); background.enter(); }
                return; // a job that has just finished shows its result
            }
            if (choice != 1) return;
            app.cancel();
        }
        saveLists();
        if (getExtendedState() == NORMAL) app.settings.put("window", getX() + "," + getY() + "," + getWidth() + "," + getHeight());
        setVisible(false);
        app.awaitWorker(10_000);
        app.log.app("Exit");
        System.exit(0);
    }
}
