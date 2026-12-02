package com.barkexpress.gps;

import java.util.*;

public class AStarPathfinder implements Pathfinder {
    @Override
    public List<RoadNode> findShortestPath(RoadNode start, RoadNode goal) {
        if (start == null || goal == null) return List.of();
        Map<RoadNode, RoadNode> cameFrom = new HashMap<>();
        Map<RoadNode, Double> gScore = new HashMap<>();
        PriorityQueue<RoadNode> open = new PriorityQueue<>(
            Comparator.comparingDouble(n -> gScore.getOrDefault(n, Double.MAX_VALUE) + n.distanceTo(goal))
        );

        gScore.put(start, 0.0);
        open.add(start);

        while (!open.isEmpty()) {
            RoadNode current = open.poll();
            if (current.equals(goal)) {
                List<RoadNode> path = new ArrayList<>();
                for (RoadNode curr = goal; curr != null; curr = cameFrom.get(curr)) {
                    path.add(curr);
                }
                Collections.reverse(path);
                return path;
            }
            for (RoadNode neighbor : current.getNeighbors()) {
                double tentative = gScore.getOrDefault(current, Double.MAX_VALUE) + current.distanceTo(neighbor);
                if (tentative < gScore.getOrDefault(neighbor, Double.MAX_VALUE)) {
                    cameFrom.put(neighbor, current);
                    gScore.put(neighbor, tentative);
                    open.remove(neighbor);
                    open.add(neighbor);
                }
            }
        }
        return List.of(start, goal);
    }
}