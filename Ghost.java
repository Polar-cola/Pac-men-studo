import java.awt.Color;
import java.awt.Rectangle;

public class Ghost {
    private int x, y;
    private int dx, dy; // pixels por tick
    private final Color color;

    private static final int TILE_SIZE = GamePanel.TILE_SIZE;

    public Ghost(int x, int y, Color color) {
        this.x = x;
        this.y = y;
        this.color = color;
        this.dx = 0;
        this.dy = 0;
    }

    public void setDirection(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public void move() {
        x += dx;
        y += dy;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public Color getColor() { return color; }

    public Rectangle getBounds() {
        return new Rectangle(x, y, TILE_SIZE, TILE_SIZE);
    }
}
