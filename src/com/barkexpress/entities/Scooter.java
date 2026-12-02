package com.barkexpress.entities;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import com.barkexpress.assets.SpriteManager;
import com.barkexpress.render.CameraProjection;

public class Scooter extends Vehicle {
    private static class ExhaustPuff {
        double offsetX, offsetY, size, alpha, life;
        ExhaustPuff(double ox, double oy) {
            this.offsetX = ox;
            this.offsetY = oy;
            this.size = 10.0;
            this.alpha = 0.85;
            this.life = 0.55;
        }
    }

    private double steerTilt;
    private double animTimer;
    private int animFrame;
    private boolean braking;
    private boolean drifting;
    private double driftAngleOffset;
    private double exhaustTimer;
    private Color helmetColor = new Color(77, 166, 255);
    private final List<ExhaustPuff> puffs = new ArrayList<>();

    public Scooter(double x, double y) {
        super(x, y, 28, 34, 310.0, 290.0, 2.65);
        this.steerTilt = 0.0;
        this.animTimer = 0.0;
        this.animFrame = 1;
    }

    public double getSteerTilt() { return steerTilt; }
    public void setSteerTilt(double steerTilt) {
        this.steerTilt = Math.max(-1.0, Math.min(1.0, steerTilt));
    }

    public boolean isBraking() { return braking; }
    public void setBraking(boolean braking) { this.braking = braking; }

    public boolean isDrifting() { return drifting; }
    public void setDrifting(boolean drifting) { this.drifting = drifting; }

    public Color getHelmetColor() { return helmetColor; }
    public void setHelmetColor(Color helmetColor) {
        if (helmetColor != null) this.helmetColor = helmetColor;
    }

    public void applyBrake(double dt) {
        double brakeForce = 560.0 * dt;
        if (Math.abs(getSpeed()) <= brakeForce) {
            setSpeed(0.0);
        } else if (getSpeed() > 0) {
            setSpeed(getSpeed() - brakeForce);
        } else {
            setSpeed(getSpeed() + brakeForce);
        }
    }

    @Override
    public void steer(double direction, double dt) {
        double speedRatio = Math.min(1.0, Math.abs(getSpeed()) / 95.0);
        if (speedRatio > 0.05) {
            double reverseFactor = getSpeed() >= 0 ? 1.0 : -1.0;
            double driftMultiplier = (drifting && Math.abs(getSpeed()) > 140.0) ? 1.55 : 1.0;
            setHeading(getHeading() + direction * 2.65 * speedRatio * driftMultiplier * reverseFactor * dt);
        }
    }

    @Override
    public void update(double dt) {
        // Drift slip angle
        double targetSlip = (drifting && Math.abs(getSpeed()) > 140.0) ? steerTilt * 0.34 : 0.0;
        driftAngleOffset += (targetSlip - driftAngleOffset) * Math.min(1.0, dt * 10.0);

        double moveAngle = getHeading() - driftAngleOffset * 0.45;
        setX(getX() + Math.cos(moveAngle) * getSpeed() * dt);
        setY(getY() + Math.sin(moveAngle) * getSpeed() * dt);

        animTimer += dt * (Math.abs(getSpeed()) > 15 ? 12.0 : 3.0);
        if (animTimer >= 1.0) {
            animTimer = 0.0;
            animFrame = (animFrame == 1) ? 2 : 1;
        }

        // Spawn exhaust puffs from tailpipe
        exhaustTimer += dt;
        double spawnRate = Math.abs(getSpeed()) > 20 ? 0.06 : 0.22;
        if (exhaustTimer >= spawnRate) {
            exhaustTimer = 0.0;
            puffs.add(new ExhaustPuff(20 + (Math.random() - 0.5) * 8, 0));
        }

        Iterator<ExhaustPuff> it = puffs.iterator();
        while (it.hasNext()) {
            ExhaustPuff p = it.next();
            p.life -= dt;
            p.offsetY += 38.0 * dt;
            p.offsetX += 14.0 * dt;
            p.size += 26.0 * dt;
            p.alpha = Math.max(0.0, p.life / 0.55);
            if (p.life <= 0) it.remove();
        }
    }

    @Override
    public void render(Graphics2D g2d, CameraProjection projection) {
        String dir = steerTilt < -0.2 ? "left" : (steerTilt > 0.2 ? "right" : "straight");
        BufferedImage sprite = SpriteManager.getSprite("bulldog_" + dir + "_" + animFrame);

        int w = 186;
        int h = 216;
        int screenOffsetX = (int) (steerTilt * 26 + driftAngleOffset * 40);
        int bounceY = (Math.abs(getSpeed()) > 40 && animFrame == 2) ? -3 : 0;
        int drawX = projection.getScreenWidth() / 2 - w / 2 + screenOffsetX;
        int drawY = projection.getScreenHeight() - h - 22 + bounceY;

        // Drift tire marks when drifting at high speed
        if (drifting && Math.abs(getSpeed()) > 140.0) {
            g2d.setColor(new Color(30, 30, 34, 150));
            g2d.fillRoundRect(drawX + w / 2 - 14, drawY + h - 18, 28, 24, 8, 8);
        }

        // Exhaust smoke puffs
        for (ExhaustPuff p : puffs) {
            int alpha = (int) (p.alpha * 180);
            g2d.setColor(new Color(235, 238, 242, alpha));
            int px = (int) (drawX + w / 2 + p.offsetX - p.size / 2);
            int py = (int) (drawY + h - 24 + p.offsetY - p.size / 2);
            g2d.fillOval(px, py, (int) p.size, (int) p.size);
        }

        // Bulldog + Scooter sprite
        g2d.drawImage(sprite, drawX, drawY, w, h, null);

        // Brake light flare when SPACE is pressed
        if (braking) {
            g2d.setColor(new Color(255, 55, 45, 200));
            g2d.fillOval(drawX + w / 2 - 14, drawY + h - 78, 28, 16);
        }
    }
}