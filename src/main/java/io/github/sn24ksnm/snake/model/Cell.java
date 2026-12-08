package io.github.sn24ksnm.snake.model;

/**
 * 棋盘中的不可变格子坐标，列、行均从零开始。
 */
public record Cell(int column, int row) {
    public Cell next(Direction direction) {
        return new Cell(column + direction.getColumnStep(), row + direction.getRowStep());
    }
}
