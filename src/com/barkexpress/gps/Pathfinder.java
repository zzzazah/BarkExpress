package com.barkexpress.gps;

import java.util.List;

public interface Pathfinder {
    List<RoadNode> findShortestPath(RoadNode start, RoadNode goal);
}