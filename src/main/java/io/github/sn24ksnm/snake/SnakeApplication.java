package io.github.sn24ksnm.snake;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * 桌面应用入口，负责在 Swing 事件调度线程中创建主窗口。
 */
public final class SnakeApplication {

    private SnakeApplication() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SnakeApplication::createWindow);
    }

    private static void createWindow() {
        JFrame window = new JFrame("贪吃蛇");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setSize(1000, 720);
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }
}
