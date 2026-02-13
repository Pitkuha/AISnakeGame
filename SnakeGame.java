import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;

public class SnakeGame extends JPanel implements ActionListener, KeyListener {
    private static final int GRID_WIDTH = 10;
    private static final int GRID_HEIGHT = 10;
    private static final int CELL_SIZE = 24;
    private static final int TOP_MARGIN = 32;
    private static final int TICK_MS = 120;

    private final SnakeGameLogic logic;
    private final Timer timer;

    public SnakeGame() {
        this.logic = new SnakeGameLogic(GRID_WIDTH, GRID_HEIGHT, 7L);
        this.timer = new Timer(TICK_MS, this);

        setPreferredSize(new Dimension(GRID_WIDTH * CELL_SIZE, GRID_HEIGHT * CELL_SIZE + TOP_MARGIN));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        drawStatus(g);
        drawGrid(g);
        drawFood(g);
        drawSnake(g);
        drawOverlay(g);
    }

    private void drawStatus(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        String pausedLabel = logic.isPaused() ? "  PAUSED" : "";
        g.drawString("Score: " + logic.getScore() + pausedLabel, 8, 20);
    }

    private void drawGrid(Graphics g) {
        g.setColor(new Color(40, 40, 40));
        for (int y = 0; y <= GRID_HEIGHT; y++) {
            int py = TOP_MARGIN + y * CELL_SIZE;
            g.drawLine(0, py, GRID_WIDTH * CELL_SIZE, py);
        }
        for (int x = 0; x <= GRID_WIDTH; x++) {
            int px = x * CELL_SIZE;
            g.drawLine(px, TOP_MARGIN, px, TOP_MARGIN + GRID_HEIGHT * CELL_SIZE);
        }
    }

    private void drawSnake(Graphics g) {
        List<SnakeGameLogic.Cell> snake = logic.getSnake();
        for (int i = 0; i < snake.size(); i++) {
            SnakeGameLogic.Cell segment = snake.get(i);
            if (i == 0) {
                g.setColor(new Color(80, 220, 80));
            } else {
                g.setColor(new Color(40, 180, 40));
            }
            fillCell(g, segment.x, segment.y);
        }
    }

    private void drawFood(Graphics g) {
        SnakeGameLogic.Cell food = logic.getFood();
        if (food == null) {
            return;
        }
        g.setColor(new Color(220, 60, 60));
        fillCell(g, food.x, food.y);
    }

    private void fillCell(Graphics g, int x, int y) {
        int px = x * CELL_SIZE + 1;
        int py = TOP_MARGIN + y * CELL_SIZE + 1;
        g.fillRect(px, py, CELL_SIZE - 1, CELL_SIZE - 1);
    }

    private void drawOverlay(Graphics g) {
        if (!logic.isGameOver()) {
            return;
        }
        int boardWidth = GRID_WIDTH * CELL_SIZE;
        int boardHeight = GRID_HEIGHT * CELL_SIZE;
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(0, TOP_MARGIN, boardWidth, boardHeight);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        String title = "Game Over";
        int titleX = (boardWidth - g.getFontMetrics().stringWidth(title)) / 2;
        int titleY = TOP_MARGIN + boardHeight / 2 - 8;
        g.drawString(title, titleX, titleY);
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        String subtitle = "Press R to restart";
        int subtitleX = (boardWidth - g.getFontMetrics().stringWidth(subtitle)) / 2;
        int subtitleY = titleY + 24;
        g.drawString(subtitle, subtitleX, subtitleY);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        logic.tick();
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_UP || key == KeyEvent.VK_W) {
            logic.setDirection(SnakeGameLogic.Direction.UP);
        } else if (key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) {
            logic.setDirection(SnakeGameLogic.Direction.DOWN);
        } else if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) {
            logic.setDirection(SnakeGameLogic.Direction.LEFT);
        } else if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) {
            logic.setDirection(SnakeGameLogic.Direction.RIGHT);
        } else if (key == KeyEvent.VK_SPACE) {
            logic.togglePause();
        } else if (key == KeyEvent.VK_R) {
            logic.restart();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Snake");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.setContentPane(new SnakeGame());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
