package stacksort;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class DonutShape extends Shape {
    private int x,y,outerR,innerR;

    public DonutShape(int x,int y,int R,int r, Color edge, Color fill){
        this.x=x; this.y=y; this.outerR=R; this.innerR=r; setEdgeColor(edge); setFillColor(fill);
    }
    public DonutShape(int x,int y,int R,int r){ this(x,y,R,r, Color.BLACK, new Color(230,230,230)); }

    @Override public void paint(Graphics g){
        int dO=outerR*2, dI=innerR*2;
        g.setColor(getFillColor()); g.fillOval(x-outerR,y-outerR,dO,dO);
        g.setColor(Color.WHITE); g.fillOval(x-innerR,y-innerR,dI,dI);
        g.setColor(getEdgeColor()); g.drawOval(x-outerR,y-outerR,dO,dO);
        g.drawOval(x-innerR,y-innerR,dI,dI);
    }

    @Override public Rectangle getBounds(){ int d=outerR*2; return new Rectangle(x-outerR,y-outerR,d,d); }

    @Override public int  getX(){ return x; }
    @Override public int  getY(){ return y; }
    @Override public void setX(int v){ x=v; }
    @Override public void setY(int v){ y=v; }

    public int getOuterR(){ return outerR; } public int getInnerR(){ return innerR; }
    public void setOuterR(int v){ outerR=v; } public void setInnerR(int v){ innerR=v; }
}
