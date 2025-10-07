package stacksort;

import java.awt.Graphics;
import java.awt.Rectangle;

public class PointShape extends Shape {
    private int x, y;
    public PointShape() {}
    public PointShape(int x, int y) { this.x=x; this.y=y; }

    @Override public void paint(Graphics g){
        g.setColor(getEdgeColor());
        g.drawLine(x-2,y, x+2,y);
        g.drawLine(x,y-2, x,y+2);
    }

    @Override public Rectangle getBounds(){ return new Rectangle(x-3,y-3,6,6); }

    @Override public int  getX(){ return x; }
    @Override public int  getY(){ return y; }
    @Override public void setX(int v){ x=v; }
    @Override public void setY(int v){ y=v; }
}
