package io.github.sn24ksnm.snake.model;

/**
 * 一局游戏的状态；结束后不再接收转向或继续移动。
 */
public enum GameStatus {
    RUNNING("游戏进行中"),
    WALL_COLLISION("撞到墙壁，本局结束"),
    SELF_COLLISION("碰到自身身体，本局结束"),
    BOARD_FILLED("你已填满整个棋盘");

    private final String description;

    GameStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
