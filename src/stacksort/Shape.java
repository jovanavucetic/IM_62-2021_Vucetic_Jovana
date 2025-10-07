package stacksort;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.io.Serializable;

public abstract class Shape implements Serializable {
    private static final long serialVersionUID = 1L;

    // postojeće
    private Color edgeColor = Color.BLACK;

    // DODAJ OVO:
    private Color fillColor = new Color(230, 230, 230);

    private boolean selected = false;

    // ---- apstraktne metode (kako već imaš) ----
    public abstract void paint(Graphics g);
    public abstract Rectangle getBounds();
    public abstract int getX();
    public abstract int getY();
    public abstract void setX(int x);
    public abstract void setY(int y);

    // postojeće
    public Color getEdgeColor() { return edgeColor; }
    public void setEdgeColor(Color c) { this.edgeColor = c; }

    // DODAJ OVO:
    public Color getFillColor() { return fillColor; }
    public void setFillColor(Color c) { this.fillColor = c; }

    public boolean isSelected() { return selected; }
    public void setSelected(boolean s) { this.selected = s; }
}
