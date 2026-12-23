package app.folderfactory;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

/** Settings: interface language and debug log. */
final class SettingsDialog extends JDialog {
    /** Presets in minutes; a custom value and "permanently" are offered in addition. */
    private static final int[] WINDOW_CHOICES = {1, 5, 15, 30, 60};
    private static final int CUSTOM = 0;

    private final App app;
    private final Texts texts;
    private final Ui.Text status = Ui.text("", 0, Ui.BLUE, true);
    private final JCheckBox instant;
    private final JComboBox<Integer> window = new JComboBox<>();
    private boolean filling;

    SettingsDialog(JFrame owner, App app, Runnable languageChanged) {
        super(owner, app.texts.get("menu_settings"), true);
        this.app = app;
        texts = app.texts;

        JComboBox<Texts.Language> language = new JComboBox<>(Texts.LANGUAGES.toArray(Texts.Language[]::new));
        language.setMaximumRowCount(Texts.LANGUAGES.size());
        language.setSelectedItem(texts.language);
        language.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setFont(Ui.fontFor(value.toString(), list.getFont()));
                return this;
            }
        });
        language.addActionListener(e -> {
            String code = ((Texts.Language) language.getSelectedItem()).code();
            if (code.equals(texts.language.code())) return;
            dispose();
            app.setLanguage(code);
            languageChanged.run();
        });
        JPanel languageCard = Ui.card(Ui.label(texts.get("settings_language"), 3, Ui.INK, true), Ui.above(language, 4));

        instant = new JCheckBox(texts.get("debug_instant"));
        instant.setOpaque(false);
        instant.addActionListener(e -> { app.log.setInstant(instant.isSelected()); update(); });
        window.setMaximumRowCount(WINDOW_CHOICES.length + 3);
        window.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
                return super.getListCellRendererComponent(list, minutes((Integer) value), index, selected, focus);
            }
        });
        fillWindow();
        window.addActionListener(e -> { if (!filling) chooseWindow(); });
        JPanel logCard = Ui.card(Ui.label(texts.get("settings_debug"), 3, Ui.INK, true), status, Ui.above(instant, 4),
                Ui.above(Ui.text(texts.get("debug_window"), 0, Ui.INK, true), 6), window,
                Ui.above(Ui.text(texts.get("debug_explain"), -1, Ui.MUTED, false), 6),
                Ui.above(new Ui.Row(Ui.button(texts.get("menu_logs"), false, e -> new LogsDialog(owner, app).setVisible(true)),
                        Ui.button(texts.get("delete_logs"), false, e -> deleteLogs())), 6));

        JPanel body = Ui.column(12, languageCard, logCard);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(Ui.label(Main.NAME + " · " + texts.get("version", Main.VERSION), -1, Ui.MUTED, false), BorderLayout.LINE_START);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.TRAILING, 0, 0));
        buttons.add(Ui.button(texts.get("close"), false, e -> dispose()));
        bottom.add(buttons, BorderLayout.LINE_END);
        JPanel content = new JPanel(new BorderLayout(0, Ui.px(12)));
        content.setBorder(BorderFactory.createEmptyBorder(Ui.px(16), Ui.px(16), Ui.px(16), Ui.px(16)));
        content.add(body);
        content.add(bottom, BorderLayout.SOUTH);
        setContentPane(content);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        update();
        Ui.orient(this, texts);
        body.setSize(Ui.px(540), 1);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
        Timer timer = new Timer(2000, e -> update());
        timer.start();
        addWindowListener(new java.awt.event.WindowAdapter() { @Override public void windowClosed(java.awt.event.WindowEvent e) { timer.stop(); } });
    }

    private String minutes(int value) {
        if (value == LogRules.PERMANENT) return texts.get("permanent");
        if (value == CUSTOM) return texts.get("custom_minutes");
        for (int choice : WINDOW_CHOICES) if (choice == value) return texts.get("minutes", value);
        return texts.get("custom_minutes_set", value);
    }

    private void fillWindow() {
        filling = true;
        List<Integer> values = new ArrayList<>();
        for (int choice : WINDOW_CHOICES) values.add(choice);
        int current = app.log.windowMinutes();
        if (current != LogRules.PERMANENT && !values.contains(current)) values.add(current);
        values.add(CUSTOM);
        values.add(LogRules.PERMANENT);
        window.removeAllItems();
        values.forEach(window::addItem);
        window.setSelectedItem(current);
        filling = false;
    }

    private void chooseWindow() {
        int value = (Integer) window.getSelectedItem();
        if (value == CUSTOM) {
            Object input = JOptionPane.showInputDialog(this, texts.get("custom_title"), texts.get("debug_window"), JOptionPane.QUESTION_MESSAGE,
                    null, null, Math.max(1, app.log.windowMinutes()));
            if (input != null) {
                try { value = Integer.parseInt(input.toString().trim()); } catch (NumberFormatException ex) { value = 0; }
                if (value < 1 || value > LogRules.MAX_WINDOW_MINUTES) Ui.toast(this, texts.get("invalid_number")); else app.log.setWindowMinutes(value);
            }
        } else if (value != app.log.windowMinutes()) app.log.setWindowMinutes(value);
        fillWindow();
        update();
    }

    private void deleteLogs() {
        if (Ui.ask(this, texts, texts.get("delete_logs"), texts.get("delete_logs_confirm"), JOptionPane.WARNING_MESSAGE, 1,
                texts.get("delete"), texts.get("cancel")) != 0) return;
        Ui.toast(this, texts.get("logs_deleted", app.log.deleteAll()));
        update();
    }

    private void update() {
        status.setText(switch (app.log.reason()) {
            case LogRules.INSTANT -> texts.get("debug_state_instant");
            case LogRules.ALWAYS -> texts.get("debug_state_permanent");
            case LogRules.FIRST_DAY -> texts.get("debug_state_install", time(app.log.activeUntil()));
            case LogRules.AFTER_START -> texts.get("debug_state_window", time(app.log.activeUntil()));
            default -> texts.get("debug_state_off");
        });
        instant.setSelected(app.log.instant());
    }

    private String time(long millis) {
        // Many fonts have no glyph for the narrow space that some languages put before "PM".
        return DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).withLocale(texts.locale())
                .format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())).replace('\u202F', ' ');
    }
}
