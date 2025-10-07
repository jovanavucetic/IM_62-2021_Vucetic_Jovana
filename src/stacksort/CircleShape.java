package stacksort;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

/** Krug (centar x,y i poluprečnik r) */
public class CircleShape extends Shape {

    private int x, y, radius;

    public CircleShape(int x, int y, int r, Color edge, Color fill) {
        this.x = x;
        this.y = y;
        this.radius = r;
        setEdgeColor(edge);
        setFillColor(fill);
    }

    /** Pomoćni konstruktor sa podrazumevanim bojama */
    public CircleShape(int x, int y, int r) {
        this(x, y, r, Color.BLACK, new Color(230, 230, 230));
    }

    @Override
    public void paint(Graphics g) {
        int d = radius * 2;
        // popuna
        g.setColor(getFillColor());
        g.fillOval(x - radius, y - radius, d, d);
        // ivica
        g.setColor(getEdgeColor());
        g.drawOval(x - radius, y - radius, d, d);
    }

    @Override
    public Rectangle getBounds() {
        int d = radius * 2;
        return new Rectangle(x - radius, y - radius, d, d);
    }

    // obavezni apstraktni get/set iz base klase
    @Override public int getX() { return x; }
    @Override public int getY() { return y; }
    @Override public void setX(int v) { x = v; }
    @Override public void setY(int v) { y = v; }

    public int getRadius() { return radius; }
    public void setRadius(int r) { radius = r; }
}
