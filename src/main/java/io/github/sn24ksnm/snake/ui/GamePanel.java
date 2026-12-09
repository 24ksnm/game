package io.github.sn24ksnm.snake.ui;

import io.github.sn24ksnm.snake.model.Difficulty;
import io.github.sn24ksnm.snake.model.Direction;
import io.github.sn24ksnm.snake.model.GameResult;
import io.github.sn24ksnm.snake.model.SnakeModel;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.function.Consumer;

/**
 * 游戏页面负责键盘输入与定时移动，所有状态更新都在 Swing 事件调度线程中完成。
 */
final class GamePanel extends JPanel {
    private final SnakeModel model = new SnakeModel();
    private final BoardPanel board = new BoardPanel(model);
    private final JLabel status = new JLabel("方向键 / WASD 控制 · 每个食物 +10 分");
    private final JLabel score = new JLabel("得分  0");
    private final Timer moveTimer;
    private final Difficulty difficulty;
    private final Consumer<GameResult> onFinish;

    GamePanel(Difficulty difficulty, Runnable onRestart, Runnable onBack,
              Consumer<GameResult> onFinish) {
        super(new BorderLayout(0, 24));
        this.difficulty = difficulty;
        this.onFinish = onFinish;
        setBackground(GameTheme.BACKGROUND);
        setFocusable(true);
        setBorder(BorderFactory.createEmptyBorder(28, 40, 28, 40));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel(difficulty.getDisplayName() + "模式");
        title.setFont(GameTheme.font(Font.BOLD, 24));
        title.setForeground(GameTheme.TEXT);
        JPanel modeInfo = new JPanel(new BorderLayout(0, 4));
        modeInfo.setOpaque(false);
        modeInfo.add(title, BorderLayout.NORTH);
        JLabel speed = new JLabel(difficulty.getSpeedDescription() + " · 本局速度固定");
        speed.setFont(GameTheme.font(Font.PLAIN, 12));
        speed.setForeground(GameTheme.MUTED);
        modeInfo.add(speed, BorderLayout.SOUTH);
        header.add(modeInfo, BorderLayout.WEST);
        score.setFont(GameTheme.font(Font.BOLD, 20));
        score.setForeground(GameTheme.TEXT);
        header.add(score, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        add(board, BorderLayout.CENTER);

        ActionButton restartButton = new ActionButton("重新开始", false);
        restartButton.setToolTipText("沿用当前难度，分数和蛇身重新开始");
        restartButton.addActionListener(event -> {
            stopGame();
            onRestart.run();
        });
        ActionButton backButton = new ActionButton("返回菜单", false);
        backButton.setToolTipText("结束当前游戏，返回难度选择菜单");
        backButton.addActionListener(event -> {
            stopGame();
            onBack.run();
        });
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.add(restartButton);
        actions.add(backButton);
        footer.add(actions, BorderLayout.WEST);
        status.setFont(GameTheme.font(Font.PLAIN, 13));
        status.setForeground(GameTheme.MUTED);
        footer.add(status, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        // 一局内始终使用菜单选定的移动间隔，得分和蛇身长度不影响速度。
        moveTimer = new Timer(difficulty.getMoveIntervalMillis(), event -> advance());
        moveTimer.setCoalesce(true);
        bindDirection(Direction.UP, KeyEvent.VK_UP, KeyEvent.VK_W);
        bindDirection(Direction.DOWN, KeyEvent.VK_DOWN, KeyEvent.VK_S);
        bindDirection(Direction.LEFT, KeyEvent.VK_LEFT, KeyEvent.VK_A);
        bindDirection(Direction.RIGHT, KeyEvent.VK_RIGHT, KeyEvent.VK_D);
    }

    void startGame() {
        if (!model.isOver()) {
            moveTimer.start();
            requestFocusInWindow();
        }
    }

    void stopGame() {
        moveTimer.stop();
    }

    @Override
    public void removeNotify() {
        stopGame();
        super.removeNotify();
    }

    private void advance() {
        // 页面离开后忽略已排队的定时事件，防止重复结算或覆盖菜单。
        if (!moveTimer.isRunning()) {
            return;
        }
        model.advance();
        score.setText("得分  " + model.getScore());
        board.repaint();
        if (model.isOver()) {
            stopGame();
            onFinish.accept(new GameResult(difficulty, model.getScore(), model.getStatus()));
        }
    }

    private void bindDirection(Direction direction, int arrowKey, int letterKey) {
        String actionName = "turn-" + direction.name();
        // 窗口级绑定避免按钮获得焦点后方向键失效；隐藏页面不参与按键处理。
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(arrowKey, 0), actionName);
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(letterKey, 0), actionName);
        getActionMap().put(actionName, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (moveTimer.isRunning()) {
                    model.requestDirection(direction);
                }
            }
        });
    }
}
