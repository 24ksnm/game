package io.github.sn24ksnm.snake.model;

/**
 * 结束时的不可变结果，切换页面后不再依赖游戏中的可变状态。
 */
public record GameResult(Difficulty difficulty, int score, GameStatus status) {
}
