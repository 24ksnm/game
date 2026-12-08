package io.github.sn24ksnm.snake.model;

/**
 * 屏幕坐标中向下为正方向，方向同时用于移动计算与蛇头绘制。
 */
public enum Direction {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    private final int columnStep;
    private final int rowStep;

    Direction(int columnStep, int rowStep) {
        this.columnStep = columnStep;
        this.rowStep = rowStep;
    }

    public int getColumnStep() {
        return columnStep;
    }

    public int getRowStep() {
        return rowStep;
    }

    public boolean isOpposite(Direction other) {
        return columnStep + other.columnStep == 0 && rowStep + other.rowStep == 0;
    }
}
