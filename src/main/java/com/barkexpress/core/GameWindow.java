package com.barkexpress.core;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.WindowConstants;

public class GameWindow extends JFrame {
    private final GamePanel gamePanel;

    public GameWindow() {
        super(GameConfig.WINDOW_TITLE);

        this.gamePanel = new GamePanel();

        setLayout(new BorderLayout());
        add(gamePanel, BorderLayout.CENTER);

        setMinimumSize(new Dimension(GameConfig.MIN_WIDTH, GameConfig.MIN_HEIGHT));
        setResizable(true);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                gamePanel.stopGame();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                System.exit(0);
            }
        });

        pack();
        setLocationRelativeTo(null);
    }

    public void start() {
        setVisible(true);
        gamePanel.startGame();
    }
}