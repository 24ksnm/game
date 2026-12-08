package io.github.sn24ksnm.snake.ui;

import io.github.sn24ksnm.snake.model.Difficulty;
import io.github.sn24ksnm.snake.model.Direction;
import io.github.sn24ksnm.snake.model.SnakeModel;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/**
 * 游戏页面负责键盘输入与定时移动，所有状态更新都在 Swing 事件调度线程中完成。
 */
final class GamePanel extends JPanel {
    private final SnakeModel model = new SnakeModel();
    private final BoardPanel board = new BoardPanel(model);
    private final JLabel status = new JLabel("方向键 / WASD 控制 · 碰撞后停止移动");
    private final Timer moveTimer;

    GamePanel(Difficulty difficulty, Runnable onBack) {
        super(new BorderLayout(0, 24));
        setBackground(GameTheme.BACKGROUND);
        setFocusable(true);
        setBorder(BorderFactory.createEmptyBorder(28, 40, 28, 40));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel(difficulty.getDisplayName() + "模式");
        title.setFont(GameTheme.font(Font.BOLD, 24));
        title.setForeground(GameTheme.TEXT);
        header.add(title, BorderLayout.WEST);
        JLabel score = new JLabel("得分  0");
        score.setFont(GameTheme.font(Font.BOLD, 20));
        score.setForeground(GameTheme.TEXT);
        header.add(score, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        add(board, BorderLayout.CENTER);

        ActionButton backButton = new ActionButton("返回菜单", false);
        backButton.addActionListener(event -> {
            stopGame();
            onBack.run();
        });
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(backButton, BorderLayout.WEST);
        status.setFont(GameTheme.font(Font.PLAIN, 13));
        status.setForeground(GameTheme.MUTED);
        footer.add(status, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        moveTimer = new Timer(difficulty.getMoveIntervalMillis(), event -> advance());
        moveTimer.setCoalesce(true);
        bindDirection(Direction.UP, KeyEvent.VK_UP, KeyEvent.VK_W);
        bindDirection(Direction.DOWN, KeyEvent.VK_DOWN, KeyEvent.VK_S);
        bindDirection(Direction.LEFT, KeyEvent.VK_LEFT, KeyEvent.VK_A);
        bindDirection(Direction.RIGHT, KeyEvent.VK_RIGHT, KeyEvent.VK_D);
    }

    void startGame() {
        if (!model.isBlocked()) {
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
        if (!model.advance()) {
            stopGame();
            status.setText("发生碰撞 · 返回菜单可重新开始");
            status.setForeground(GameTheme.ACCENT);
        }
        board.repaint();
    }

    private void bindDirection(Direction direction, int arrowKey, int letterKey) {
        String actionName = "turn-" + direction.name();
        // 窗口级绑定避免按钮获得焦点后方向键失效；隐藏页面不参与按键处理。
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(arrowKey, 0), actionName);
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(letterKey, 0), actionName);
        getActionMap().put(actionName, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                model.requestDirection(direction);
            }
        });
    }
}
