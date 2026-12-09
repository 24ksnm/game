package io.github.sn24ksnm.snake.ui;

import io.github.sn24ksnm.snake.model.GameResult;
import io.github.sn24ksnm.snake.model.GameStatus;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;

/**
 * 独立结算页面，只展示结束时的分数、难度与原因，不继续运行游戏计时器。
 */
final class ResultPanel extends JPanel {
    private final JLabel title = label("本局结束", Font.BOLD, 32, false);
    private final JLabel reason = label("", Font.PLAIN, 14, true);
    private final JLabel finalScore = label("0", Font.BOLD, 64, false);
    private final JLabel mode = label("", Font.PLAIN, 13, true);
    private final ActionButton restartButton = new ActionButton("再来一局", true);

    ResultPanel(Runnable onRestart, Runnable onBack) {
        super(new GridBagLayout());
        setBackground(GameTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D canvas = (Graphics2D) graphics.create();
                GameTheme.smooth(canvas);
                canvas.setColor(GameTheme.SURFACE);
                canvas.fillRoundRect(0, 0, getWidth(), getHeight(), 28, 28);
                canvas.setColor(GameTheme.BORDER);
                canvas.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 28, 28);
                canvas.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(36, 44, 36, 44));
        JLabel brand = label("S N A K E", Font.BOLD, 13, false);
        brand.setForeground(GameTheme.ACCENT);
        card.add(brand);
        card.add(Box.createVerticalStrut(20));
        card.add(title);
        card.add(Box.createVerticalStrut(10));
        card.add(reason);
        card.add(Box.createVerticalStrut(24));
        card.add(label("最终得分", Font.PLAIN, 14, true));
        finalScore.setForeground(GameTheme.ACCENT);
        card.add(finalScore);
        card.add(Box.createVerticalStrut(8));
        card.add(mode);
        card.add(Box.createVerticalStrut(30));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        actions.setOpaque(false);
        restartButton.setPreferredSize(new Dimension(156, 50));
        restartButton.setToolTipText("沿用本局难度，分数和蛇身重新开始");
        restartButton.addActionListener(event -> onRestart.run());
        actions.add(restartButton);
        ActionButton backButton = new ActionButton("返回菜单", false);
        backButton.setPreferredSize(new Dimension(156, 50));
        backButton.setToolTipText("返回菜单，保留已选择的难度");
        backButton.addActionListener(event -> onBack.run());
        actions.add(backButton);
        card.add(actions);
        add(card);
    }

    void showResult(GameResult result) {
        title.setText(result.status() == GameStatus.BOARD_FILLED ? "棋盘已填满" : "本局结束");
        reason.setText(result.status().getDescription());
        finalScore.setText(String.valueOf(result.score()));
        mode.setText(result.difficulty().getDisplayName() + "模式 · "
                + result.difficulty().getSpeedDescription());
    }

    JButton getRestartButton() {
        return restartButton;
    }

    private static JLabel label(String text, int style, int size, boolean muted) {
        JLabel label = new JLabel(text);
        label.setFont(GameTheme.font(style, size));
        label.setForeground(muted ? GameTheme.MUTED : GameTheme.TEXT);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }
}
