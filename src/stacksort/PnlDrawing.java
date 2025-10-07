package stacksort;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Panel za crtanje i selekciju oblika.
 * Drži listu oblika, undo/redo stekove i komande.
 */
public class PnlDrawing extends JPanel {

    // ===== Alati za crtanje/selekciju =====
    public enum Tool { SELECT, POINT, LINE, RECT, CIRCLE, DONUT }

    private Tool tool = Tool.SELECT;

    // ===== Model =====
    private final java.util.List<Shape> shapes = new ArrayList<>();
    private Shape currentSelection;

    // za Line alat: prvi klik
    private PointShape lineP1;

    // Undo/Redo
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    // callback kad se promeni stanje undo/redo
    private Runnable onUndoRedoStateChanged;

    public PnlDrawing() {
        setBackground(Color.WHITE);

        MouseAdapter ma = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        };
        addMouseListener(ma);
    }

    /* -------------------- JAVNI API -------------------- */

    public void setTool(Tool t) {
        this.tool = (t == null ? Tool.SELECT : t);
        if (tool != Tool.LINE) lineP1 = null;
        repaint();
    }
    public Tool getTool() { return tool; }

    public Shape getCurrentSelection() { return currentSelection; }

    public boolean canUndo() { return !undoStack.isEmpty(); }
    public boolean canRedo() { return !redoStack.isEmpty(); }

    public void setOnUndoRedoStateChanged(Runnable r) { this.onUndoRedoStateChanged = r; }
    void fireUndoRedoChanged() { if (onUndoRedoStateChanged != null) onUndoRedoStateChanged.run(); }

    public void perform(Command cmd) {
        if (cmd == null) return;
        cmd.execute();
        undoStack.push(cmd);
        redoStack.clear();
        repaint();
        fireUndoRedoChanged();
    }

    public void undo() {
        if (undoStack.isEmpty()) return;
        Command c = undoStack.pop();
        c.undo();
        redoStack.push(c);
        repaint();
        fireUndoRedoChanged();
    }

    public void redo() {
        if (redoStack.isEmpty()) return;
        Command c = redoStack.pop();
        c.execute();
        undoStack.push(c);
        repaint();
        fireUndoRedoChanged();
    }

    public void clearAll() {
        shapes.clear();
        currentSelection = null;
        lineP1 = null;
        undoStack.clear();
        redoStack.clear();
        repaint();
        fireUndoRedoChanged();
    }

    public List<Shape> getShapes() { return shapes; }

    public int deleteDirect(Shape s) {
        int idx = shapes.indexOf(s);
        if (idx >= 0) {
            shapes.remove(idx);
            if (currentSelection == s) currentSelection = null;
        }
        repaint();
        return idx;
    }

    public void insertDirect(int index, Shape s) {
        if (index < 0 || index > shapes.size()) shapes.add(s);
        else shapes.add(index, s);
        repaint();
    }

    /* -------------------- UI – crtanje & selekcija -------------------- */

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        for (Shape s : shapes) s.paint(g);

        if (currentSelection != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setXORMode(Color.WHITE);
                g2.setColor(Color.BLACK);
                currentSelection.paint(g2);
            } finally {
                g2.dispose();
            }
        }
    }

    private void handleClick(int x, int y) {
        switch (tool) {
            case SELECT -> doSelect(x, y);
            case POINT  -> perform(new AddShapeCommand(this, new PointShape(x, y)));
            case LINE   -> handleLineClick(x, y);
            case RECT   -> addRectangleFromDialog(x, y);
            case CIRCLE -> addCircleFromDialog(x, y);
            case DONUT  -> addDonutFromDialog(x, y);
        }
    }

    private void doSelect(int x, int y) {
        Shape hit = null;
        for (int i = shapes.size() - 1; i >= 0; i--) {
            Shape s = shapes.get(i);
            if (hit(s, x, y)) { hit = s; break; }
        }
        currentSelection = hit; // null ako je klik na prazno
        repaint();
        fireUndoRedoChanged();
    }

    /** Provera da li (x,y) "pogađa" oblik s. */
    private boolean hit(Shape s, int x, int y) {
        // Point ~ mali krug/kvadrat oko tačke
        if (s instanceof PointShape p) {
            int dx = x - p.getX(), dy = y - p.getY();
            return dx*dx + dy*dy <= 16; // r≈4px
        }
        // Line – distanca do duži
        if (s instanceof LineShape l) {
            return distancePointToSegmentSq(
                    x, y, l.getX(), l.getY(), l.getX2(), l.getY2()) <= 9.0; // r≈3px
        }
        // Rectangle – contains
        if (s instanceof RectangleShape r) {
            return x >= r.getX() && x <= r.getX() + r.getWidth()
                && y >= r.getY() && y <= r.getY() + r.getHeight();
        }
        // Circle – centar + poluprečnik
        if (s instanceof CircleShape c) {
            int dx = x - c.getX(), dy = y - c.getY();
            int rr = c.getRadius(); return dx*dx + dy*dy <= rr*rr;
        }
        // Donut – koristimo bounding box (spoljašnji krug) da izbegnemo oslanjanje
        // na ime gettera (getRadius/getOuterRadius...). Ovo radi za selekciju.
        if (s instanceof DonutShape d) {
            Rectangle b = d.getBounds();               // očekujemo da klasa ima getBounds()
            int cx = b.x + b.width/2;
            int cy = b.y + b.height/2;
            int r  = Math.max(b.width, b.height)/2;    // spoljašnji poluprečnik
            int dx = x - cx, dy = y - cy;
            return dx*dx + dy*dy <= r*r;
        }
        return false;
    }

    private static double distancePointToSegmentSq(double px, double py,
                                                   double x1, double y1,
                                                   double x2, double y2) {
        double vx = x2 - x1, vy = y2 - y1;
        double wx = px - x1, wy = py - y1;
        double c1 = wx*vx + wy*vy;
        if (c1 <= 0) return wx*wx + wy*wy;
        double c2 = vx*vx + vy*vy;
        if (c2 <= c1) {
            double dx = px - x2, dy = py - y2;
            return dx*dx + dy*dy;
        }
        double b = c1 / c2;
        double bx = x1 + b*vx, by = y1 + b*vy;
        double dx = px - bx, dy = py - by;
        return dx*dx + dy*dy;
    }

    private void handleLineClick(int x, int y) {
        if (lineP1 == null) {
            lineP1 = new PointShape(x, y);
        } else {
            LineShape ln = new LineShape(lineP1.getX(), lineP1.getY(), x, y);
            lineP1 = null;
            perform(new AddShapeCommand(this, ln));
        }
    }

    /* -------------------- Dijalozi (prosleđujemo owner) -------------------- */

    private void addRectangleFromDialog(int x, int y) {
        RectangleShape draft = new RectangleShape(x, y, 80, 50);
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        DlgRectangle dlg = new DlgRectangle(owner, draft);
        dlg.setVisible(true);
        if (!dlg.isConfirmed()) return;
        perform(new AddShapeCommand(this, dlg.getRect()));
    }

    private void addCircleFromDialog(int x, int y) {
        CircleShape draft = new CircleShape(x, y, 40);
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        DlgCircle dlg = new DlgCircle(owner, draft);
        dlg.setVisible(true);
        if (!dlg.isConfirmed()) return;
        perform(new AddShapeCommand(this, dlg.getCircle()));
    }

    private void addDonutFromDialog(int x, int y) {
        DonutShape draft = new DonutShape(x, y, 60, 25);
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        DlgDonut dlg = new DlgDonut(owner, draft);
        dlg.setVisible(true);
        if (!dlg.isConfirmed()) return;
        perform(new AddShapeCommand(this, dlg.getDonut()));
    }
}