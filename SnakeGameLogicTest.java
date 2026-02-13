import java.util.List;

public class SnakeGameLogicTest {
    public static void main(String[] args) {
        testMovementAdvancesHead();
        testWallCollisionEndsGame();
        testGrowthIncreasesLengthAndScore();
        testFoodNeverSpawnsOnSnake();
        testOppositeDirectionIsIgnored();
        System.out.println("All SnakeGameLogic tests passed.");
    }

    private static void testMovementAdvancesHead() {
        SnakeGameLogic game = new SnakeGameLogic(12, 12, 1L);
        SnakeGameLogic.Cell before = game.getSnake().get(0);
        game.tick();
        SnakeGameLogic.Cell after = game.getSnake().get(0);
        assert after.x == before.x + 1 : "Head should move right by one cell.";
        assert after.y == before.y : "Head Y should be unchanged when moving right.";
    }

    private static void testWallCollisionEndsGame() {
        SnakeGameLogic game = new SnakeGameLogic(4, 4, 2L);
        game.tick();
        game.tick();
        assert game.isGameOver() : "Game should end when snake crosses boundary.";
    }

    private static void testGrowthIncreasesLengthAndScore() {
        SnakeGameLogic game = new SnakeGameLogic(10, 10, 0L);
        SnakeGameLogic.Cell head = game.getSnake().get(0);
        SnakeGameLogic.Cell food = game.getFood();

        int attempts = 0;
        while (!isAdjacent(head, food) && attempts < 5000) {
            game.restart();
            head = game.getSnake().get(0);
            food = game.getFood();
            attempts++;
        }
        assert isAdjacent(head, food) : "Expected to eventually get adjacent food placement.";

        int beforeLength = game.getSnake().size();
        int beforeScore = game.getScore();
        steerTowardFood(game, head, food);
        game.tick();

        assert game.getSnake().size() == beforeLength + 1 : "Snake length should increase after eating.";
        assert game.getScore() == beforeScore + 1 : "Score should increase after eating.";
    }

    private static void testFoodNeverSpawnsOnSnake() {
        SnakeGameLogic game = new SnakeGameLogic(10, 10, 4L);
        for (int i = 0; i < 100; i++) {
            SnakeGameLogic.Cell food = game.getFood();
            List<SnakeGameLogic.Cell> snake = game.getSnake();
            assert !snake.contains(food) : "Food cannot spawn on snake body.";
            game.tick();
            if (game.isGameOver()) {
                break;
            }
        }
    }

    private static void testOppositeDirectionIsIgnored() {
        SnakeGameLogic game = new SnakeGameLogic(12, 12, 3L);
        game.setDirection(SnakeGameLogic.Direction.LEFT);
        assert game.getDirection() == SnakeGameLogic.Direction.RIGHT
                : "Opposite direction input should be ignored.";
    }

    private static boolean isAdjacent(SnakeGameLogic.Cell a, SnakeGameLogic.Cell b) {
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y) == 1;
    }

    private static void steerTowardFood(SnakeGameLogic game, SnakeGameLogic.Cell head, SnakeGameLogic.Cell food) {
        if (food.x > head.x) {
            game.setDirection(SnakeGameLogic.Direction.RIGHT);
        } else if (food.x < head.x) {
            game.setDirection(SnakeGameLogic.Direction.LEFT);
        } else if (food.y > head.y) {
            game.setDirection(SnakeGameLogic.Direction.DOWN);
        } else if (food.y < head.y) {
            game.setDirection(SnakeGameLogic.Direction.UP);
        }
    }
}
