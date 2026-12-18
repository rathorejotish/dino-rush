import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class Dino {
    public static final int X = 60;
    public static final int W = 44, H = 48;
    public static final int DUCK_W = 58, DUCK_H = 28;
    private static final double GRAVITY = 0.6;
    private static final double JUMP_SPEED = 12;

    private final int groundY;
    private double bottom;      // y coordinate of the dino's feet
    private double vy = 0;
    private boolean onGround = true;
    private boolean ducking = false;
    private int frame = 0;

    public Dino(int groundY) {
        this.groundY = groundY;
        this.bottom = groundY;
    }

    public void jump() {
        if (onGround && !ducking) {
            vy = -JUMP_SPEED;
            onGround = false;
        }
    }

    public void setDucking(boolean d) {
        ducking = d;
    }

    public void update() {
        frame++;
        if (!onGround) {
            vy += GRAVITY + (ducking ? 1.2 : 0); // duck in air = fast fall
            bottom += vy;
            if (bottom >= groundY) {
                bottom = groundY;
                vy = 0;
                onGround = true;
            }
        }
    }

    public void reset() {
        bottom = groundY;
        vy = 0;
        onGround = true;
        ducking = false;
    }

    private boolean isDuckingNow() { return ducking && onGround; }

    public Rectangle getBounds() {
        if (isDuckingNow()) {
            return new Rectangle(X + 4, (int) bottom - DUCK_H + 4, DUCK_W - 8, DUCK_H - 6);
        }
        return new Rectangle(X + 6, (int) bottom - H + 4, W - 12, H - 6);
    }

    public void draw(Graphics2D g, Color fg, Color bg, boolean dead) {
        g.setColor(fg);
        int legPhase = (frame / 5) % 2;
        if (isDuckingNow()) {
            int top = (int) bottom - DUCK_H;
            g.fillRect(X, top + 6, 40, 14);            // body
            g.fillRect(X - 6, top + 8, 8, 6);          // tail
            g.fillRect(X + 34, top, 24, 16);           // head
            g.setColor(bg);
            g.fillRect(X + 48, top + 3, 4, 4);         // eye
            g.setColor(fg);
            g.fillRect(X + 8, top + 20, 8, legPhase == 0 ? 8 : 5);
            g.fillRect(X + 24, top + 20, 8, legPhase == 0 ? 5 : 8);
        } else {
            int top = (int) bottom - H;
            g.fillRect(X + 20, top, 24, 18);           // head
            g.fillRect(X + 10, top + 14, 26, 22);      // body
            g.fillRect(X, top + 18, 12, 8);            // tail
            g.fillRect(X + 4, top + 24, 8, 6);
            g.fillRect(X + 34, top + 26, 8, 4);        // arm
            int l1 = 12, l2 = 12;
            if (onGround) {
                l1 = legPhase == 0 ? 12 : 8;
                l2 = legPhase == 0 ? 8 : 12;
            }
            g.fillRect(X + 12, top + 36, 8, l1);       // legs
            g.fillRect(X + 26, top + 36, 8, l2);
            g.setColor(bg);
            if (dead) {                                 // X eye
                g.drawLine(X + 33, top + 3, X + 38, top + 8);
                g.drawLine(X + 38, top + 3, X + 33, top + 8);
            } else {
                g.fillRect(X + 34, top + 4, 4, 4);     // eye
            }
        }
    }
}
