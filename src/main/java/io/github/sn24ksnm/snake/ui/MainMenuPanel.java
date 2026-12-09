package io.github.sn24ksnm.snake.ui;

import io.github.sn24ksnm.snake.model.Difficulty;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.Consumer;

/**
 * 主菜单保留用户的难度选择，通过回调交给窗口切换页面。
 */
final class MainMenuPanel extends JPanel {
    private Difficulty selectedDifficulty = Difficulty.EASY;
    private final ActionButton startButton = new ActionButton("开始游戏  →", true);
    private final JLabel difficultySummary = label("", Font.PLAIN, 12, true);

    MainMenuPanel(Consumer<Difficulty> onStart, Runnable onExit) {
        super(new BorderLayout(0, 24));
        setBackground(GameTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(28, 40, 26, 40));
        add(createHeader(), BorderLayout.NORTH);
        add(createHero(), BorderLayout.CENTER);
        add(createControls(onStart, onExit), BorderLayout.SOUTH);
    }

    JButton getStartButton() {
        return startButton;
    }

    private JPanel createHeader() {
        JPanel header = transparentPanel(new BorderLayout());
        JLabel brand = label("S N A K E", Font.BOLD, 16, false);
        brand.setForeground(GameTheme.ACCENT);
        header.add(brand, BorderLayout.WEST);
        header.add(label("经典玩法，自由节奏", Font.PLAIN, 13, true), BorderLayout.EAST);
        return header;
    }

    private JPanel createHero() {
        JPanel hero = transparentPanel(new BorderLayout(30, 0));
        JPanel introduction = transparentPanel(null);
        introduction.setLayout(new BoxLayout(introduction, BoxLayout.Y_AXIS));
        introduction.setPreferredSize(new Dimension(330, 240));
        introduction.add(Box.createVerticalGlue());
        introduction.add(label("贪吃蛇", Font.BOLD, 48, false));
        introduction.add(Box.createVerticalStrut(16));
        introduction.add(label("一口食物，一次成长。", Font.PLAIN, 18, false));
        introduction.add(Box.createVerticalStrut(8));
        introduction.add(label("选好节奏，开始属于你的这一局。", Font.PLAIN, 14, true));
        introduction.add(Box.createVerticalStrut(26));
        introduction.add(label("吃到食物 +10 分  ·  碰撞即结束", Font.PLAIN, 13, true));
        introduction.add(Box.createVerticalGlue());
        hero.add(introduction, BorderLayout.WEST);
        hero.add(new SnakeIllustration(), BorderLayout.CENTER);
        return hero;
    }

    private JPanel createControls(Consumer<Difficulty> onStart, Runnable onExit) {
        JPanel controls = transparentPanel(new BorderLayout(0, 16));
        JPanel heading = transparentPanel(new BorderLayout());
        heading.add(label("选择难度", Font.BOLD, 16, false), BorderLayout.WEST);
        updateDifficultySummary();
        heading.add(difficultySummary, BorderLayout.EAST);
        controls.add(heading, BorderLayout.NORTH);

        JPanel options = transparentPanel(new GridLayout(1, 3, 14, 0));
        ButtonGroup difficultyGroup = new ButtonGroup();
        for (Difficulty difficulty : Difficulty.values()) {
            DifficultyButton option = new DifficultyButton(difficulty);
            option.setSelected(difficulty == selectedDifficulty);
            option.addActionListener(event -> {
                selectedDifficulty = difficulty;
                updateDifficultySummary();
            });
            difficultyGroup.add(option);
            options.add(option);
        }
        controls.add(options, BorderLayout.CENTER);

        JPanel footer = transparentPanel(new BorderLayout(16, 0));
        footer.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        JPanel actions = transparentPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        startButton.setPreferredSize(new Dimension(210, 50));
        startButton.addActionListener(event -> onStart.accept(selectedDifficulty));
        actions.add(startButton);
        actions.add(Box.createHorizontalStrut(12));
        ActionButton exitButton = new ActionButton("退出", false);
        exitButton.setPreferredSize(new Dimension(92, 50));
        exitButton.addActionListener(event -> onExit.run());
        actions.add(exitButton);
        footer.add(actions, BorderLayout.WEST);
        footer.add(label("方向键 / WASD 控制", Font.PLAIN, 12, true), BorderLayout.EAST);
        controls.add(footer, BorderLayout.SOUTH);
        return controls;
    }

    private void updateDifficultySummary() {
        difficultySummary.setText(selectedDifficulty.getDisplayName() + " · "
                + selectedDifficulty.getSpeedDescription() + " · 仅改变速度，局内固定");
    }

    private static JPanel transparentPanel(java.awt.LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    private static JLabel label(String text, int style, int size, boolean muted) {
        JLabel label = new JLabel(text);
        label.setFont(GameTheme.font(style, size));
        label.setForeground(muted ? GameTheme.MUTED : GameTheme.TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }
}
