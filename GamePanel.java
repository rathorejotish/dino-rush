import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener, KeyListener {
    static final int W = 800, H = 300, GROUND_Y = 240;
    static final String SAVE_FILE = "highscore.txt";

    enum State { READY, RUNNING, OVER }

    private final Timer timer = new Timer(1000 / 60, this);
    private final Random rnd = new Random();
    private final Dino dino = new Dino(GROUND_Y);
    private final List<Obstacle> obstacles = new ArrayList<>();
    private final List<double[]> clouds = new ArrayList<>();   // {x, y}
    private final List<double[]> bumps = new ArrayList<>();    // {x, width}

    private State state = State.READY;
    private double speed, score, nextGap;
    private int highScore;
    private long deathTime;

    public GamePanel() {
        setPreferredSize(new Dimension(W, H));
        setFocusable(true);
        addKeyListener(this);
        highScore = loadHighScore();
        for (int i = 0; i < 3; i++) clouds.add(new double[]{rnd.nextInt(W), 30 + rnd.nextInt(80)});
        for (int i = 0; i < 20; i++) bumps.add(new double[]{rnd.nextInt(W), 2 + rnd.nextInt(8)});
        resetGame();
        timer.start();
    }

    private void resetGame() {
        obstacles.clear();
        dino.reset();
        speed = 6;
        score = 0;
        nextGap = 400;
    }

    private void startGame() {
        resetGame();
        state = State.RUNNING;
    }

    // ---------- game loop ----------
    @Override
    public void actionPerformed(ActionEvent e) {
        scrollBackground();
        if (state == State.RUNNING) {
            update();
        }
        repaint();
    }

    private void scrollBackground() {
        double bgSpeed = state == State.RUNNING ? speed : 1;
        for (double[] c : clouds) {
            c[0] -= bgSpeed * 0.2;
            if (c[0] < -60) { c[0] = W + rnd.nextInt(200); c[1] = 30 + rnd.nextInt(80); }
        }
        for (double[] b : bumps) {
            if (state == State.RUNNING) b[0] -= speed;
            if (b[0] < -10) { b[0] = W + rnd.nextInt(100); b[1] = 2 + rnd.nextInt(8); }
        }
    }

    private void update() {
        dino.update();
        speed = Math.min(13, speed + 0.002);
        score += speed * 0.04;

        for (Obstacle o : obstacles) o.update(speed);
        obstacles.removeIf(Obstacle::isOffScreen);

        // spawn
        Obstacle last = obstacles.isEmpty() ? null : obstacles.get(obstacles.size() - 1);
        if (last == null || last.x + last.w < W - nextGap) {
            obstacles.add(Obstacle.random(W + 20, GROUND_Y, score, rnd));
            nextGap = speed * 45 + rnd.nextInt(300);
        }

        // collision
        Rectangle db = dino.getBounds();
        for (Obstacle o : obstacles) {
            if (db.intersects(o.getBounds())) {
                state = State.OVER;
                deathTime = System.currentTimeMillis();
                if ((int) score > highScore) {
                    highScore = (int) score;
                    saveHighScore();
                }
                Toolkit.getDefaultToolkit().beep();
                break;
            }
        }
    }

    // ---------- drawing ----------
    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        boolean night = ((int) score / 700) % 2 == 1;
        Color bg = night ? new Color(32, 33, 36) : new Color(247, 247, 247);
        Color fg = night ? new Color(172, 172, 172) : new Color(83, 83, 83);

        g.setColor(bg);
        g.fillRect(0, 0, W, H);

        // clouds
        g.setColor(night ? new Color(70, 70, 75) : new Color(220, 220, 220));
        for (double[] c : clouds) {
            int cx = (int) c[0], cy = (int) c[1];
            g.fillRoundRect(cx, cy, 46, 12, 12, 12);
            g.fillRoundRect(cx + 10, cy - 8, 24, 12, 12, 12);
        }

        // ground
        g.setColor(fg);
        g.drawLine(0, GROUND_Y + 1, W, GROUND_Y + 1);
        for (double[] b : bumps) g.fillRect((int) b[0], GROUND_Y + 6 + (int) (b[1] % 4) * 3, (int) b[1], 2);

        for (Obstacle o : obstacles) o.draw(g, fg, bg);
        dino.draw(g, fg, bg, state == State.OVER);

        // score
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 18));
        g.setColor(fg);
        String s = String.format("HI %05d  %05d", highScore, (int) score);
        g.drawString(s, W - 20 - g.getFontMetrics().stringWidth(s), 30);

        if (state == State.READY) {
            center(g, "Press SPACE or UP to start", 130, 20);
            center(g, "DOWN = duck", 160, 14);
        } else if (state == State.OVER) {
            center(g, "G A M E   O V E R", 120, 28);
            center(g, "Press SPACE or R to restart", 155, 16);
        }
    }

    private void center(Graphics2D g, String text, int y, int size) {
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, size));
        int w = g.getFontMetrics().stringWidth(text);
        g.drawString(text, (W - w) / 2, y);
    }

    // ---------- input ----------
    @Override
    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_SPACE || k == KeyEvent.VK_UP) {
            if (state == State.READY) { startGame(); dino.jump(); }
            else if (state == State.RUNNING) dino.jump();
            else if (System.currentTimeMillis() - deathTime > 300) startGame();
        } else if (k == KeyEvent.VK_DOWN) {
            dino.setDucking(true);
        } else if (k == KeyEvent.VK_R && state == State.OVER) {
            startGame();
        } else if (k == KeyEvent.VK_ESCAPE) {
            System.exit(0);
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_DOWN) dino.setDucking(false);
    }

    @Override public void keyTyped(KeyEvent e) {}

    // ---------- high score persistence ----------
    private int loadHighScore() {
        try (BufferedReader r = new BufferedReader(new FileReader(SAVE_FILE))) {
            return Integer.parseInt(r.readLine().trim());
        } catch (Exception ex) {
            return 0;
        }
    }

    private void saveHighScore() {
        try (PrintWriter w = new PrintWriter(new FileWriter(SAVE_FILE))) {
            w.println(highScore);
        } catch (IOException ignored) {}
    }
}
