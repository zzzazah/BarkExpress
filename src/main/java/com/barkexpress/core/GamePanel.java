package com.barkexpress.core;

import com.barkexpress.input.KeyInputHandler;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

public class GamePanel extends JPanel {
    private final Game game;
    private final GameLoop gameLoop;

    public GamePanel() {
        setPreferredSize(new Dimension(GameConfig.DEFAULT_WIDTH, GameConfig.DEFAULT_HEIGHT));
        setBackground(new Color(135, 198, 232));
        setDoubleBuffered(true);
        setFocusable(true);

        KeyInputHandler keyHandler = new KeyInputHandler();
        keyHandler.bindTo(this);

        this.game = new Game(keyHandler);
        this.gameLoop = new GameLoop(game, this);
    }

    public void startGame() {
        gameLoop.start();
        requestFocusInWindow();
    }

    public void stopGame() {
        gameLoop.stop();
    }

    public Game getGame() {
        return game;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();

        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        game.render(g2d, getWidth(), getHeight());

        g2d.dispose();
    }
}