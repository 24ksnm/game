package io.github.sn24ksnm.snake.ui;

import io.github.sn24ksnm.snake.model.Difficulty;

import javax.swing.JToggleButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

/**
 * 难度选择卡片由 ButtonGroup 管理互斥选择，选中状态使用文字及圆点共同表达。
 */
final class DifficultyButton extends JToggleButton {
    private final Difficulty difficulty;

    DifficultyButton(Difficulty difficulty) {
        this.difficulty = difficulty;
        setPreferredSize(new Dimension(240, 108));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        getAccessibleContext().setAccessibleName(difficulty.getDisplayName() + "，"
                + difficulty.getDescription() + "，" + difficulty.getSpeedDescription());
        setToolTipText(difficulty.getDisplayName() + "：" + difficulty.getSpeedDescription()
                + "，本局速度固定");
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D canvas = (Graphics2D) graphics.create();
        GameTheme.smooth(canvas);
        canvas.setColor(isSelected() ? GameTheme.ACCENT_LIGHT : GameTheme.SURFACE);
        canvas.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 20, 20);
        canvas.setStroke(new BasicStroke(isSelected() || hasFocus() ? 2 : 1));
        canvas.setColor(isSelected() || hasFocus() ? GameTheme.ACCENT : GameTheme.BORDER);
        if (getModel().isRollover() && !isSelected()) {
            canvas.setColor(GameTheme.MUTED);
        }
        canvas.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 20, 20);

        canvas.setFont(GameTheme.font(Font.BOLD, 19));
        canvas.setColor(GameTheme.TEXT);
        canvas.drawString(difficulty.getDisplayName(), 22, 36);
        canvas.setFont(GameTheme.font(Font.PLAIN, 13));
        canvas.setColor(GameTheme.MUTED);
        canvas.drawString(difficulty.getDescription(), 22, 67);
        canvas.setFont(GameTheme.font(Font.PLAIN, 12));
        canvas.drawString(difficulty.getSpeedDescription(), 22, 89);

        int indicatorX = getWidth() - 36;
        canvas.setColor(isSelected() ? GameTheme.ACCENT : GameTheme.BORDER);
        canvas.drawOval(indicatorX, 22, 14, 14);
        if (isSelected()) {
            canvas.fillOval(indicatorX + 4, 26, 7, 7);
        }
        // 递增条形辅助表达速度，不依赖颜色区分三个难度。
        for (int index = 0; index < 3; index++) {
            canvas.setColor(index <= difficulty.ordinal() ? GameTheme.ACCENT : GameTheme.BORDER);
            canvas.fillRoundRect(getWidth() - 54 + index * 11, 72 - index * 5,
                    6, 8 + index * 5, 3, 3);
        }
        canvas.dispose();
    }
}
