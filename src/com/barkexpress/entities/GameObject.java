package com.barkexpress.entities;

import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import com.barkexpress.render.CameraProjection;

public abstract class GameObject {
    private double x;
    private double y;
    private double width;
    private double height;
    private boolean solid;

    public GameObject(double x, double y, double width, double height, boolean solid) {
        this.x = x;
        this.y = y;
        this.width = Math.max(1.0, width);
        this.height = Math.max(1.0, height);
        this.solid = solid;
    }

    public double getX() { return x; }
    public void setX(double x) { this.x = x; }
    public double getY() { return y; }
    public void setY(double y) { this.y = y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public boolean isSolid() { return solid; }
    public void setSolid(boolean solid) { this.solid = solid; }

    public Rectangle2D.Double getBounds() {
        return new Rectangle2D.Double(x - width / 2.0, y - height / 2.0, width, height);
    }

    public double distanceTo(GameObject other) {
        if (other == null) return Double.MAX_VALUE;
        return Math.hypot(this.x - other.x, this.y - other.y);
    }

    public double distanceTo(double targetX, double targetY) {
        return Math.hypot(this.x - targetX, this.y - targetY);
    }

    public abstract void update(double dt);
    public abstract void render(Graphics2D g2d, CameraProjection projection);
}