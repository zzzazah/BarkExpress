package com.barkexpress.entities;

public abstract class WorldObject extends GameObject {
    private String label;
    private double elevationHeight;

    protected WorldObject(String id, String label, double x, double y, double width, double height, double elevationHeight, boolean solid) {
        super(id, x, y, width, height, solid);
        this.label = label;
        this.elevationHeight = Math.max(0.0, elevationHeight);
    }

    @Override
    public void update(double dt) {
        
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public double getElevationHeight() {
        return elevationHeight;
    }
}