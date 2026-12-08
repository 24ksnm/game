package io.github.sn24ksnm.snake.model;

/**
 * 难度只改变每次移动之间的间隔，其他游戏规则保持一致。
 */
public enum Difficulty {
    EASY("简单", "速度舒缓", 180),
    MEDIUM("中等", "速度适中", 120),
    HARD("困难", "速度迅捷", 75);

    private final String displayName;
    private final String description;
    private final int moveIntervalMillis;

    Difficulty(String displayName, String description, int moveIntervalMillis) {
        this.displayName = displayName;
        this.description = description;
        this.moveIntervalMillis = moveIntervalMillis;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public int getMoveIntervalMillis() {
        return moveIntervalMillis;
    }
}
