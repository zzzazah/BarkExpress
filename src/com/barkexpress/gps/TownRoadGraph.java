package com.barkexpress.gps;

import java.util.ArrayList;
import java.util.List;

public class TownRoadGraph {
    private final List<RoadNode> nodes = new ArrayList<>();

    public TownRoadGraph() {
        RoadNode n00 = new RoadNode("N00", "North Oak Ave", 300, 300);
        RoadNode n10 = new RoadNode("N10", "North Main St", 900, 300);
        RoadNode n20 = new RoadNode("N20", "North Pine Blvd", 1500, 300);

        RoadNode n01 = new RoadNode("N01", "West Market St", 300, 900);
        RoadNode n11 = new RoadNode("N11", "Town Plaza Center", 900, 900);
        RoadNode n21 = new RoadNode("N21", "East Park Ave", 1500, 900);

        RoadNode n02 = new RoadNode("N02", "South Harbor Rd", 300, 1500);
        RoadNode n12 = new RoadNode("N12", "South Main St", 900, 1500);
        RoadNode n22 = new RoadNode("N22", "South Meadow Ln", 1500, 1500);

        n00.connect(n10); n10.connect(n20);
        n01.connect(n11); n11.connect(n21);
        n02.connect(n12); n12.connect(n22);

        n00.connect(n01); n01.connect(n02);
        n10.connect(n11); n11.connect(n12);
        n20.connect(n21); n21.connect(n22);

        nodes.addAll(List.of(n00, n10, n20, n01, n11, n21, n02, n12, n22));
    }

    public List<RoadNode> getNodes() { return nodes; }

    public RoadNode findNearestNode(double x, double y) {
        RoadNode best = null;
        double bestDist = Double.MAX_VALUE;
        for (RoadNode n : nodes) {
            double d = Math.hypot(n.getX() - x, n.getY() - y);
            if (d < bestDist) {
                bestDist = d;
                best = n;
            }
        }
        return best;
    }
}