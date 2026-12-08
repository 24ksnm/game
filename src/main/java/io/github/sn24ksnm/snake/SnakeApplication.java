package io.github.sn24ksnm.snake;

import io.github.sn24ksnm.snake.ui.GameWindow;

import javax.swing.SwingUtilities;

/**
 * 桌面应用入口，负责在 Swing 事件调度线程中创建主窗口。
 */
public final class SnakeApplication {

    private SnakeApplication() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameWindow().setVisible(true));
    }
}
