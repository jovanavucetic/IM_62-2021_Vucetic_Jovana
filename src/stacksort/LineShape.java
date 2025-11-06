package stacksort;

import java.awt.*;

/** Linija (x1,y1)–(x2,y2) sa bojom ivice. */
public class LineShape extends Shape {
    private int x1, y1, x2, y2;

    public LineShape(int x1, int y1, int x2, int y2) {
        this.x1 = x1; this.y1 = y1; this.x2 = x2; this.y2 = y2;
    }

    @Override
    public void paint(Graphics g) {
        g.setColor(getEdgeColor());
        g.drawLine(x1, y1, x2, y2);
    }

    /** Mali buffer oko linije, koristi se samo za layout/scroll; vizuelni highlight je u PnlDrawing. */
    @Override
    public Rectangle getBounds() {
        int x = Math.min(x1, x2);
        int y = Math.min(y1, y2);
        int w = Math.abs(x1 - x2);
        int h = Math.abs(y1 - y2);
        return new Rectangle(x - 3, y - 3, w + 6, h + 6);
    }

    @Override public int  getX() { return x1; }
    @Override public int  getY() { return y1; }
    @Override public void setX(int v) { x1 = v; }
    @Override public void setY(int v) { y1 = v; }

    public int getX1() { return x1; }
    public int getY1() { return y1; }
    public int getX2() { return x2; }
    public int getY2() { return y2; }

    public void setX1(int v) { x1 = v; }
    public void setY1(int v) { y1 = v; }
    public void setX2(int v) { x2 = v; }
    public void setY2(int v) { y2 = v; }
}
