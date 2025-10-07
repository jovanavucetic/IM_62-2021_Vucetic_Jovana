package stacksort;

import java.awt.Graphics;
import java.awt.Rectangle;

public class LineShape extends Shape {
    private int x1, y1, x2, y2;

    public LineShape(int x1, int y1, int x2, int y2) { this.x1=x1; this.y1=y1; this.x2=x2; this.y2=y2; }

    @Override public void paint(Graphics g) {
        g.setColor(getEdgeColor());
        g.drawLine(x1, y1, x2, y2);
    }

    @Override public Rectangle getBounds() {
        int x = Math.min(x1, x2), y = Math.min(y1, y2);
        int w = Math.abs(x1 - x2), h = Math.abs(y1 - y2);
        return new Rectangle(x, y, w, h);
    }

    @Override public int  getX() { return x1; }
    @Override public int  getY() { return y1; }
    @Override public void setX(int x) { this.x1 = x; }
    @Override public void setY(int y) { this.y1 = y; }

    public int getX1() { return x1; } public int getY1() { return y1; }
    public int getX2() { return x2; } public int getY2() { return y2; }
    public void setX1(int v){x1=v;} public void setY1(int v){y1=v;}
    public void setX2(int v){x2=v;} public void setY2(int v){y2=v;}
}
