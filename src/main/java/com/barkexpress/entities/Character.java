package com.barkexpress.entities;

public abstract class Character extends GameObject {
    private String name;
    private double moveSpeed;
    private double facingRadians;

    protected Character(String id, String name, double x, double y, double width, double height, double moveSpeed) {
        super(id, x, y, width, height, true);
        this.name = name;
        this.moveSpeed = Math.max(0.0, moveSpeed);
        this.facingRadians = 0.0;
    }

    public void moveBy(double dx, double dy) {
        setPosition(getX() + dx, getY() + dy);
        if (dx != 0.0 || dy != 0.0) {
            this.facingRadians = Math.atan2(dy, dx);
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getMoveSpeed() {
        return moveSpeed;
    }

    public void setMoveSpeed(double moveSpeed) {
        this.moveSpeed = Math.max(0.0, moveSpeed);
    }

    public double getFacingRadians() {
        return facingRadians;
    }

    public void setFacingRadians(double facingRadians) {
        this.facingRadians = facingRadians;
    }
}