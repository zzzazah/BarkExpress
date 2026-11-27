package com.barkexpress.player;

import com.barkexpress.entities.Character;
import com.barkexpress.utils.AssetLoader;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;

public class BulldogPlayer extends Character {

    public enum AnimationState {
        IDLE,
        DRIVING_STRAIGHT,
        TURNING_LEFT,
        TURNING_RIGHT,
        BRAKING
    }

    private AnimationState animationState;
    private int animationFrame;
    private double animationTimer;
    private double leanAngleRadians;

    private boolean ridingScooter;
    private int coins;

    private final Map<AnimationState, BufferedImage[]> spriteFrames;

    private int screenRenderX;
    private int screenRenderY;
    private double renderScale;

    public BulldogPlayer(String name, double startX, double startY) {
        super("player_bulldog", name, startX, startY, 36.0, 36.0, 220.0);
        this.animationState = AnimationState.IDLE;
        this.animationFrame = 0;
        this.animationTimer = 0.0;
        this.leanAngleRadians = 0.0;
        this.ridingScooter = true;
        this.coins = 0;
        this.screenRenderX = 640;
        this.screenRenderY = 600;
        this.renderScale = 1.0;

        this.spriteFrames = new EnumMap<>(AnimationState.class);
        loadSpritesSafely();
    }

    private void loadSpritesSafely() {
        spriteFrames.put(AnimationState.IDLE, new BufferedImage[] {
            AssetLoader.loadImage("characters/bulldog_idle_01.png"),
            AssetLoader.loadImage("characters/bulldog_idle_02.png")
        });
        spriteFrames.put(AnimationState.DRIVING_STRAIGHT, new BufferedImage[] {
            AssetLoader.loadImage("characters/bulldog_drive_01.png"),
            AssetLoader.loadImage("characters/bulldog_drive_02.png")
        });
        spriteFrames.put(AnimationState.TURNING_LEFT, new BufferedImage[] {
            AssetLoader.loadImage("characters/bulldog_left_01.png")
        });
        spriteFrames.put(AnimationState.TURNING_RIGHT, new BufferedImage[] {
            AssetLoader.loadImage("characters/bulldog_right_01.png")
        });
        spriteFrames.put(AnimationState.BRAKING, new BufferedImage[] {
            AssetLoader.loadImage("characters/bulldog_brake_01.png")
        });
    }

    @Override
    public void update(double dt) {
        double frameDuration = (animationState == AnimationState.IDLE) ? 0.25 : 0.12;
        animationTimer += dt;
        if (animationTimer >= frameDuration) {
            animationTimer -= frameDuration;
            animationFrame = (animationFrame + 1) % 2;
        }
    }

    public void updateRidingAnimation(double speed, double steerInput, double dt) {
        if (speed < -5.0) {
            setAnimationState(AnimationState.BRAKING);
        } else if (steerInput < -0.1 && Math.abs(speed) > 10.0) {
            setAnimationState(AnimationState.TURNING_LEFT);
        } else if (steerInput > 0.1 && Math.abs(speed) > 10.0) {
            setAnimationState(AnimationState.TURNING_RIGHT);
        } else if (Math.abs(speed) > 10.0) {
            setAnimationState(AnimationState.DRIVING_STRAIGHT);
        } else {
            setAnimationState(AnimationState.IDLE);
        }

        double targetLean = steerInput * 0.16;
        leanAngleRadians += (targetLean - leanAngleRadians) * Math.min(1.0, dt * 10.0);

        update(dt);
    }

    @Override
    public void render(Graphics2D g2d) {
        if (!ridingScooter || !isActive()) {
            return;
        }

        AffineTransform originalTransform = g2d.getTransform();
        g2d.translate(screenRenderX, screenRenderY);
        g2d.scale(renderScale, renderScale);
        g2d.rotate(leanAngleRadians, 0, -20);

        BufferedImage sprite = getCurrentSprite();
        if (sprite != null) {
            int drawW = 144;
            int drawH = 168;
            g2d.drawImage(sprite, -drawW / 2, -drawH, drawW, drawH, null);
        } else {
            drawPixelArtFallback(g2d);
        }

        g2d.setTransform(originalTransform);
    }

    private BufferedImage getCurrentSprite() {
        BufferedImage[] frames = spriteFrames.get(animationState);
        if (frames == null || frames.length == 0) {
            return null;
        }
        return frames[animationFrame % frames.length];
    }


    private void drawPixelArtFallback(Graphics2D g2d) {
        int bobY = (animationFrame % 2 == 1) ? -2 : 0;

        Color outline = new Color(43, 33, 30);
        Color tanFur = new Color(200, 138, 85);
        Color furShade = new Color(158, 99, 55);
        Color creamFur = new Color(242, 222, 196);
        Color helmetBlue = new Color(77, 166, 255);
        Color helmetHighlight = new Color(166, 216, 255);
        Color strapDark = new Color(59, 56, 66);

        g2d.setStroke(new BasicStroke(2f));


        g2d.setColor(tanFur);
        g2d.fillRoundRect(-22, -88 + bobY, 44, 34, 14, 14);
        g2d.setColor(furShade);
        g2d.fillRect(-18, -64 + bobY, 36, 8);
        g2d.setColor(outline);
        g2d.drawRoundRect(-22, -88 + bobY, 44, 34, 14, 14);


        g2d.setColor(new Color(120, 68, 42));
        g2d.fillRect(-16, -90 + bobY, 32, 5);


        g2d.setColor(creamFur);
        g2d.fillRoundRect(-30, -82 + bobY, 12, 12, 6, 6);
        g2d.fillRoundRect(18, -82 + bobY, 12, 12, 6, 6);
        g2d.setColor(outline);
        g2d.drawRoundRect(-30, -82 + bobY, 12, 12, 6, 6);
        g2d.drawRoundRect(18, -82 + bobY, 12, 12, 6, 6);


        int headOffsetX = switch (animationState) {
            case TURNING_LEFT -> -4;
            case TURNING_RIGHT -> 4;
            default -> 0;
        };


        g2d.setColor(furShade);
        g2d.fillOval(-26 + headOffsetX, -110 + bobY, 10, 12);
        g2d.fillOval(16 + headOffsetX, -110 + bobY, 10, 12);
        g2d.setColor(outline);
        g2d.drawOval(-26 + headOffsetX, -110 + bobY, 10, 12);
        g2d.drawOval(16 + headOffsetX, -110 + bobY, 10, 12);

        g2d.setColor(tanFur);
        g2d.fillRoundRect(-22 + headOffsetX, -116 + bobY, 44, 28, 14, 14);
        g2d.setColor(creamFur);
        g2d.fillRoundRect(-16 + headOffsetX, -102 + bobY, 32, 13, 8, 8);
        g2d.setColor(outline);
        g2d.drawRoundRect(-22 + headOffsetX, -116 + bobY, 44, 28, 14, 14);

        g2d.setColor(strapDark);
        g2d.fillRect(-15 + headOffsetX, -98 + bobY, 4, 10);
        g2d.fillRect(11 + headOffsetX, -98 + bobY, 4, 10);

        g2d.setColor(helmetBlue);
        g2d.fillArc(-23 + headOffsetX, -128 + bobY, 46, 34, 0, 180);

        g2d.setColor(Color.WHITE);
        g2d.fillRect(-3 + headOffsetX, -127 + bobY, 6, 16);

        g2d.setColor(helmetHighlight);
        g2d.fillOval(-15 + headOffsetX, -123 + bobY, 8, 5);
  
        g2d.setColor(outline);
        g2d.drawArc(-23 + headOffsetX, -128 + bobY, 46, 34, 0, 180);
        g2d.drawLine(-23 + headOffsetX, -111 + bobY, 23 + headOffsetX, -111 + bobY);
    }

    public void setAnimationState(AnimationState newState) {
        if (this.animationState != newState) {
            this.animationState = newState;
            this.animationFrame = 0;
            this.animationTimer = 0.0;
        }
    }

    public AnimationState getAnimationState() {
        return animationState;
    }

    public boolean isRidingScooter() {
        return ridingScooter;
    }

    public void setRidingScooter(boolean ridingScooter) {
        this.ridingScooter = ridingScooter;
    }

    public int getCoins() {
        return coins;
    }

    public void addCoins(int amount) {
        if (amount > 0) {
            this.coins += amount;
        }
    }

    public void setScreenRenderPosition(int screenX, int screenY, double scale) {
        this.screenRenderX = screenX;
        this.screenRenderY = screenY;
        this.renderScale = scale;
    }
}