package graph.dagsp;

import graph.common.Graph;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DAG Shortest Path algorithms
 */
public class DAGShortestPathTest {

    @Test
    public void testShortestPath() {
        // Graph: 0 --(3)--> 1 --(2)--> 2
        Graph g = new Graph(3, true);
        g.addEdge(0, 1, 3);
        g.addEdge(1, 2, 2);

        DAGShortestPath sp = new DAGShortestPath(g);
        DAGShortestPath.PathResult result = sp.shortestPaths(0);

        assertEquals(0, result.distances[0], "Distance to source should be 0");
        assertEquals(3, result.distances[1], "Distance to vertex 1 should be 3");
        assertEquals(5, result.distances[2], "Distance to vertex 2 should be 5");
    }

    @Test
    public void testLongestPath() {
        // Graph: 0 --(3)--> 1 --(2)--> 2
        Graph g = new Graph(3, true);
        g.addEdge(0, 1, 3);
        g.addEdge(1, 2, 2);

        DAGShortestPath sp = new DAGShortestPath(g);
        DAGShortestPath.PathResult result = sp.longestPaths(0);

        assertEquals(0, result.distances[0], "Distance to source should be 0");
        assertEquals(3, result.distances[1], "Distance to vertex 1 should be 3");
        assertEquals(5, result.distances[2], "Critical path length should be 5");
    }

    @Test
    public void testMultiplePaths() {
        // Graph with multiple paths: 0 -> 1 -> 3, 0 -> 2 -> 3
        Graph g = new Graph(4, true);
        g.addEdge(0, 1, 2);
        g.addEdge(0, 2, 5);
        g.addEdge(1, 3, 3);
        g.addEdge(2, 3, 1);

        DAGShortestPath sp = new DAGShortestPath(g);
        DAGShortestPath.PathResult shortestResult = sp.shortestPaths(0);

        assertEquals(5, shortestResult.distances[3], "Shortest path to 3 should be 5");

        DAGShortestPath.PathResult longestResult = sp.longestPaths(0);
        assertEquals(6, longestResult.distances[3], "Longest path to 3 should be 6");
    }

    @Test
    public void testPathReconstruction() {
        // Graph: 0 -> 1 -> 2
        Graph g = new Graph(3, true);
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);

        DAGShortestPath sp = new DAGShortestPath(g);
        DAGShortestPath.PathResult result = sp.shortestPaths(0);

        List<Integer> path = DAGShortestPath.reconstructPath(result.predecessors, 2);

        assertEquals(3, path.size(), "Path should have 3 vertices");
        assertEquals(Arrays.asList(0, 1, 2), path, "Path should be [0, 1, 2]");
    }

    @Test
    public void testUnreachableVertex() {
        // Graph: 0 -> 1, 2 (disconnected)
        Graph g = new Graph(3, true);
        g.addEdge(0, 1, 1);

        DAGShortestPath sp = new DAGShortestPath(g);
        DAGShortestPath.PathResult result = sp.shortestPaths(0);

        assertEquals(Integer.MAX_VALUE, result.distances[2], "Unreachable vertex should have MAX distance");
    }
}