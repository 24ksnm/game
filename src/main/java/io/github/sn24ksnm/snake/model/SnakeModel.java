package io.github.sn24ksnm.snake.model;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/**
 * 管理蛇的格子位置与逐步移动，不依赖 Swing；由事件调度线程顺序调用。
 */
public final class SnakeModel {
    public static final int COLUMNS = 30;
    public static final int ROWS = 20;

    private final Deque<Cell> body = new ArrayDeque<>();
    private Direction direction = Direction.RIGHT;
    private Direction nextDirection = Direction.RIGHT;
    private boolean turnPending;
    private boolean blocked;

    public SnakeModel() {
        int headColumn = COLUMNS / 2;
        int headRow = ROWS / 2;
        for (int index = 0; index < 3; index++) {
            body.addLast(new Cell(headColumn - index, headRow));
        }
    }

    /**
     * 每次移动前只接受一次有效转向，忽略反向、同向和后续连按。
     */
    public void requestDirection(Direction requested) {
        Objects.requireNonNull(requested, "方向不能为空");
        if (blocked || turnPending || requested == direction || direction.isOpposite(requested)) {
            return;
        }
        nextDirection = requested;
        turnPending = true;
    }

    /**
     * 尝试移动一格。碰撞时保留最后一帧合法位置，后续调用不再改变状态。
     */
    public boolean advance() {
        if (blocked) {
            return false;
        }
        direction = nextDirection;
        turnPending = false;
        Cell nextHead = body.getFirst().next(direction);
        // 在移除尾巴之前检查整个身体，蛇头进入尾巴所在格也算碰撞。
        if (nextHead.column() < 0 || nextHead.column() >= COLUMNS
                || nextHead.row() < 0 || nextHead.row() >= ROWS || body.contains(nextHead)) {
            blocked = true;
            return false;
        }
        body.addFirst(nextHead);
        body.removeLast();
        return true;
    }

    public List<Cell> getBody() {
        return List.copyOf(body);
    }

    public Direction getDirection() {
        return direction;
    }

    public boolean isBlocked() {
        return blocked;
    }
}
