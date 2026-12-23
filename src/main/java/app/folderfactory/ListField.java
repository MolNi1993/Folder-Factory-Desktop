package app.folderfactory;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseWheelEvent;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import javax.swing.undo.CompoundEdit;
import javax.swing.undo.UndoManager;

/** A field for folder names, one per line, with undo, a context menu and file drop. */
final class ListField extends JScrollPane {
    /** Typing without a longer pause is undone in one step. */
    private static final long UNDO_PAUSE_NANOS = 700_000_000;
    private final JTextArea area = new JTextArea();
    private final UndoManager undo = new UndoManager();
    private final Font font;
    private final Timer changed;
    private CompoundEdit step;
    private long lastEdit;

    /** @param changed called shortly after the text has changed */
    ListField(Texts texts, int rows, String accessibleName, Runnable changed, Consumer<List<Path>> dropped) {
        area.setRows(rows);
        area.getAccessibleContext().setAccessibleName(accessibleName);
        area.setFocusTraversalKeys(java.awt.KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null); // a tab is not allowed in names
        area.setFocusTraversalKeys(java.awt.KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);
        font = area.getFont();
        this.changed = new Timer(150, e -> { fitFont(); changed.run(); });
        this.changed.setRepeats(false);
        setViewportView(area);
        setHorizontalScrollBarPolicy(HORIZONTAL_SCROLLBAR_AS_NEEDED);
        undo.setLimit(500);
        area.getDocument().addUndoableEditListener(e -> {
            long now = System.nanoTime();
            if (step == null || now - lastEdit > UNDO_PAUSE_NANOS) {
                endStep();
                step = new CompoundEdit();
                step.addEdit(e.getEdit());
                undo.addEdit(step);
            } else step.addEdit(e.getEdit());
            lastEdit = now;
        });
        area.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { ListField.this.changed.restart(); }
            @Override public void removeUpdate(DocumentEvent e) { ListField.this.changed.restart(); }
            @Override public void changedUpdate(DocumentEvent e) {}
        });
        int menuKey = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        key(KeyEvent.VK_Z, menuKey, this::undo);
        key(KeyEvent.VK_Y, menuKey, this::redo);
        key(KeyEvent.VK_Z, menuKey | InputEvent.SHIFT_DOWN_MASK, this::redo);
        area.setComponentPopupMenu(menu(texts));
        FileDrop.install(this, dropped);
        addMouseWheelListener(this::passOn);
    }

    private void key(int code, int modifiers, Runnable action) {
        String name = "folderfactory-" + code + "-" + modifiers;
        area.getInputMap().put(KeyStroke.getKeyStroke(code, modifiers), name);
        area.getActionMap().put(name, new AbstractAction() { @Override public void actionPerformed(java.awt.event.ActionEvent e) { action.run(); } });
    }

    private void endStep() { if (step != null) { step.end(); step = null; } }
    private void undo() { endStep(); if (undo.canUndo()) undo.undo(); }
    private void redo() { endStep(); if (undo.canRedo()) undo.redo(); }

    private JPopupMenu menu(Texts texts) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem back = item(menu, texts.get("edit_undo"), this::undo);
        menu.addSeparator();
        JMenuItem cut = item(menu, texts.get("edit_cut"), area::cut), copy = item(menu, texts.get("edit_copy"), area::copy);
        item(menu, texts.get("edit_paste"), area::paste);
        menu.addSeparator();
        item(menu, texts.get("edit_select_all"), area::selectAll);
        menu.addPopupMenuListener(new PopupMenuListener() {
            @Override public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
                area.requestFocusInWindow();
                endStep();
                back.setEnabled(undo.canUndo());
                boolean selected = area.getSelectionStart() != area.getSelectionEnd();
                cut.setEnabled(selected);
                copy.setEnabled(selected);
            }
            @Override public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {}
            @Override public void popupMenuCanceled(PopupMenuEvent e) {}
        });
        Ui.orient(menu, texts);
        return menu;
    }

    private static JMenuItem item(JPopupMenu menu, String text, Runnable action) {
        JMenuItem item = menu.add(text);
        item.addActionListener(e -> action.run());
        return item;
    }

    /** At the end of this field, the mouse wheel moves the page around it. */
    private void passOn(MouseWheelEvent e) {
        JScrollBar bar = getVerticalScrollBar();
        boolean atEnd = !bar.isVisible() || (e.getWheelRotation() < 0 ? bar.getValue() <= bar.getMinimum() : bar.getValue() + bar.getVisibleAmount() >= bar.getMaximum());
        if (atEnd && SwingUtilities.getAncestorOfClass(JScrollPane.class, this) instanceof JScrollPane page) page.dispatchEvent(SwingUtilities.convertMouseEvent(this, e, page));
    }

    String text() { return area.getText(); }

    void focus() { area.requestFocusInWindow(); }

    ArrayList<String> names() { return FolderPlan.parse(area.getText()); }

    /** Replaces the text in one step that can be undone. */
    void replace(String text) {
        endStep();
        area.setText(text);
        endStep();
        area.setCaretPosition(0);
        update();
    }

    /** Sets the text of the last session; there is nothing to undo. */
    void restore(String text) {
        area.setText(text);
        area.setCaretPosition(0);
        endStep();
        undo.discardAllEdits();
        fitFont();
        changed.stop();
    }

    /** Reports a pending change at once. */
    private void update() {
        changed.stop();
        for (var listener : changed.getActionListeners()) listener.actionPerformed(null);
    }

    /** Names can be in any script, whatever the interface language is. */
    private void fitFont() {
        Font fitting = Ui.fontFor(area.getText(), font);
        if (!fitting.equals(area.getFont())) area.setFont(fitting);
    }

    @Override public Dimension getPreferredSize() {
        return new Dimension(Ui.px(200), area.getFontMetrics(font).getHeight() * area.getRows() + Ui.px(20));
    }
}
