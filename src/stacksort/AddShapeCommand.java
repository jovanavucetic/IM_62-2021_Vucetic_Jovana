package stacksort;

public class AddShapeCommand implements Command {

    private final PnlDrawing panel;
    private final Shape shape;
    private boolean executed = false;

    public AddShapeCommand(PnlDrawing panel, Shape shape) {
        this.panel = panel;
        this.shape = shape;
    }

    @Override
    public void execute() {
        // Dodaj oblik u panel
        panel.getShapes().add(shape);
        executed = true;

        // Osveži prikaz i stanje Undo/Redo
        panel.repaint();
        panel.fireUndoRedoChanged();
    }

    @Override
    public void undo() {
        // Vrati stanje – ukloni isti oblik
        if (executed) {
            panel.getShapes().remove(shape);

            // Osveži prikaz i stanje Undo/Redo
            panel.repaint();
            panel.fireUndoRedoChanged();
        }
    }
}

