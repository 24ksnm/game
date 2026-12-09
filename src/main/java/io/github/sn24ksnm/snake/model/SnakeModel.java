package io.github.sn24ksnm.snake.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 管理蛇的格子位置与逐步移动，不依赖 Swing；由事件调度线程顺序调用。
 */
public final class SnakeModel {
    public static final int COLUMNS = 30;
    public static final int ROWS = 20;
    public static final int POINTS_PER_FOOD = 10;

    private final Deque<Cell> body = new ArrayDeque<>();
    private Cell food;
    private int score;
    private Direction direction = Direction.RIGHT;
    private Direction nextDirection = Direction.RIGHT;
    private boolean turnPending;
    private GameStatus status = GameStatus.RUNNING;

    public SnakeModel() {
        int headColumn = COLUMNS / 2;
        int headRow = ROWS / 2;
        for (int index = 0; index < 3; index++) {
            body.addLast(new Cell(headColumn - index, headRow));
        }
        generateFood();
    }

    /**
     * 每次移动前只接受一次有效转向，忽略反向、同向和后续连按。
     */
    public void requestDirection(Direction requested) {
        Objects.requireNonNull(requested, "方向不能为空");
        if (isOver() || turnPending
                || requested == direction || direction.isOpposite(requested)) {
            return;
        }
        nextDirection = requested;
        turnPending = true;
    }

    /**
     * 尝试移动一格。碰撞时保留最后一帧合法位置，后续调用不再改变状态。
     */
    public boolean advance() {
        if (isOver()) {
            return false;
        }
        direction = nextDirection;
        turnPending = false;
        Cell nextHead = body.getFirst().next(direction);
        if (nextHead.column() < 0 || nextHead.column() >= COLUMNS
                || nextHead.row() < 0 || nextHead.row() >= ROWS) {
            status = GameStatus.WALL_COLLISION;
            return false;
        }
        // 在移除尾巴之前检查整个身体，蛇头进入尾巴所在格也算死亡。
        if (body.contains(nextHead)) {
            status = GameStatus.SELF_COLLISION;
            return false;
        }
        body.addFirst(nextHead);
        if (nextHead.equals(food)) {
            // 吃食物的这一帧保留尾巴，使蛇身增加一格；其余移动保持原长度。
            score += POINTS_PER_FOOD;
            generateFood();
        } else {
            body.removeLast();
        }
        return true;
    }

    private void generateFood() {
        Set<Cell> occupied = new HashSet<>(body);
        List<Cell> available = new ArrayList<>(COLUMNS * ROWS - occupied.size());
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                Cell cell = new Cell(column, row);
                if (!occupied.contains(cell)) {
                    available.add(cell);
                }
            }
        }
        // 从空格中等概率选择，棋盘接近填满时也不会因反复随机碰撞而卡住。
        food = available.isEmpty() ? null
                : available.get(ThreadLocalRandom.current().nextInt(available.size()));
        if (food == null) {
            status = GameStatus.BOARD_FILLED;
        }
    }

    /**
     * 返回当前食物位置；棋盘填满后没有食物，返回 null。
     */
    public Cell getFood() {
        return food;
    }

    public int getScore() {
        return score;
    }

    public List<Cell> getBody() {
        return List.copyOf(body);
    }

    public Direction getDirection() {
        return direction;
    }

    public GameStatus getStatus() {
        return status;
    }

    public boolean isOver() {
        return status != GameStatus.RUNNING;
    }
}
