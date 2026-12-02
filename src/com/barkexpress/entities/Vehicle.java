package com.barkexpress.entities;

public abstract class Vehicle extends GameObject {
    private double speed;
    private double maxSpeed;
    private double acceleration;
    private double turnRate;
    private double heading;

    public Vehicle(double x, double y, double width, double height, double maxSpeed, double acceleration, double turnRate) {
        super(x, y, width, height, true);
        this.speed = 0.0;
        this.maxSpeed = Math.max(10.0, maxSpeed);
        this.acceleration = Math.max(10.0, acceleration);
        this.turnRate = Math.max(0.5, turnRate);
        this.heading = -Math.PI / 2.0;
    }

    public double getSpeed() { return speed; }

    public void setSpeed(double speed) {
        double minReverse = -maxSpeed * 0.4;
        this.speed = Math.max(minReverse, Math.min(maxSpeed, speed));
    }

    public double getMaxSpeed() { return maxSpeed; }
    public double getHeading() { return heading; }

    public void setHeading(double heading) {
        while (heading > Math.PI) heading -= 2.0 * Math.PI;
        while (heading < -Math.PI) heading += 2.0 * Math.PI;
        this.heading = heading;
    }

    public void accelerate(double throttle, double dt) {
        setSpeed(speed + throttle * acceleration * dt);
    }

    public void steer(double direction, double dt) {
        if (Math.abs(speed) > 2.0) {
            double reverseFactor = speed >= 0 ? 1.0 : -1.0;
            setHeading(heading + direction * turnRate * reverseFactor * dt);
        }
    }

    public void applyFriction(double dt) {
        double drag = acceleration * 0.65 * dt;
        if (Math.abs(speed) <= drag) {
            speed = 0.0;
        } else if (speed > 0) {
            speed -= drag;
        } else {
            speed += drag;
        }
    }
}