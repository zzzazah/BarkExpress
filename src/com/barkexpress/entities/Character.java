package com.barkexpress.entities;

public abstract class Character extends GameObject {
    private String name;
    private double facingAngle;
    private double moveSpeed;

    public Character(String name, double x, double y, double width, double height, double moveSpeed) {
        super(x, y, width, height, true);
        setName(name);
        this.facingAngle = 0.0;
        this.moveSpeed = Math.max(0.0, moveSpeed);
    }

    public String getName() { return name; }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            this.name = "Barnaby";
        } else {
            this.name = name.trim();
        }
    }

    public double getFacingAngle() { return facingAngle; }

    public void setFacingAngle(double facingAngle) {
        this.facingAngle = normalizeAngle(facingAngle);
    }

    public double getMoveSpeed() { return moveSpeed; }
    public void setMoveSpeed(double moveSpeed) { this.moveSpeed = Math.max(0.0, moveSpeed); }

    protected double normalizeAngle(double angle) {
        while (angle > Math.PI) angle -= 2.0 * Math.PI;
        while (angle < -Math.PI) angle += 2.0 * Math.PI;
        return angle;
    }
}