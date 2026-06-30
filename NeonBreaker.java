import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

public class NeonBreaker extends JPanel implements ActionListener, KeyListener, MouseMotionListener, MouseListener {

    final int W = 760, H = 560;
    Timer timer;

    // Paddle
    int paddleW = 110, paddleH = 14;
    double paddleX = W/2.0 - 55, paddleY = H - 60;
    int paddleSpeed = 9;
    boolean leftPressed = false, rightPressed = false;

    // Ball
    double ballX, ballY, ballDX, ballDY;
    int ballR = 9;
    double ballSpeed = 5.2;
    boolean launched = false;

    // Bricks
    List<Brick> bricks = new ArrayList<>();
    int rows = 5, cols = 9;
    int brickW = 72, brickH = 22, pad = 8, offsetTop = 70;
    int offsetLeft;

    Color[] palette = {
        new Color(255,43,214), new Color(255,122,43),
        new Color(255,233,59), new Color(57,255,138),
        new Color(43,214,255)
    };

    // Particles
    List<Particle> particles = new ArrayList<>();
    Random rand = new Random();

    int score = 0, lives = 3, level = 1;
    boolean running = false;
    boolean gameOver = false, won = false;

    public NeonBreaker() {
        setPreferredSize(new Dimension(W, H));
        setBackground(new Color(11,2,32));
        setFocusable(true);
        addKeyListener(this);
        addMouseMotionListener(this);
        addMouseListener(this);
        offsetLeft = (W - (cols*(brickW+pad)-pad))/2;
        buildBricks();
        resetBall();
        timer = new Timer(16, this);
        timer.start();
    }

    void buildBricks() {
        bricks.clear();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                bricks.add(new Brick(
                    offsetLeft + c*(brickW+pad),
                    offsetTop + r*(brickH+pad),
                    brickW, brickH,
                    palette[r % palette.length]
                ));
            }
        }
    }

    void resetBall() {
        ballX = paddleX + paddleW/2.0;
        ballY = paddleY - ballR - 2;
        ballDX = 0; ballDY = 0;
        launched = false;
    }

    void launchBall() {
        if (launched || !running) return;
        double angle = (rand.nextDouble()*0.6 - 0.3) - Math.PI/2;
        ballDX = Math.cos(angle) * ballSpeed;
        ballDY = Math.sin(angle) * ballSpeed;
        launched = true;
    }

    void startGame() {
        score = 0; lives = 3; level = 1;
        ballSpeed = 5.2;
        gameOver = false; won = false;
        buildBricks();
        resetBall();
        particles.clear();
        running = true;
    }

    void levelUp() {
        level++;
        ballSpeed += 0.6;
        buildBricks();
        resetBall();
    }

    void loseLife() {
        lives--;
        if (lives <= 0) {
            running = false;
            gameOver = true;
            won = false;
        } else {
            resetBall();
        }
    }

    void spawnParticles(double x, double y, Color color) {
        for (int i = 0; i < 14; i++) {
            particles.add(new Particle(x, y,
                (rand.nextDouble()-0.5)*6,
                (rand.nextDouble()-0.5)*6,
                30, color));
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) update();
        repaint();
    }

    void update() {
        if (rightPressed) paddleX = Math.min(W - paddleW, paddleX + paddleSpeed);
        if (leftPressed) paddleX = Math.max(0, paddleX - paddleSpeed);

        if (launched) {
            ballX += ballDX;
            ballY += ballDY;

            if (ballX - ballR < 0) { ballX = ballR; ballDX *= -1; }
            if (ballX + ballR > W) { ballX = W - ballR; ballDX *= -1; }
            if (ballY - ballR < 0) { ballY = ballR; ballDY *= -1; }

            // paddle collision
            if (ballY + ballR > paddleY && ballY + ballR < paddleY + paddleH + 10
                && ballX > paddleX && ballX < paddleX + paddleW && ballDY > 0) {
                double hitPos = (ballX - (paddleX + paddleW/2.0)) / (paddleW/2.0);
                double angle = hitPos * (Math.PI/3);
                double speed = Math.hypot(ballDX, ballDY);
                ballDX = Math.sin(angle) * speed;
                ballDY = -Math.cos(angle) * speed;
                ballY = paddleY - ballR - 1;
            }

            if (ballY - ballR > H) {
                loseLife();
            }

            // brick collision
            for (Brick b : bricks) {
                if (!b.alive) continue;
                if (ballX + ballR > b.x && ballX - ballR < b.x + b.w &&
                    ballY + ballR > b.y && ballY - ballR < b.y + b.h) {
                    b.alive = false;
                    ballDY *= -1;
                    score += 10;
                    spawnParticles(b.x + b.w/2.0, b.y + b.h/2.0, b.color);
                    boolean allDead = true;
                    for (Brick br : bricks) if (br.alive) { allDead = false; break; }
                    if (allDead) levelUp();
                    break;
                }
            }
        } else {
            ballX = paddleX + paddleW/2.0;
            ballY = paddleY - ballR - 2;
        }

        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            p.x += p.vx; p.y += p.vy; p.life--;
            if (p.life <= 0) it.remove();
        }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // background grid
        g.setColor(new Color(255,255,255,8));
        for (int i = 0; i < W; i += 40) g.drawLine(i, 0, i, H);
        for (int j = 0; j < H; j += 40) g.drawLine(0, j, W, j);

        // title
        g.setFont(new Font("SansSerif", Font.BOLD, 26));
        drawGlowText(g, "⚡ NEON BREAKER ⚡", W/2 - 150, 35, new Color(43,214,255));

        // HUD
        g.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g.setColor(new Color(205,234,255));
        g.drawString("Score: " + score, 20, 60);
        g.drawString("Lives: " + lives, W/2 - 30, 60);
        g.drawString("Level: " + level, W - 100, 60);

        // bricks
        for (Brick b : bricks) {
            if (b.alive) drawGlowRect(g, b.x, b.y, b.w, b.h, b.color, 6);
        }

        // paddle
        drawGlowRect(g, paddleX, paddleY, paddleW, paddleH, new Color(43,214,255), 8);

        // ball
        drawGlowCircle(g, ballX, ballY, ballR, Color.WHITE);

        // particles
        for (Particle p : particles) {
            float alpha = Math.max(0, p.life / 30f);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g.setColor(p.color);
            g.fill(new Ellipse2D.Double(p.x-3, p.y-3, 6, 6));
        }
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));

        if (!running) {
            g.setColor(new Color(5,0,20,200));
            g.fillRoundRect(0, 0, W, H, 16, 16);
            g.setFont(new Font("SansSerif", Font.BOLD, 30));
            String title = gameOver ? (won ? "🏆 You Win!" : "💀 Game Over") : "Neon Breaker";
            drawGlowText(g, title, W/2 - 130, H/2 - 40, new Color(255,43,214));

            g.setFont(new Font("SansSerif", Font.PLAIN, 16));
            g.setColor(new Color(170,204,255));
            String subtitle = gameOver ? ("Final Score: " + score) :
                "Mouse / Arrow keys to move, SPACE to launch the ball.";
            g.drawString(subtitle, W/2 - g.getFontMetrics().stringWidth(subtitle)/2, H/2 - 5);

            String prompt = "Click anywhere or press ENTER to " + (gameOver ? "play again" : "start");
            g.drawString(prompt, W/2 - g.getFontMetrics().stringWidth(prompt)/2, H/2 + 30);
        }
    }

    void drawGlowRect(Graphics2D g, double x, double y, double w, double h, Color c, int arc) {
        for (int i = 4; i >= 1; i--) {
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 30));
            g.fillRoundRect((int)x - i*2, (int)y - i*2, (int)w + i*4, (int)h + i*4, arc + i*2, arc + i*2);
        }
        g.setColor(c);
        g.fillRoundRect((int)x, (int)y, (int)w, (int)h, arc, arc);
    }

    void drawGlowCircle(Graphics2D g, double x, double y, double r, Color c) {
        for (int i = 4; i >= 1; i--) {
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 30));
            g.fill(new Ellipse2D.Double(x - r - i*2, y - r - i*2, (r+i*2)*2, (r+i*2)*2));
        }
        g.setColor(c);
        g.fill(new Ellipse2D.Double(x - r, y - r, r*2, r*2));
    }

    void drawGlowText(Graphics2D g, String text, int x, int y, Color c) {
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 80));
        g.drawString(text, x-1, y-1);
        g.drawString(text, x+1, y+1);
        g.setColor(Color.WHITE);
        g.drawString(text, x, y);
    }

    // ----- Input -----
    @Override public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT) leftPressed = true;
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) rightPressed = true;
        if (e.getKeyCode() == KeyEvent.VK_SPACE) launchBall();
        if (e.getKeyCode() == KeyEvent.VK_ENTER) {
            if (!running) startGame();
        }
    }
    @Override public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT) leftPressed = false;
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) rightPressed = false;
    }
    @Override public void keyTyped(KeyEvent e) {}

    @Override public void mouseMoved(MouseEvent e) {
        paddleX = Math.max(0, Math.min(W - paddleW, e.getX() - paddleW/2.0));
    }
    @Override public void mouseDragged(MouseEvent e) {}
    @Override public void mouseClicked(MouseEvent e) {
        if (!running) startGame();
        else launchBall();
    }
    @Override public void mousePressed(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}

    static class Brick {
        double x, y, w, h;
        boolean alive = true;
        Color color;
        Brick(double x, double y, double w, double h, Color color) {
            this.x = x; this.y = y; this.w = w; this.h = h; this.color = color;
        }
    }

    static class Particle {
        double x, y, vx, vy;
        int life;
        Color color;
        Particle(double x, double y, double vx, double vy, int life, Color color) {
            this.x = x; this.y = y; this.vx = vx; this.vy = vy; this.life = life; this.color = color;
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Neon Breaker");
        NeonBreaker game = new NeonBreaker();
        frame.add(game);
        frame.pack();
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        game.requestFocusInWindow();
    }
}
