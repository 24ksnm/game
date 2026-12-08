package io.github.sn24ksnm.snake.ui;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;

/**
 * 使用矢量绘图生成菜单插画，不依赖外部图片素材。
 */
final class SnakeIllustration extends JPanel {
    SnakeIllustration() {
        setOpaque(false);
        setPreferredSize(new Dimension(410, 260));
        getAccessibleContext().setAccessibleName("蓝灰色小蛇与橙色食物插画");
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D canvas = (Graphics2D) graphics.create();
        GameTheme.smooth(canvas);
        canvas.setColor(new Color(0xE9EDF0));
        canvas.fillRoundRect(0, 0, getWidth(), getHeight(), 32, 32);

        // 使用固定逻辑坐标等比缩放，窗口尺寸改变时保持线条与图形比例。
        double scale = Math.min(getWidth() / 410.0, getHeight() / 260.0);
        canvas.translate((getWidth() - 410 * scale) / 2,
                (getHeight() - 260 * scale) / 2);
        canvas.scale(scale, scale);
        canvas.setColor(new Color(0xCED7DD));
        for (int x = 25; x < 410; x += 24) {
            for (int y = 22; y < 260; y += 24) {
                canvas.fillOval(x, y, 2, 2);
            }
        }

        Path2D body = new Path2D.Double();
        body.moveTo(69, 185);
        body.lineTo(132, 185);
        body.quadTo(153, 185, 153, 164);
        body.lineTo(153, 96);
        body.quadTo(153, 75, 174, 75);
        body.lineTo(240, 75);
        body.quadTo(261, 75, 261, 96);
        body.lineTo(261, 143);
        body.quadTo(261, 164, 282, 164);
        body.lineTo(325, 164);

        canvas.setStroke(new BasicStroke(30, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        canvas.translate(0, 5);
        canvas.setColor(new Color(0xD4DCE2));
        canvas.draw(body);
        canvas.translate(0, -5);
        canvas.setColor(GameTheme.SNAKE);
        canvas.draw(body);
        canvas.setColor(new Color(0x668397));
        canvas.fillRoundRect(307, 147, 36, 34, 22, 22);
        canvas.setColor(Color.WHITE);
        canvas.fillOval(326, 152, 7, 7);
        canvas.fillOval(326, 169, 7, 7);
        canvas.setColor(GameTheme.TEXT);
        canvas.fillOval(330, 154, 3, 3);
        canvas.fillOval(330, 171, 3, 3);

        canvas.setColor(new Color(0xEED2BB));
        canvas.fillOval(312, 44, 42, 42);
        canvas.setColor(GameTheme.ACCENT);
        canvas.fillRoundRect(321, 53, 24, 24, 9, 9);
        canvas.setColor(new Color(0xF19B66));
        canvas.fillOval(326, 57, 5, 5);
        canvas.dispose();
    }
}
