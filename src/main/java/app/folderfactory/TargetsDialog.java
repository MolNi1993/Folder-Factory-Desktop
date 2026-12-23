package app.folderfactory;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;

/** Chooses the destinations of a deeper level. The list can have many thousand entries, so only visible rows are drawn. */
final class TargetsDialog extends JDialog {
    private final Set<String> selection;
    private Set<String> result;

    private TargetsDialog(JFrame owner, Texts texts, List<String> choices, Set<String> selected) {
        super(owner, texts.get("targets_dialog_title"), true);
        selection = new LinkedHashSet<>(selected);
        JList<String> list = new JList<>(choices.toArray(String[]::new));
        list.setFixedCellHeight(Ui.px(28));
        list.setFixedCellWidth(Ui.px(200));
        JCheckBox box = new JCheckBox();
        box.setBorder(BorderFactory.createEmptyBorder(0, Ui.px(10), 0, Ui.px(10)));
        list.setCellRenderer((source, value, index, chosen, focus) -> {
            box.setText("\u2068" + value + "\u2069");
            box.setFont(Ui.fontFor(value, source.getFont()));
            box.setSelected(selection.contains(value));
            box.setBackground(chosen ? source.getSelectionBackground() : source.getBackground());
            box.setForeground(source.getForeground());
            box.setComponentOrientation(source.getComponentOrientation());
            return box;
        });
        list.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                int row = list.locationToIndex(e.getPoint());
                if (row >= 0 && list.getCellBounds(row, row).contains(e.getPoint()) && !e.isShiftDown() && !e.isControlDown()) toggle(list, List.of(choices.get(row)));
            }
        });
        list.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "toggle");
        list.getActionMap().put("toggle", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { toggle(list, list.getSelectedValuesList()); }
        });
        JButton apply = Ui.button(texts.get("apply"), false, e -> close(selection));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.TRAILING, Ui.px(8), 0));
        for (Component c : new Component[]{apply, Ui.button(texts.get("all_default"), false, e -> close(Set.of())), Ui.button(texts.get("cancel"), false, e -> dispose())}) buttons.add(c);
        JPanel body = new JPanel(new BorderLayout(0, Ui.px(12)));
        body.setBorder(BorderFactory.createEmptyBorder(Ui.px(16), Ui.px(16), Ui.px(16), Ui.px(16)));
        body.add(new JScrollPane(list));
        body.add(buttons, BorderLayout.SOUTH);
        setContentPane(body);
        getRootPane().setDefaultButton(apply);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        Ui.orient(this, texts);
        pack();
        setSize(Math.max(getWidth(), Ui.px(460)), Ui.px(440));
        setLocationRelativeTo(owner);
    }

    private void toggle(JList<String> list, List<String> values) {
        boolean all = selection.containsAll(values);
        for (String value : values) if (all) selection.remove(value); else selection.add(value);
        list.repaint();
    }

    private void close(Set<String> chosen) { result = chosen; dispose(); }

    /** Returns the chosen destinations (empty = all), or null if nothing should change. */
    static Set<String> choose(JFrame owner, Texts texts, List<String> choices, Set<String> selected) {
        TargetsDialog dialog = new TargetsDialog(owner, texts, choices, selected);
        dialog.setVisible(true);
        return dialog.result;
    }
}
