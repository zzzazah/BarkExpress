package com.barkexpress.entities;

public abstract class Vehicle extends GameObject {
    private double speed;
    private double maxForwardSpeed;
    private double maxReverseSpeed;
    private double accelerationRate;
    private double frictionRate;
    private double turnSpeedRadians;
    private double headingRadians;

    protected Vehicle(
            String id,
            double x,
            double y,
            double width,
            double height,
            double maxForwardSpeed,
            double maxReverseSpeed,
            double accelerationRate,
            double frictionRate,
            double turnSpeedRadians) {
        super(id, x, y, width, height, true);
        this.speed = 0.0;
        this.maxForwardSpeed = maxForwardSpeed;
        this.maxReverseSpeed = maxReverseSpeed;
        this.accelerationRate = accelerationRate;
        this.frictionRate = frictionRate;
        this.turnSpeedRadians = turnSpeedRadians;
        this.headingRadians = -Math.PI / 2.0; // Facing North by default
    }

    public void accelerateForward(double dt) {
        speed = Math.min(maxForwardSpeed, speed + accelerationRate * dt);
    }

    public void brakeOrReverse(double dt) {
        speed = Math.max(-maxReverseSpeed, speed - accelerationRate * 1.2 * dt);
    }

    public void steer(double direction, double dt) {
        // Steering scales with movement so the vehicle turns naturally while rolling
        if (Math.abs(speed) > 5.0) {
            double reverseSign = speed >= 0 ? 1.0 : -1.0;
            headingRadians += direction * turnSpeedRadians * reverseSign * dt;
        }
    }

    public void applyFriction(double dt) {
        if (speed > 0) {
            speed = Math.max(0.0, speed - frictionRate * dt);
        } else if (speed < 0) {
            speed = Math.min(0.0, speed + frictionRate * dt);
        }
    }

    @Override
    public void update(double dt) {
        double dx = Math.cos(headingRadians) * speed * dt;
        double dy = Math.sin(headingRadians) * speed * dt;
        setPosition(getX() + dx, getY() + dy);
    }

    public double getSpeed() {
        return speed;
    }

    public double getMaxForwardSpeed() {
        return maxForwardSpeed;
    }

    public double getHeadingRadians() {
        return headingRadians;
    }

    public void setHeadingRadians(double headingRadians) {
        this.headingRadians = headingRadians;
    }
}