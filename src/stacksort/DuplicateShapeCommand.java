package stacksort;

import java.io.*;

/** Duplira selektovani oblik (pomeren +15,+15), undo/redo. */
public class DuplicateShapeCommand implements Command, Serializable {
    private static final long serialVersionUID = 1L;

    private final PnlDrawing pnl;
    private final Shape original;
    private Shape copy;

    public DuplicateShapeCommand(PnlDrawing pnl, Shape original) {
        this.pnl = pnl; this.original = original;
    }

    @Override public void execute() {
        copy = deepCopy(original);
        if (copy != null) {
            copy.setX(copy.getX() + 15);
            copy.setY(copy.getY() + 15);
            pnl.getShapes().add(copy);
            pnl.repaint(); pnl.fireUndoRedoChanged();
        }
    }
    @Override public void undo() {
        if (copy != null) {
            pnl.getShapes().remove(copy);
            pnl.repaint(); pnl.fireUndoRedoChanged();
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends Serializable> T deepCopy(T obj){
        if (obj==null) return null;
        try {
            ByteArrayOutputStream bos=new ByteArrayOutputStream();
            try(ObjectOutputStream out=new ObjectOutputStream(bos)){ out.writeObject(obj); }
            try(ObjectInputStream in=new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()))){
                return (T) in.readObject();
            }
        } catch(Exception e){ throw new RuntimeException(e); }
    }
}
