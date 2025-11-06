package stacksort;

import java.io.Serializable;

/** Dodavanje oblika u panel, sa undo/redo. */
public class AddShapeCommand implements Command, Serializable {
    private static final long serialVersionUID = 1L;

    private final PnlDrawing panel;
    private final Shape shape;
    private boolean executed = false;

    public AddShapeCommand(PnlDrawing panel, Shape shape) {
        this.panel = panel;
        this.shape = shape;
    }

    @Override
    public void execute() {
        if (!executed) {
            panel.getShapes().add(shape);
            executed = true;
        }
        panel.repaint();
        panel.fireUndoRedoChanged();
    }

    @Override
    public void undo() {
        if (executed) {
            panel.getShapes().remove(shape);
            panel.repaint();
            panel.fireUndoRedoChanged();
        }
    }
}
