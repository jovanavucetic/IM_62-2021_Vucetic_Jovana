package stacksort;

import java.io.Serializable;
import java.util.List;

/** Menja redosled (z-index) selektovanog oblika u listi. Undo/Redo podržan. */
public class ReorderShapeCommand implements Command, Serializable {

    private static final long serialVersionUID = 1L;

    public enum Direction {
        /** Prebaci skroz na kraj liste (crta se poslednji → na vrhu). */
        BRING_TO_FRONT,
        /** Prebaci skroz na početak liste (crta se prvi → na dnu). */
        SEND_TO_BACK,
        /** Pomeri za jedno mesto unapred (bliže vrhu). */
        BRING_FORWARD,
        /** Pomeri za jedno mesto unazad (bliže dnu). */
        SEND_BACKWARD
    }

    private final PnlDrawing pnl;
    private final Shape target;
    private final Direction dir;

    private int oldIndex = -1;
    private int newIndex = -1;

    public ReorderShapeCommand(PnlDrawing pnl, Shape target, Direction dir) {
        this.pnl = pnl;
        this.target = target;
        this.dir = dir;
    }

    @Override
    public void execute() {
        if (target == null) return;
        List<Shape> list = pnl.getShapes();
        oldIndex = list.indexOf(target);
        if (oldIndex < 0) return;

        newIndex = switch (dir) {
            case BRING_TO_FRONT -> list.size() - 1;
            case SEND_TO_BACK   -> 0;
            case BRING_FORWARD  -> Math.min(oldIndex + 1, list.size() - 1);
            case SEND_BACKWARD  -> Math.max(oldIndex - 1, 0);
        };

        if (newIndex == oldIndex) return;

        list.remove(oldIndex);
        list.add(newIndex, target);

        pnl.setCurrentSelection(target);
        pnl.repaint();
        pnl.fireUndoRedoChanged();
    }

    @Override
    public void undo() {
        if (target == null || oldIndex < 0 || newIndex < 0) return;
        List<Shape> list = pnl.getShapes();

        int cur = list.indexOf(target);
        if (cur >= 0) list.remove(cur);
        int idx = Math.max(0, Math.min(oldIndex, list.size()));
        list.add(idx, target);

        pnl.setCurrentSelection(target);
        pnl.repaint();
        pnl.fireUndoRedoChanged();
    }
}
