package com.barkexpress.gps;

import java.util.ArrayList;
import java.util.List;

public class RoadNode {
    private final String id;
    private final String streetName;
    private final double x;
    private final double y;
    private final List<RoadNode> neighbors = new ArrayList<>();

    public RoadNode(String id, String streetName, double x, double y) {
        this.id = id;
        this.streetName = streetName;
        this.x = x;
        this.y = y;
    }

    public String getId() { return id; }
    public String getStreetName() { return streetName; }
    public double getX() { return x; }
    public double getY() { return y; }
    public List<RoadNode> getNeighbors() { return neighbors; }

    public void connect(RoadNode other) {
        if (!neighbors.contains(other)) neighbors.add(other);
        if (!other.neighbors.contains(this)) other.neighbors.add(this);
    }

    public double distanceTo(RoadNode other) {
        return Math.hypot(this.x - other.x, this.y - other.y);
    }
}