package io.github.sn24ksnm.snake.ui;

import javax.swing.JButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;

/**
 * 自绘圆角按钮，保留 Swing 按钮的键盘操作与可访问性行为。
 */
final class ActionButton extends JButton {
    private final boolean primary;

    ActionButton(String text, boolean primary) {
        super(text);
        this.primary = primary;
        setFont(GameTheme.font(Font.BOLD, 15));
        setForeground(primary ? Color.WHITE : GameTheme.TEXT);
        setMargin(new Insets(13, 26, 13, 26));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D canvas = (Graphics2D) graphics.create();
        GameTheme.smooth(canvas);
        Color fill = primary ? GameTheme.ACCENT : GameTheme.SURFACE;
        if (getModel().isPressed()) {
            fill = primary ? GameTheme.ACCENT_PRESSED : GameTheme.BORDER;
        } else if (getModel().isRollover()) {
            fill = primary ? GameTheme.ACCENT_HOVER : new Color(0xECEDE8);
        }
        canvas.setColor(fill);
        canvas.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
        if (hasFocus()) {
            canvas.setColor(primary ? Color.WHITE : GameTheme.ACCENT);
            canvas.setStroke(new BasicStroke(2));
            canvas.drawRoundRect(4, 4, getWidth() - 9, getHeight() - 9, 12, 12);
        }
        canvas.dispose();
        super.paintComponent(graphics);
    }
}
