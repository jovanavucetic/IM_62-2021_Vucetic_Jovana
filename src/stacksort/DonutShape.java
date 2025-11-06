package stacksort;

import java.awt.*;

public class DonutShape extends Shape {
    private static final long serialVersionUID = 1L;

    private int x, y, outerR, innerR;

    public DonutShape(int x, int y, int outerR, int innerR) {
        this(x, y, outerR, innerR, Color.BLACK, new Color(230,230,230));
    }
    public DonutShape(int x, int y, int outerR, int innerR, Color edge, Color fill) {
        this.x = x; this.y = y; this.outerR = outerR; this.innerR = innerR;
        setEdgeColor(edge); setFillColor(fill);
    }

    @Override public void paint(Graphics g) {
        // fill outer
        g.setColor(getFillColor());
        g.fillOval(x - outerR, y - outerR, 2*outerR, 2*outerR);
        // punch inner hole
        g.setColor(Color.WHITE);
        g.fillOval(x - innerR, y - innerR, 2*innerR, 2*innerR);
        // edges
        g.setColor(getEdgeColor());
        g.drawOval(x - outerR, y - outerR, 2*outerR, 2*outerR);
        g.drawOval(x - innerR, y - innerR, 2*innerR, 2*innerR);
    }

    @Override public Rectangle getBounds() {
        int d = 2*outerR;
        return new Rectangle(x - outerR, y - outerR, d, d);
    }

    @Override public int  getX(){ return x; }
    @Override public int  getY(){ return y; }
    @Override public void setX(int v){ x=v; }
    @Override public void setY(int v){ y=v; }

    public int  getOuterR(){ return outerR; }
    public void setOuterR(int v){ outerR=v; }
    public int  getInnerR(){ return innerR; }
    public void setInnerR(int v){ innerR=v; }
}
