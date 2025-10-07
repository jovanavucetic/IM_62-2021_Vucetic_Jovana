package stacksort;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class RectangleShape extends Shape {
    private int x, y, width, height;

    public RectangleShape(int x, int y, int w, int h, Color edge, Color fill){
        this.x=x; this.y=y; this.width=w; this.height=h;
        setEdgeColor(edge); setFillColor(fill);
    }

    // overload koji koriste dijalozi
    public RectangleShape(int x, int y, int w, int h){
        this(x, y, w, h, Color.BLACK, new Color(230,230,230));
    }

    @Override public void paint(Graphics g) {
        g.setColor(getFillColor()); g.fillRect(x, y, width, height);
        g.setColor(getEdgeColor()); g.drawRect(x, y, width, height);
    }

    @Override public Rectangle getBounds() { return new Rectangle(x, y, width, height); }

    @Override public int  getX(){ return x; }
    @Override public int  getY(){ return y; }
    @Override public void setX(int v){ x = v; }
    @Override public void setY(int v){ y = v; }

    public int getWidth(){ return width; }
    public int getHeight(){ return height; }
    public void setWidth(int w){ width = w; }
    public void setHeight(int h){ height = h; }
}
