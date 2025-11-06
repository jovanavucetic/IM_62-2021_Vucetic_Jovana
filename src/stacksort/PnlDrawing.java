package stacksort;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;

public class PnlDrawing extends JPanel {

    public enum Tool { SELECT, POINT, LINE, RECT, CIRCLE, DONUT }

    private Tool tool = Tool.SELECT;
    private final java.util.List<Shape> shapes = new ArrayList<>();
    private Shape currentSelection;

    // za Line: pamtimo prvi klik
    private PointShape lineP1;

    // undo/redo
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();
    private Runnable onUndoRedoStateChanged;

    // boja i debljina za HIGHLIGHT
    private static final Color SEL_COLOR = new Color(0, 102, 255); // jarka plava
    private static final Stroke SEL_STROKE_THICK = new BasicStroke(2.5f);
    private static final Stroke SEL_STROKE_LINE  = new BasicStroke(3.0f);

    public PnlDrawing() {
        setBackground(Color.WHITE);
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { handleClick(e.getX(), e.getY()); }
        });
    }

    /* ===== API ===== */
    public void setTool(Tool t) { tool = (t==null?Tool.SELECT:t); if (tool!=Tool.LINE) lineP1=null; repaint(); }
    public Tool getTool(){ return tool; }

    public java.util.List<Shape> getShapes(){ return shapes; }

    public Shape getCurrentSelection(){ return currentSelection; }
    public void setCurrentSelection(Shape s){ currentSelection = s; repaint(); fireUndoRedoChanged(); }

    public boolean canUndo(){ return !undoStack.isEmpty(); }
    public boolean canRedo(){ return !redoStack.isEmpty(); }
    public void setOnUndoRedoStateChanged(Runnable r){ onUndoRedoStateChanged = r; }
    void fireUndoRedoChanged(){ if (onUndoRedoStateChanged!=null) onUndoRedoStateChanged.run(); }

    public void perform(Command cmd){
        if (cmd==null) return;
        cmd.execute();
        undoStack.push(cmd);
        redoStack.clear();
        repaint();
        fireUndoRedoChanged();
    }
    public void undo(){
        if (undoStack.isEmpty()) return;
        Command c = undoStack.pop();
        c.undo();
        redoStack.push(c);
        repaint();
        fireUndoRedoChanged();
    }
    public void redo(){
        if (redoStack.isEmpty()) return;
        Command c = redoStack.pop();
        c.execute();
        undoStack.push(c);
        repaint();
        fireUndoRedoChanged();
    }
    public void clearAll(){
        shapes.clear(); currentSelection=null; lineP1=null;
        undoStack.clear(); redoStack.clear();
        repaint(); fireUndoRedoChanged();
    }

    // direktno za komande
    public int deleteDirect(Shape s){
        int idx = shapes.indexOf(s);
        if (idx>=0){
            shapes.remove(idx);
            if (currentSelection==s) currentSelection=null;
        }
        repaint();
        return idx;
    }
    public void insertDirect(int index, Shape s){
        if (index<0 || index>shapes.size()) shapes.add(s);
        else shapes.add(index, s);
        repaint();
    }

    /* ===== Crtanje ===== */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // 1) oblici
        for (Shape s : shapes) s.paint(g);

        // 2) highlight selektovanog – jasno obojena kontura preko oblika
        if (currentSelection != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(SEL_COLOR);

            if (currentSelection instanceof LineShape l) {
                g2.setStroke(SEL_STROKE_LINE);
                g2.drawLine(l.getX1(), l.getY1(), l.getX2(), l.getY2());
            } else if (currentSelection instanceof RectangleShape r) {
                g2.setStroke(SEL_STROKE_THICK);
                g2.drawRect(r.getX(), r.getY(), r.getWidth(), r.getHeight());
            } else if (currentSelection instanceof CircleShape c) {
                int d = c.getRadius()*2;
                g2.setStroke(SEL_STROKE_THICK);
                g2.drawOval(c.getX()-c.getRadius(), c.getY()-c.getRadius(), d, d);
            } else if (currentSelection instanceof DonutShape d) {
                g2.setStroke(SEL_STROKE_THICK);
                // spoljašnji krug
                int R = d.getOuterR();
                g2.drawOval(d.getX()-R, d.getY()-R, R*2, R*2);
                // unutrašnji krug
                int r = d.getInnerR();
                g2.drawOval(d.getX()-r, d.getY()-r, r*2, r*2);
            } else if (currentSelection instanceof PointShape p) {
                g2.setStroke(SEL_STROKE_LINE);
                g2.drawLine(p.getX()-4, p.getY(), p.getX()+4, p.getY());
                g2.drawLine(p.getX(), p.getY()-4, p.getX(), p.getY()+4);
            }
            g2.dispose();
        }
    }

    private void handleClick(int x, int y) {
        switch (tool) {
            case SELECT -> doSelect(x, y);
            case POINT  -> addPointFromDialog(x, y);
            case LINE   -> handleLineClick(x, y);
            case RECT   -> addRectangleFromDialog(x, y);
            case CIRCLE -> addCircleFromDialog(x, y);
            case DONUT  -> addDonutFromDialog(x, y);
        }
    }

    private void doSelect(int x, int y) {
        Shape hit = null;
        for (int i = shapes.size()-1; i>=0; i--) {
            Shape s = shapes.get(i);
            if (hit(s, x, y)) { hit = s; break; }
        }
        setCurrentSelection(hit);
    }

    /** precizan hit-test sa malom tolerancijom za Line */
    private boolean hit(Shape s, int x, int y) {
        if (s instanceof PointShape p) {
            int dx=x-p.getX(), dy=y-p.getY(); return dx*dx+dy*dy <= 16;
        }
        if (s instanceof LineShape l) {
            Line2D ln = new Line2D.Double(l.getX1(), l.getY1(), l.getX2(), l.getY2());
            return ln.ptSegDist(x, y) <= 3.0; // usko, da ne izgleda kao “veliki pravougaonik”
        }
        if (s instanceof RectangleShape r) {
            return x>=r.getX() && x<=r.getX()+r.getWidth()
                && y>=r.getY() && y<=r.getY()+r.getHeight();
        }
        if (s instanceof CircleShape c) {
            int dx=x-c.getX(), dy=y-c.getY();
            return dx*dx + dy*dy <= c.getRadius()*c.getRadius();
        }
        if (s instanceof DonutShape d) {
            int dx = x-d.getX(), dy = y-d.getY();
            int rr = dx*dx + dy*dy;
            int R = d.getOuterR(), r = d.getInnerR();
            return rr<=R*R && rr>=r*r;
        }
        return false;
    }

    /* ===== Dodavanje preko dijaloga ===== */

    private void addPointFromDialog(int x, int y) {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        DlgPoint dlg = new DlgPoint(owner, new PointShape(x,y), true);
        dlg.setVisible(true);
        if (!dlg.isConfirmed()) return;
        perform(new AddShapeCommand(this, dlg.getPoint()));
    }

    /** LINE: dva klika; posle drugog – dijalog (X,Y prvog kraja + boja). */
    private void handleLineClick(int x, int y) {
        if (lineP1 == null) { lineP1 = new PointShape(x,y); repaint(); return; }
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        DlgLine dlg = new DlgLine(owner, lineP1.getX(), lineP1.getY(), x, y);
        dlg.setVisible(true);
        lineP1 = null;
        if (!dlg.isConfirmed()) return;
        perform(new AddShapeCommand(this, dlg.getLine()));
    }

    private void addRectangleFromDialog(int x, int y) {
        RectangleShape draft = new RectangleShape(x, y, 80, 50);
        Frame ow = (Frame) SwingUtilities.getWindowAncestor(this);
        DlgRectangle dlg = new DlgRectangle(ow, draft);
        dlg.setVisible(true);
        if (!dlg.isConfirmed()) return;
        perform(new AddShapeCommand(this, dlg.getRect()));
    }

    private void addCircleFromDialog(int x, int y) {
        CircleShape draft = new CircleShape(x, y, 40);
        Frame ow = (Frame) SwingUtilities.getWindowAncestor(this);
        DlgCircle dlg = new DlgCircle(ow, draft);
        dlg.setVisible(true);
        if (!dlg.isConfirmed()) return;
        perform(new AddShapeCommand(this, dlg.getCircle()));
    }

    private void addDonutFromDialog(int x, int y) {
        DonutShape draft = new DonutShape(x, y, 60, 25);
        Frame ow = (Frame) SwingUtilities.getWindowAncestor(this);
        DlgDonut dlg = new DlgDonut(ow, draft);
        dlg.setVisible(true);
        if (!dlg.isConfirmed()) return;
        perform(new AddShapeCommand(this, dlg.getDonut()));
    }
}
