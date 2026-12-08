package io.github.sn24ksnm.snake.ui;

import io.github.sn24ksnm.snake.model.Difficulty;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

/**
 * 游戏页面框架，接收菜单选定的难度；棋盘和游戏循环将在此页面接入。
 */
final class GamePanel extends JPanel {
    private final Difficulty difficulty;
    private final JLabel title = new JLabel();

    GamePanel(Difficulty difficulty, Runnable onBack) {
        super(new BorderLayout(0, 24));
        this.difficulty = difficulty;
        setBackground(GameTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(28, 40, 28, 40));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        title.setText(this.difficulty.getDisplayName() + "模式");
        title.setFont(GameTheme.font(Font.BOLD, 24));
        title.setForeground(GameTheme.TEXT);
        header.add(title, BorderLayout.WEST);
        JLabel score = new JLabel("得分  0");
        score.setFont(GameTheme.font(Font.BOLD, 20));
        score.setForeground(GameTheme.TEXT);
        header.add(score, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(Box.createVerticalGlue());
        SnakeIllustration illustration = new SnakeIllustration();
        illustration.setMaximumSize(new Dimension(410, 260));
        illustration.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(illustration);
        content.add(Box.createVerticalStrut(24));
        JLabel ready = new JLabel("准备就绪");
        ready.setFont(GameTheme.font(Font.BOLD, 26));
        ready.setForeground(GameTheme.TEXT);
        ready.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(ready);
        content.add(Box.createVerticalStrut(10));
        JLabel selected = new JLabel("当前难度：" + difficulty.getDisplayName()
                + " · " + difficulty.getDescription());
        selected.setFont(GameTheme.font(Font.PLAIN, 14));
        selected.setForeground(GameTheme.MUTED);
        selected.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(selected);
        content.add(Box.createVerticalGlue());
        add(content, BorderLayout.CENTER);

        ActionButton backButton = new ActionButton("返回菜单", false);
        backButton.addActionListener(event -> onBack.run());
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(backButton, BorderLayout.WEST);
        add(footer, BorderLayout.SOUTH);
    }
}
