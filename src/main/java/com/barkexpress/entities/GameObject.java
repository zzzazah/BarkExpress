package com.barkexpress.entities;

import java.awt.geom.Rectangle2D;

public abstract class GameObject implements Updatable, Renderable {
    private String id;
    private double x;
    private double y;
    private double width;
    private double height;
    private boolean solid;
    private boolean active;

    protected GameObject(String id, double x, double y, double width, double height, boolean solid) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.width = Math.max(1.0, width);
        this.height = Math.max(1.0, height);
        this.solid = solid;
        this.active = true;
    }

    public Rectangle2D.Double getBounds() {
        return new Rectangle2D.Double(x - width / 2.0, y - height / 2.0, width, height);
    }

    public boolean intersects(GameObject other) {
        if (other == null || !this.active || !other.active) {
            return false;
        }
        return this.getBounds().intersects(other.getBounds());
    }

    public double distanceTo(GameObject other) {
        if (other == null) {
            return Double.MAX_VALUE;
        }
        return Math.hypot(other.x - this.x, other.y - this.y);
    }

    public String getId() {
        return id;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public boolean isSolid() {
        return solid;
    }

    public void setSolid(boolean solid) {
        this.solid = solid;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}