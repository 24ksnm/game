package io.github.sn24ksnm.snake.ui;

import io.github.sn24ksnm.snake.model.Cell;
import io.github.sn24ksnm.snake.model.Direction;
import io.github.sn24ksnm.snake.model.SnakeModel;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;

/**
 * 将固定格数的逻辑棋盘等比绘制到可用空间，窗口缩放不改变游戏规则。
 */
final class BoardPanel extends JPanel {
    private static final int PADDING = 12;
    private final SnakeModel model;

    BoardPanel(SnakeModel model) {
        this.model = model;
        setOpaque(false);
        setPreferredSize(new Dimension(744, 504));
        getAccessibleContext().setAccessibleName("贪吃蛇棋盘");
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        int cellSize = Math.min((getWidth() - 2 * PADDING) / SnakeModel.COLUMNS,
                (getHeight() - 2 * PADDING) / SnakeModel.ROWS);
        if (cellSize <= 0) {
            return;
        }
        int boardWidth = cellSize * SnakeModel.COLUMNS;
        int boardHeight = cellSize * SnakeModel.ROWS;
        Graphics2D canvas = (Graphics2D) graphics.create();
        GameTheme.smooth(canvas);
        canvas.translate((getWidth() - boardWidth) / 2, (getHeight() - boardHeight) / 2);
        paintGrid(canvas, boardWidth, boardHeight, cellSize);
        paintFood(canvas, cellSize);
        paintSnake(canvas, cellSize);
        canvas.dispose();
    }

    private void paintGrid(Graphics2D canvas, int width, int height, int size) {
        canvas.setColor(GameTheme.SURFACE);
        canvas.fillRect(0, 0, width, height);
        canvas.setColor(new Color(0xEFF0F1));
        for (int column = 1; column < SnakeModel.COLUMNS; column++) {
            canvas.drawLine(column * size, 0, column * size, height);
        }
        for (int row = 1; row < SnakeModel.ROWS; row++) {
            canvas.drawLine(0, row * size, width, row * size);
        }
        canvas.setColor(GameTheme.BORDER);
        canvas.drawRect(0, 0, width, height);
    }

    private void paintFood(Graphics2D canvas, int size) {
        Cell food = model.getFood();
        if (food == null) {
            return;
        }
        int inset = Math.max(2, size / 5);
        int diameter = size - 2 * inset;
        int x = food.column() * size + inset;
        int y = food.row() * size + inset;
        canvas.setColor(GameTheme.ACCENT_LIGHT);
        canvas.fillOval(food.column() * size + 1, food.row() * size + 1, size - 2, size - 2);
        canvas.setColor(GameTheme.ACCENT);
        canvas.fillRoundRect(x, y, diameter, diameter, size / 3, size / 3);
        canvas.setColor(new Color(0xFFD4B7));
        int highlightSize = Math.max(2, size / 6);
        canvas.fillOval(x + diameter / 4, y + diameter / 5, highlightSize, highlightSize);
    }

    private void paintSnake(Graphics2D canvas, int size) {
        List<Cell> body = model.getBody();
        int inset = Math.max(1, size / 10);
        int thickness = size - 2 * inset;
        canvas.setColor(GameTheme.SNAKE);
        // 相邻格子之间补齐连接，转弯时蛇身仍保持连续。
        for (int index = 1; index < body.size(); index++) {
            Cell previous = body.get(index - 1);
            Cell current = body.get(index);
            int x = Math.min(previous.column(), current.column()) * size + inset;
            int y = Math.min(previous.row(), current.row()) * size + inset;
            canvas.fillRect(x, y, Math.abs(previous.column() - current.column()) * size + thickness,
                    Math.abs(previous.row() - current.row()) * size + thickness);
        }
        for (Cell cell : body) {
            canvas.fillRoundRect(cell.column() * size + inset, cell.row() * size + inset,
                    thickness, thickness, size / 2, size / 2);
        }
        Cell head = body.get(0);
        canvas.setColor(new Color(0x668397));
        canvas.fillRoundRect(head.column() * size + inset, head.row() * size + inset,
                thickness, thickness, size / 2, size / 2);
        paintEyes(canvas, head, model.getDirection(), size);
    }

    private void paintEyes(Graphics2D canvas, Cell head, Direction direction, int size) {
        double centerX = (head.column() + 0.5) * size;
        double centerY = (head.row() + 0.5) * size;
        int eyeSize = Math.max(3, size / 5);
        int pupilSize = Math.max(1, eyeSize / 2);
        for (int side : new int[]{-1, 1}) {
            int eyeX = (int) Math.round(centerX + direction.getColumnStep() * size * 0.18
                    - direction.getRowStep() * side * size * 0.20 - eyeSize / 2.0);
            int eyeY = (int) Math.round(centerY + direction.getRowStep() * size * 0.18
                    + direction.getColumnStep() * side * size * 0.20 - eyeSize / 2.0);
            canvas.setColor(Color.WHITE);
            canvas.fillOval(eyeX, eyeY, eyeSize, eyeSize);
            canvas.setColor(GameTheme.TEXT);
            canvas.fillOval(eyeX + (eyeSize - pupilSize) / 2 + direction.getColumnStep(),
                    eyeY + (eyeSize - pupilSize) / 2 + direction.getRowStep(), pupilSize, pupilSize);
        }
    }
}
