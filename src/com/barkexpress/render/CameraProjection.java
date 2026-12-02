package com.barkexpress.render;

import java.awt.Point;

public class CameraProjection {
    private final int screenWidth;
    private final int screenHeight;
    private final double camX;
    private final double camY;
    private final double camHeading;
    private final double horizonY;
    private final double focalLength = 420.0;
    private final double cameraHeight = 96.0;

    public CameraProjection(int screenWidth, int screenHeight, double camX, double camY, double camHeading) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.camX = camX;
        this.camY = camY;
        this.camHeading = camHeading;
        this.horizonY = screenHeight * 0.34;
    }

    public int getScreenWidth() { return screenWidth; }
    public int getScreenHeight() { return screenHeight; }
    public double getHorizonY() { return horizonY; }

    public double getForwardDepth(double worldX, double worldY) {
        double dx = worldX - camX;
        double dy = worldY - camY;
        return dx * Math.cos(camHeading) + dy * Math.sin(camHeading);
    }

    public double getLateralOffset(double worldX, double worldY) {
        double dx = worldX - camX;
        double dy = worldY - camY;
        return -dx * Math.sin(camHeading) + dy * Math.cos(camHeading);
    }

    public double getScaleAt(double worldX, double worldY) {
        double forward = getForwardDepth(worldX, worldY);
        if (forward <= 22.0 || forward > 1650.0) return -1.0;
        return focalLength / forward;
    }

    public Point worldToScreen(double worldX, double worldY) {
        return worldToScreen(worldX, worldY, 0.0);
    }

    public Point worldToScreen(double worldX, double worldY, double worldZ) {
        double dx = worldX - camX;
        double dy = worldY - camY;
        double cos = Math.cos(camHeading);
        double sin = Math.sin(camHeading);

        double forward = dx * cos + dy * sin;
        double right = -dx * sin + dy * cos;

        if (forward <= 22.0 || forward > 1650.0) return null;

        double scale = focalLength / forward;
        int sx = (int) (screenWidth / 2.0 + right * scale * 1.45);
        int sy = (int) (horizonY + (cameraHeight - worldZ) * scale);
        return new Point(sx, sy);
    }
}