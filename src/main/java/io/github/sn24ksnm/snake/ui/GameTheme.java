package io.github.sn24ksnm.snake.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * 统一菜单和游戏页面的配色、字体及绘制质量。
 */
final class GameTheme {
    static final Color BACKGROUND = new Color(0xF5F4F0);
    static final Color SURFACE = Color.WHITE;
    static final Color TEXT = new Color(0x252B30);
    static final Color MUTED = new Color(0x70777D);
    static final Color BORDER = new Color(0xDCDDD8);
    static final Color ACCENT = new Color(0xC8582B);
    static final Color ACCENT_HOVER = new Color(0xB54C23);
    static final Color ACCENT_PRESSED = new Color(0x9C401C);
    static final Color ACCENT_LIGHT = new Color(0xFFF1E7);
    static final Color SNAKE = new Color(0x526D80);

    private GameTheme() {
    }

    static Font font(int style, int size) {
        return new Font("Microsoft YaHei UI", style, size);
    }

    static void smooth(Graphics2D graphics) {
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }
}
