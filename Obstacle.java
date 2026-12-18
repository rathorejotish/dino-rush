import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.util.Random;

public class Obstacle {
    public enum Type { CACTUS_SMALL, CACTUS_LARGE, CACTUS_GROUP, BIRD }

    public final Type type;
    public double x;
    public final int y, w, h;
    private int frame = 0;

    public Obstacle(Type type, double x, int groundY, Random rnd) {
        this.type = type;
        this.x = x;
        switch (type) {
            case CACTUS_SMALL: w = 18; h = 38; y = groundY - h; break;
            case CACTUS_LARGE: w = 26; h = 52; y = groundY - h; break;
            case CACTUS_GROUP: w = 60; h = 38; y = groundY - h; break;
            default: // BIRD: low (must jump) or mid (can duck)
                w = 42; h = 28;
                y = rnd.nextBoolean() ? groundY - 32 : groundY - 62;
        }
    }

    public static Obstacle random(double x, int groundY, double score, Random rnd) {
        int r = rnd.nextInt(100);
        Type t;
        if (score > 300 && r < 20)       t = Type.BIRD;
        else if (r < 45)                 t = Type.CACTUS_SMALL;
        else if (r < 70)                 t = Type.CACTUS_LARGE;
        else                             t = Type.CACTUS_GROUP;
        return new Obstacle(t, x, groundY, rnd);
    }

    public void update(double speed) {
        x -= speed;
        frame++;
    }

    public boolean isOffScreen() { return x + w < 0; }

    public Rectangle getBounds() {
        return new Rectangle((int) x + 3, y + 3, w - 6, h - 6);
    }

    public void draw(Graphics2D g, Color fg, Color bg) {
        g.setColor(fg);
        int ix = (int) x;
        switch (type) {
            case CACTUS_SMALL: case CACTUS_LARGE: drawCactus(g, ix, y, w, h); break;
            case CACTUS_GROUP:
                drawCactus(g, ix, y, 18, h);
                drawCactus(g, ix + 21, y + 4, 18, h - 4);
                drawCactus(g, ix + 42, y, 18, h);
                break;
            case BIRD: drawBird(g, ix, y); break;
        }
    }

    private void drawCactus(Graphics2D g, int cx, int cy, int cw, int ch) {
        int t = Math.max(6, cw / 3);
        int tx = cx + (cw - t) / 2;
        g.fillRect(tx, cy, t, ch);                        // trunk
        g.fillRect(tx - 5, cy + ch / 3, 5, 4);            // left arm
        g.fillRect(tx - 5, cy + ch / 3 - 8, 4, 12);
        g.fillRect(tx + t, cy + ch / 2, 5, 4);            // right arm
        g.fillRect(tx + t + 1, cy + ch / 2 - 8, 4, 12);
    }

    private void drawBird(Graphics2D g, int bx, int by) {
        g.fillRect(bx + 8, by + 10, 26, 8);               // body
        g.fillRect(bx + 30, by + 8, 8, 8);                // head
        g.fillPolygon(new Polygon(                        // beak
            new int[]{bx + 38, bx + 44, bx + 38},
            new int[]{by + 9, by + 12, by + 15}, 3));
        g.fillRect(bx, by + 12, 10, 4);                   // tail
        boolean up = (frame / 8) % 2 == 0;                // wings
        if (up) {
            g.fillPolygon(new Polygon(new int[]{bx + 14, bx + 26, bx + 22},
                                      new int[]{by + 10, by + 10, by - 2}, 3));
        } else {
            g.fillPolygon(new Polygon(new int[]{bx + 14, bx + 26, bx + 22},
                                      new int[]{by + 18, by + 18, by + 28}, 3));
        }
    }
}
