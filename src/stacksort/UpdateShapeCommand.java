package stacksort;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.io.IOException;
import java.util.List;

/**
 * Komanda koja zamenjuje selektovani oblik njegovom izmenjenom kopijom,
 * uz podršku za undo/redo.
 */
public class UpdateShapeCommand implements Command, Serializable {

    private static final long serialVersionUID = 1L;

    private final PnlDrawing pnl;
    private final int index;          // indeks target-a u listi
    private final Shape before;       // duboka kopija pre izmene
    private final Shape after;        // duboka kopija posle izmene

    /**
     * @param pnl panel sa listom oblika
     * @param target trenutno selektovani oblik (u listi)
     * @param editedCopy izmenjena verzija (npr. iz dijaloga) – može biti novi objekat
     */
    public UpdateShapeCommand(PnlDrawing pnl, Shape target, Shape editedCopy) {
        this.pnl = pnl;

        // nađi indeks cilja u listi
        List<Shape> list = pnl.getShapes();
        this.index = (target == null ? -1 : list.indexOf(target));

        // sačuvaj duboke kopije za undo/redo
        this.before = deepCopy(target);
        this.after  = deepCopy(editedCopy);
    }

    @Override
    public void execute() {
        if (index < 0) return;
        List<Shape> list = pnl.getShapes();
        list.set(index, deepCopy(after));   // zameni izmenom
        pnl.repaint();
        pnl.fireUndoRedoChanged();          // obavesti toolbar (package-private u istom paketu)
    }

    @Override
    public void undo() {
        if (index < 0) return;
        List<Shape> list = pnl.getShapes();
        list.set(index, deepCopy(before));  // vrati na staro
        pnl.repaint();
        pnl.fireUndoRedoChanged();
    }

    /* ----------------- util: deep copy preko (de)serializacije ----------------- */

    @SuppressWarnings("unchecked")
    private static <T extends Serializable> T deepCopy(T obj) {
        if (obj == null) return null;
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            try (ObjectOutputStream out = new ObjectOutputStream(bos)) {
                out.writeObject(obj);
            }
            try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()))) {
                return (T) in.readObject();
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Deep copy failed", e);
        }
    }
}
