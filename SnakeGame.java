import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.Random;
public class SnakeGame extends JPanel implements ActionListener, KeyListener {

    static final int W = 700, H = 700;
    static final int SIZE = 22;
    static final int FPS = 16;

    ArrayList<Point2D.Double> snake = new ArrayList<>();
    Point food;
    Random rand = new Random();

    int dx = 1, dy = 0;
    int nextDx = 1, nextDy = 0;

    double speed = 4.2;
    int growAmount = 0;
    boolean gameOver = false;

    Timer timer = new Timer(FPS, this);

    public SnakeGame() {
        setPreferredSize(new Dimension(W, H));
        setBackground(new Color(9, 12, 18));
        setFocusable(true);
        addKeyListener(this);
        startGame();
    }

    void startGame() {
        snake.clear();

        for (int i = 0; i < 12; i++) {
            snake.add(new Point2D.Double(250 - i * SIZE, 350));
        }

        dx = 1;
        dy = 0;
        nextDx = 1;
        nextDy = 0;

        speed = 4.2;
        growAmount = 0;
        gameOver = false;

        spawnFood();
        timer.start();
    }

    void spawnFood() {
        int cols = W / SIZE;
        int rows = H / SIZE;

        food = new Point(
            rand.nextInt(cols) * SIZE + SIZE / 2,
            rand.nextInt(rows) * SIZE + SIZE / 2
        );
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver) {
            move();
            checkFood();
            checkCollision();
        }

        repaint();
    }

    void move() {
        dx = nextDx;
        dy = nextDy;

        Point2D.Double oldHead = snake.get(0);
        Point2D.Double newHead = new Point2D.Double(
            oldHead.x + dx * speed,
            oldHead.y + dy * speed
        );

        snake.add(0, newHead);

        if (growAmount > 0) {
            growAmount--;
        } else {
            snake.remove(snake.size() - 1);
        }
    }

    void checkFood() {
        Point2D.Double head = snake.get(0);
        double dist = head.distance(food.x, food.y);

        if (dist < SIZE) {
            growAmount += 8;
            speed += 0.12;
            spawnFood();
        }
    }

    void checkCollision() {
        Point2D.Double head = snake.get(0);

        if (head.x < 0 || head.x > W || head.y < 0 || head.y > H) {
            gameOver = true;
            timer.stop();
        }

        for (int i = 18; i < snake.size(); i++) {
            if (head.distance(snake.get(i)) < SIZE * 0.65) {
                gameOver = true;
                timer.stop();
                break;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawBackground(g2);
        drawFood(g2);
        drawSnake(g2);
        drawScore(g2);

        if (gameOver) {
            drawGameOver(g2);
        }
    }

    void drawBackground(Graphics2D g2) {
        GradientPaint bg = new GradientPaint(
            0, 0, new Color(10, 14, 25),
            W, H, new Color(18, 28, 45)
        );

        g2.setPaint(bg);
        g2.fillRect(0, 0, W, H);

        g2.setColor(new Color(255, 255, 255, 18));

        for (int x = 0; x < W; x += SIZE) {
            g2.drawLine(x, 0, x, H);
        }

        for (int y = 0; y < H; y += SIZE) {
            g2.drawLine(0, y, W, y);
        }
    }

    void drawFood(Graphics2D g2) {
        int pulse = (int)(Math.sin(System.currentTimeMillis() * 0.008) * 4);

        g2.setColor(new Color(255, 70, 95, 80));
        g2.fillOval(food.x - 18 - pulse, food.y - 18 - pulse, 36 + pulse * 2, 36 + pulse * 2);

        g2.setColor(new Color(255, 75, 95));
        g2.fillOval(food.x - 10, food.y - 10, 20, 20);

        g2.setColor(new Color(255, 190, 200));
        g2.fillOval(food.x - 4, food.y - 6, 6, 6);
    }

    void drawSnake(Graphics2D g2) {
        for (int i = snake.size() - 1; i >= 0; i--) {
            Point2D.Double p = snake.get(i);

            float ratio = (float)i / snake.size();
            int green = (int)(255 - ratio * 120);

            if (i == 0) {
                g2.setColor(new Color(70, 255, 145));
                g2.fillOval((int)p.x - 15, (int)p.y - 15, 30, 30);

                g2.setColor(Color.BLACK);

                int eyeX1 = dx == 1 ? 6 : dx == -1 ? -10 : -7;
                int eyeX2 = dx == 1 ? 6 : dx == -1 ? -10 : 5;
                int eyeY1 = dy == 1 ? 6 : dy == -1 ? -10 : -7;
                int eyeY2 = dy == 1 ? 6 : dy == -1 ? -10 : 5;

                g2.fillOval((int)p.x + eyeX1, (int)p.y + eyeY1, 5, 5);
                g2.fillOval((int)p.x + eyeX2, (int)p.y + eyeY2, 5, 5);

            } else {
                g2.setColor(new Color(30, green, 110));
                g2.fillOval((int)p.x - 12, (int)p.y - 12, 24, 24);
            }
        }
    }

    void drawScore(Graphics2D g2) {
        g2.setFont(new Font("Arial", Font.BOLD, 26));
        g2.setColor(Color.WHITE);
        g2.drawString("Score: " + Math.max(0, snake.size() - 12), 24, 38);
    }

    void drawGameOver(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRect(0, 0, W, H);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 64));
        g2.drawString("Game Over", 175, 310);

        g2.setFont(new Font("Arial", Font.PLAIN, 26));
        g2.drawString("Press SPACE to restart", 225, 365);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_UP && dy != 1) {
            nextDx = 0;
            nextDy = -1;
        } else if (key == KeyEvent.VK_DOWN && dy != -1) {
            nextDx = 0;
            nextDy = 1;
        } else if (key == KeyEvent.VK_LEFT && dx != 1) {
            nextDx = -1;
            nextDy = 0;
        } else if (key == KeyEvent.VK_RIGHT && dx != -1) {
            nextDx = 1;
            nextDy = 0;
        } else if (key == KeyEvent.VK_SPACE && gameOver) {
            startGame();
        }
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("Snake Game");
        SnakeGame game = new SnakeGame();

        frame.add(game);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setVisible(true);
    }
}