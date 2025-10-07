package stacksort;

public class DeleteShapeCommand implements Command {

    private final PnlDrawing pnl;
    private final Shape target;
    private int removedIndex = -1;

    public DeleteShapeCommand(PnlDrawing pnl, Shape target) {
        this.pnl = pnl;
        this.target = target;
    }

    @Override
    public void execute() {
        if (target == null) return;
        // dobijamo indeks iz helpera u panelu
        removedIndex = pnl.deleteDirect(target);
        pnl.repaint();
        pnl.fireUndoRedoChanged();
    }

    @Override
    public void undo() {
        if (target == null) return;
        // vratimo element na isti indeks
        pnl.insertDirect(removedIndex, target);
        pnl.repaint();
        pnl.fireUndoRedoChanged();
    }
}
