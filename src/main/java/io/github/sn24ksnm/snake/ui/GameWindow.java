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
    private GameResult lastResult;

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
        if (game != null) {
            game.stopGame();
            content.remove(game);
        }
        game = new GamePanel(difficulty, this::showMenu, this::showResult);
        content.add(game, GAME_CARD);
        getRootPane().setDefaultButton(null);
        pages.show(content, GAME_CARD);
        content.revalidate();
        content.repaint();
        game.startGame();
    }

    private void showResult(GameResult result) {
        game.stopGame();
        lastResult = result;
        resultPanel.showResult(result);
        pages.show(content, RESULT_CARD);
        getRootPane().setDefaultButton(resultPanel.getRestartButton());
        resultPanel.getRestartButton().requestFocusInWindow();
    }

    private void restartGame() {
        if (lastResult != null) {
            startGame(lastResult.difficulty());
        }
    }

    private void showMenu() {
        if (game != null) {
            game.stopGame();
        }
        pages.show(content, MENU_CARD);
        getRootPane().setDefaultButton(menu.getStartButton());
        menu.getStartButton().requestFocusInWindow();
    }

    @Override
    public void dispose() {
        if (game != null) {
            game.stopGame();
        }
        super.dispose();
    }
}
