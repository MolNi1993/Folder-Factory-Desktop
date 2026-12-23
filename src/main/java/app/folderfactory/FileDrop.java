package app.folderfactory;

import java.awt.Component;
import java.awt.Container;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.event.InputEvent;
import java.io.File;
import java.net.URI;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.TransferHandler;
import javax.swing.text.JTextComponent;

/** Accepts files and folders that are dropped on a component. Text fields keep their own handling of text. */
final class FileDrop extends TransferHandler {
    private static final DataFlavor URI_LIST = flavor();
    private final Consumer<List<Path>> action;
    /** The handler that the text field had before, or null. */
    private final TransferHandler text;

    private FileDrop(Consumer<List<Path>> action, TransferHandler text) { this.action = action; this.text = text; }

    private static DataFlavor flavor() {
        try { return new DataFlavor("text/uri-list;class=java.lang.String"); } catch (ClassNotFoundException ex) { throw new IllegalStateException(ex); }
    }

    /** Swing hands a drop to the innermost component that has a handler, so every component gets one. Inner areas installed before keep theirs. */
    static void install(Component c, Consumer<List<Path>> action) {
        if (c instanceof JComponent j && !(j.getTransferHandler() instanceof FileDrop))
            j.setTransferHandler(new FileDrop(action, j instanceof JTextComponent t && t.isEditable() ? t.getTransferHandler() : null));
        if (c instanceof Container p) for (Component child : p.getComponents()) install(child, action);
    }

    private static boolean files(TransferSupport support) {
        return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor) || support.isDataFlavorSupported(URI_LIST);
    }

    @Override public boolean canImport(TransferSupport support) {
        if (!files(support)) return text != null && text.canImport(support);
        if (support.isDrop() && (support.getSourceDropActions() & COPY) != 0) support.setDropAction(COPY);
        return support.isDrop() || text != null;
    }

    @Override public boolean importData(TransferSupport support) {
        if (!files(support)) return text != null && text.importData(support);
        if (!canImport(support)) return false;
        List<Path> paths = new ArrayList<>();
        try {
            Transferable data = support.getTransferable();
            if (support.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                for (Object file : (List<?>) data.getTransferData(DataFlavor.javaFileListFlavor)) paths.add(((File) file).toPath());
            } else for (String line : ((String) data.getTransferData(URI_LIST)).split("\\R")) {
                if (line.startsWith("file:")) paths.add(Path.of(URI.create(line.trim())));
            }
        } catch (Exception ex) { return false; }
        if (paths.isEmpty()) return text != null && text.importData(support); // for example a link from a browser
        action.accept(paths);
        return true;
    }

    // Copying and moving selected text must keep working.
    @Override public int getSourceActions(JComponent c) { return text == null ? NONE : text.getSourceActions(c); }
    @Override public void exportAsDrag(JComponent c, InputEvent e, int action) { if (text != null) text.exportAsDrag(c, e, action); }
    @Override public void exportToClipboard(JComponent c, Clipboard clipboard, int action) { if (text != null) text.exportToClipboard(c, clipboard, action); }
}
