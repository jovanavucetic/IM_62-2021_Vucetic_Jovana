package stacksort;

import java.awt.*;
import java.io.Serializable;

/** Baza za sve oblike. */
public abstract class Shape implements Serializable {
    private static final long serialVersionUID = 1L;

    private Color edgeColor = Color.BLACK;
    private Color fillColor = new Color(230,230,230);

    public abstract void paint(Graphics g);
    public abstract Rectangle getBounds();

    public abstract int  getX();
    public abstract int  getY();
    public abstract void setX(int x);
    public abstract void setY(int y);

    public Color getEdgeColor() { return edgeColor; }
    public void setEdgeColor(Color c) { edgeColor = c; }
    public Color getFillColor() { return fillColor; }
    public void setFillColor(Color c) { fillColor = c; }
}
