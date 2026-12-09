package io.github.sn24ksnm.snake.ui;

import io.github.sn24ksnm.snake.model.Difficulty;
import io.github.sn24ksnm.snake.model.GameResult;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;

/**
 * 统一管理窗口与页面切换；返回菜单时保留之前选择的难度。
 */
public final class GameWindow extends JFrame {
    private static final String MENU_CARD = "menu";
    private static final String GAME_CARD = "game";
    private static final String RESULT_CARD = "result";

    private final CardLayout pages = new CardLayout();
    private final JPanel content = new JPanel(pages);
    private final MainMenuPanel menu;
    private final ResultPanel resultPanel;
    private GamePanel game;
    private Difficulty currentDifficulty;

    public GameWindow() {
        super("贪吃蛇 · SNAKE");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 720);
        setMinimumSize(new Dimension(960, 680));
        menu = new MainMenuPanel(this::startGame, this::dispose);
        resultPanel = new ResultPanel(this::restartGame, this::showMenu);
        content.add(menu, MENU_CARD);
        content.add(resultPanel, RESULT_CARD);
        setContentPane(content);
        getRootPane().setDefaultButton(menu.getStartButton());
        setLocationRelativeTo(null);
    }

    private void startGame(Difficulty difficulty) {
        // 每次开始都建立独立页面，避免下一局继承上一局的状态。
        releaseGame();
        currentDifficulty = difficulty;
        game = new GamePanel(difficulty, this::restartGame, this::showMenu, this::showResult);
        content.add(game, GAME_CARD);
        getRootPane().setDefaultButton(null);
        pages.show(content, GAME_CARD);
        content.revalidate();
        content.repaint();
        game.startGame();
    }

    private void showResult(GameResult result) {
        resultPanel.showResult(result);
        pages.show(content, RESULT_CARD);
        releaseGame();
        content.revalidate();
        content.repaint();
        getRootPane().setDefaultButton(resultPanel.getRestartButton());
        resultPanel.getRestartButton().requestFocusInWindow();
    }

    private void restartGame() {
        if (currentDifficulty != null) {
            startGame(currentDifficulty);
        }
    }

    private void showMenu() {
        pages.show(content, MENU_CARD);
        releaseGame();
        currentDifficulty = null;
        content.revalidate();
        content.repaint();
        getRootPane().setDefaultButton(menu.getStartButton());
        menu.getStartButton().requestFocusInWindow();
    }

    /**
     * 切换页面前停止旧计时器并移除旧游戏；新一局通过重新构造模型重置全部状态。
     */
    private void releaseGame() {
        if (game != null) {
            game.stopGame();
            content.remove(game);
            game = null;
        }
    }

    @Override
    public void dispose() {
        releaseGame();
        super.dispose();
    }
}
