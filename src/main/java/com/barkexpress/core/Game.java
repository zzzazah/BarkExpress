package com.barkexpress.core;

import com.barkexpress.entities.GameObject;
import com.barkexpress.input.KeyInputHandler;
import com.barkexpress.player.BulldogPlayer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Game {
    private final ScreenManager screenManager;
    private final KeyInputHandler keyHandler;
    private final List<GameObject> activeObjects;
    private final BulldogPlayer player;

    private double previewRoadOffset = 0.0;
    private double previewLateralX = 0.0;

    public Game(KeyInputHandler keyHandler) {
        this.keyHandler = keyHandler;
        this.screenManager = new ScreenManager(GameState.MENU);
        this.activeObjects = new ArrayList<>();
        this.player = new BulldogPlayer("Barnaby", 0.0, 0.0);
    }

    public void update(double dt) {
        if (keyHandler.consumeJustPressed("PAUSE")) {
            screenManager.togglePause();
        }

        GameState state = screenManager.getCurrentState();

        if (state == GameState.MENU) {
            player.update(dt);
            if (keyHandler.consumeJustPressed("INTERACT")) {
                screenManager.setState(GameState.OUTDOOR_DRIVING);
            }
            return;
        }

        if (state == GameState.OUTDOOR_DRIVING) {
            updateOutdoorPreview(dt);
            for (GameObject obj : activeObjects) {
                obj.update(dt);
            }
        }
    }

    private void updateOutdoorPreview(double dt) {
        double speed = 0.0;
        if (keyHandler.isHeld("MOVE_FORWARD")) {
            speed = 260.0;
        } else if (keyHandler.isHeld("MOVE_BACKWARD")) {
            speed = -130.0;
        }

        double steerInput = 0.0;
        if (keyHandler.isHeld("MOVE_LEFT")) {
            steerInput -= 1.0;
        }
        if (keyHandler.isHeld("MOVE_RIGHT")) {
            steerInput += 1.0;
        }

        previewRoadOffset = (previewRoadOffset + speed * dt) % 60.0;
        if (previewRoadOffset < 0) {
            previewRoadOffset += 60.0;
        }

        previewLateralX += steerInput * 240.0 * dt;
        previewLateralX = Math.max(-160.0, Math.min(160.0, previewLateralX));

        player.updateRidingAnimation(speed, steerInput, dt);
    }

    public void render(Graphics2D g2d, int width, int height) {
        drawSceneBackground(g2d, width, height);

        for (GameObject obj : activeObjects) {
            obj.render(g2d);
        }

        int sx = (width / 2) + (int) previewLateralX;
        int sy = (int) (height * 0.87);
        drawScooterBase(g2d, sx, sy);

        player.setScreenRenderPosition(sx, sy, 1.0);
        player.render(g2d);

        drawTopHUD(g2d);
        drawGpsPhoneFrame(g2d, width, height);

        if (screenManager.getCurrentState() == GameState.PAUSED) {
            drawPauseOverlay(g2d, width, height);
        }
    }

    private void drawSceneBackground(Graphics2D g2d, int w, int h) {
        int horizonY = (int) (h * 0.45);

        g2d.setColor(new Color(142, 206, 242));
        g2d.fillRect(0, 0, w, horizonY);

        g2d.setColor(new Color(106, 176, 76));
        g2d.fillRect(0, horizonY, w, h - horizonY);

        int roadTopWidth = (int) (w * 0.14);
        int roadBottomWidth = (int) (w * 0.62);
        int centerX = w / 2;

        int[] roadX = {
            centerX - roadTopWidth / 2,
            centerX + roadTopWidth / 2,
            centerX + roadBottomWidth / 2,
            centerX - roadBottomWidth / 2
        };
        int[] roadY = {horizonY, horizonY, h, h};

        g2d.setColor(new Color(88, 92, 104));
        g2d.fillPolygon(roadX, roadY, 4);

        g2d.setColor(new Color(247, 201, 72));
        g2d.setStroke(new BasicStroke(4f));
        for (int y = horizonY + (int) previewRoadOffset; y < h; y += 60) {
            g2d.drawLine(centerX, y, centerX, Math.min(h, y + 28));
        }
    }

    private void drawScooterBase(Graphics2D g2d, int sx, int sy) {

        g2d.setColor(new Color(43, 33, 30, 80));
        g2d.fillOval(sx - 40, sy - 10, 80, 20);

        g2d.setColor(new Color(43, 33, 30));
        g2d.fillRoundRect(sx - 10, sy - 22, 20, 22, 8, 8);
        g2d.setColor(new Color(67, 184, 162));
        g2d.fillRoundRect(sx - 26, sy - 54, 52, 38, 14, 14);
        g2d.setColor(new Color(43, 33, 30));
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRoundRect(sx - 26, sy - 54, 52, 38, 14, 14);

        g2d.setColor(new Color(255, 247, 230));
        g2d.fillRoundRect(sx - 24, sy - 76, 48, 26, 6, 6);
        g2d.setColor(new Color(43, 33, 30));
        g2d.drawRoundRect(sx - 24, sy - 76, 48, 26, 6, 6);
        g2d.setFont(new Font("Monospaced", Font.BOLD, 8));
        g2d.drawString("BARK", sx - 10, sy - 64);
        g2d.drawString("EXPRESS", sx - 17, sy - 55);
    }

    private void drawTopHUD(Graphics2D g2d) {
        g2d.setColor(new Color(43, 33, 30, 215));
        g2d.fillRoundRect(20, 20, 490, 74, 14, 14);
        g2d.setColor(new Color(255, 247, 230));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 18));
        g2d.drawString("BARK EXPRESS — BulldogPlayer Active (" + player.getAnimationState() + ")", 36, 50);

        g2d.setFont(new Font("SansSerif", Font.PLAIN, 14));
        String prompt = switch (screenManager.getCurrentState()) {
            case MENU -> "State: MENU — Press [E] to ride";
            case OUTDOOR_DRIVING -> "State: OUTDOOR — [W/A/S/D] Ride & Lean | [ESC] Pause";
            case PAUSED -> "State: PAUSED — Press [ESC] to resume";
            default -> "State: " + screenManager.getCurrentState();
        };
        g2d.drawString(prompt, 36, 75);
    }

    private void drawGpsPhoneFrame(Graphics2D g2d, int w, int h) {
        int gpsW = 220;
        int gpsH = 280;
        int gpsX = w - gpsW - 20;
        int gpsY = h - gpsH - 20;

        g2d.setColor(new Color(30, 34, 41));
        g2d.fillRoundRect(gpsX, gpsY, gpsW, gpsH, 22, 22);
        g2d.setColor(new Color(234, 230, 223));
        g2d.fillRoundRect(gpsX + 10, gpsY + 34, gpsW - 20, gpsH - 44, 14, 14);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 13));
        drawCenteredString(g2d, "BARK GPS", gpsX, gpsY + 8, gpsW, 20);
    }

    private void drawPauseOverlay(Graphics2D g2d, int w, int h) {
        g2d.setColor(new Color(20, 20, 25, 150));
        g2d.fillRect(0, 0, w, h);

        g2d.setColor(new Color(255, 247, 230));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 32));
        drawCenteredString(g2d, "PAUSED — Press ESC to Resume", 0, h / 2 - 25, w, 50);
    }

    private void drawCenteredString(Graphics2D g2d, String text, int x, int y, int width, int height) {
        FontMetrics metrics = g2d.getFontMetrics(g2d.getFont());
        int drawX = x + (width - metrics.stringWidth(text)) / 2;
        int drawY = y + ((height - metrics.getHeight()) / 2) + metrics.getAscent();
        g2d.drawString(text, drawX, drawY);
    }

    public BulldogPlayer getPlayer() {
        return player;
    }

    public void addGameObject(GameObject object) {
        if (object != null) {
            activeObjects.add(object);
        }
    }

    public List<GameObject> getActiveObjects() {
        return Collections.unmodifiableList(activeObjects);
    }

    public ScreenManager getScreenManager() {
        return screenManager;
    }

    public KeyInputHandler getKeyHandler() {
        return keyHandler;
    }
}