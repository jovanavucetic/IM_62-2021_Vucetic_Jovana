package stacksort;

import java.io.*;
import java.util.List;

/** Zamenjuje selektovani oblik njegovom izmenjenom kopijom (undo/redo). */
public class UpdateShapeCommand implements Command, Serializable {
    private static final long serialVersionUID = 1L;

    private final PnlDrawing pnl;
    private final int index;     // indeks cilja u listi
    private final Shape before;  // duboka kopija pre izmene
    private final Shape after;   // duboka kopija posle izmene

    public UpdateShapeCommand(PnlDrawing pnl, Shape target, Shape editedCopy) {
        this.pnl = pnl;
        List<Shape> list = pnl.getShapes();
        this.index  = (target == null ? -1 : list.indexOf(target));
        this.before = deepCopy(target);
        this.after  = deepCopy(editedCopy);
    }

    @Override public void execute() {
        if (index < 0) return;
        List<Shape> list = pnl.getShapes();
        list.set(index, deepCopy(after));          // zameni
        pnl.setCurrentSelection(list.get(index));  // ⬅ selekcija na novu instancu
        pnl.repaint();
        pnl.fireUndoRedoChanged();
    }

    @Override public void undo() {
        if (index < 0) return;
        List<Shape> list = pnl.getShapes();
        list.set(index, deepCopy(before));         // vrati staro
        pnl.setCurrentSelection(list.get(index));  // ⬅ selekcija na vraćenu instancu
        pnl.repaint();
        pnl.fireUndoRedoChanged();
    }

    @SuppressWarnings("unchecked")
    private static <T extends Serializable> T deepCopy(T obj) {
        if (obj == null) return null;
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            try (ObjectOutputStream out = new ObjectOutputStream(bos)) { out.writeObject(obj); }
            try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()))) {
                return (T) in.readObject();
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Deep copy failed", e);
        }
    }
}
