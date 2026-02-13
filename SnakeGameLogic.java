import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class SnakeGameLogic {
    public enum Direction {
        UP(0, -1),
        DOWN(0, 1),
        LEFT(-1, 0),
        RIGHT(1, 0);

        final int dx;
        final int dy;

        Direction(int dx, int dy) {
            this.dx = dx;
            this.dy = dy;
        }

        boolean isOpposite(Direction other) {
            return dx + other.dx == 0 && dy + other.dy == 0;
        }
    }

    public static final class Cell {
        final int x;
        final int y;

        Cell(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof Cell)) {
                return false;
            }
            Cell cell = (Cell) o;
            return x == cell.x && y == cell.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }
    }

    private final int width;
    private final int height;
    private final Random random;

    private final Deque<Cell> snake;
    private Direction direction;
    private Cell food;
    private int score;
    private boolean gameOver;
    private boolean paused;

    public SnakeGameLogic(int width, int height, long seed) {
        if (width < 4 || height < 4) {
            throw new IllegalArgumentException("Grid must be at least 4x4.");
        }

        this.width = width;
        this.height = height;
        this.random = new Random(seed);
        this.snake = new ArrayDeque<>();
        restart();
    }

    public void restart() {
        snake.clear();
        int centerX = width / 2;
        int centerY = height / 2;

        snake.addFirst(new Cell(centerX, centerY));
        snake.addLast(new Cell(centerX - 1, centerY));
        snake.addLast(new Cell(centerX - 2, centerY));

        direction = Direction.RIGHT;
        score = 0;
        gameOver = false;
        paused = false;
        food = spawnFood();
    }

    public void setDirection(Direction nextDirection) {
        if (nextDirection == null || gameOver) {
            return;
        }
        if (!nextDirection.isOpposite(direction)) {
            direction = nextDirection;
        }
    }

    public void togglePause() {
        if (!gameOver) {
            paused = !paused;
        }
    }

    public void tick() {
        if (gameOver || paused) {
            return;
        }

        Cell head = snake.peekFirst();
        Cell next = new Cell(head.x + direction.dx, head.y + direction.dy);
        if (isOutOfBounds(next)) {
            gameOver = true;
            return;
        }

        boolean willGrow = next.equals(food);
        Cell tail = snake.peekLast();

        for (Cell segment : snake) {
            boolean hittingTailThatWillMove = !willGrow && segment.equals(tail) && next.equals(tail);
            if (segment.equals(next) && !hittingTailThatWillMove) {
                gameOver = true;
                return;
            }
        }

        snake.addFirst(next);
        if (willGrow) {
            score++;
            food = spawnFood();
            if (food == null) {
                gameOver = true;
            }
        } else {
            snake.removeLast();
        }
    }

    private boolean isOutOfBounds(Cell cell) {
        return cell.x < 0 || cell.y < 0 || cell.x >= width || cell.y >= height;
    }

    private Cell spawnFood() {
        List<Cell> free = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Cell candidate = new Cell(x, y);
                if (!snake.contains(candidate)) {
                    free.add(candidate);
                }
            }
        }
        if (free.isEmpty()) {
            return null;
        }
        return free.get(random.nextInt(free.size()));
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public List<Cell> getSnake() {
        return new ArrayList<>(snake);
    }

    public Cell getFood() {
        return food;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getScore() {
        return score;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isPaused() {
        return paused;
    }
}
