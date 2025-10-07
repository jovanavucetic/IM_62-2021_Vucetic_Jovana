package stacksort;

public class Circle {
    private int x;       // X koordinata centra
    private int y;       // Y koordinata centra
    private int radius;  // poluprečnik

    // Konstruktor
    public Circle(int x, int y, int radius) {
        this.x = x;
        this.y = y;
        this.radius = radius;
    }

    // Getter i Setter za X
    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    // Getter i Setter za Y
    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    // Getter i Setter za radius
    public int getRadius() {
        return radius;
    }

    public void setRadius(int radius) {
        this.radius = radius;
    }

    // Metoda za izračunavanje površine
    public double getArea() {
        return Math.PI * radius * radius;
    }

    // toString metoda (koristiće se za prikaz u JList)
    @Override
    public String toString() {
        return "Circle [x=" + x + ", y=" + y + ", radius=" + radius + ", area=" + getArea() + "]";
    }
}
