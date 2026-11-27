package com.barkexpress.core;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.Timer;

public class GameLoop implements ActionListener {
    private final Timer timer;
    private final Game game;
    private final GamePanel panel;
    private long lastTickNanos;
    private boolean running;

    public GameLoop(Game game, GamePanel panel) {
        this.game = game;
        this.panel = panel;
        this.timer = new Timer(GameConfig.FRAME_DELAY_MS, this);
        this.running = false;
    }

    public void start() {
        if (!running) {
            lastTickNanos = System.nanoTime();
            running = true;
            timer.start();
        }
    }

    public void stop() {
        if (running) {
            running = false;
            timer.stop();
        }
    }

    public boolean isRunning() {
        return running;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        long now = System.nanoTime();
        double dt = (now - lastTickNanos) / 1_000_000_000.0;
        lastTickNanos = now;

        if (dt > GameConfig.MAX_DELTA_SECONDS) {
            dt = GameConfig.MAX_DELTA_SECONDS;
        }

        game.update(dt);
        panel.repaint();
    }
}