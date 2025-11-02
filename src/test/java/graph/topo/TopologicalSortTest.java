package graph.topo;

import graph.common.Graph;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Topological Sort
 */
public class TopologicalSortTest {

    @Test
    public void testSimpleDAG() {
        // Graph: 0 -> 1 -> 2
        Graph g = new Graph(3, true);
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);

        TopologicalSort topo = new TopologicalSort(g);
        List<Integer> order = topo.sort();

        assertEquals(3, order.size(), "Should have 3 vertices");
        assertTrue(order.indexOf(0) < order.indexOf(1), "0 should come before 1");
        assertTrue(order.indexOf(1) < order.indexOf(2), "1 should come before 2");
    }

    @Test
    public void testComplexDAG() {
        // Graph: 0 -> 1, 0 -> 2, 1 -> 3, 2 -> 3
        Graph g = new Graph(4, true);
        g.addEdge(0, 1, 1);
        g.addEdge(0, 2, 1);
        g.addEdge(1, 3, 1);
        g.addEdge(2, 3, 1);

        TopologicalSort topo = new TopologicalSort(g);
        List<Integer> order = topo.sort();

        assertEquals(4, order.size(), "Should have 4 vertices");
        assertTrue(order.indexOf(0) < order.indexOf(1), "0 should come before 1");
        assertTrue(order.indexOf(0) < order.indexOf(2), "0 should come before 2");
        assertTrue(order.indexOf(1) < order.indexOf(3), "1 should come before 3");
        assertTrue(order.indexOf(2) < order.indexOf(3), "2 should come before 3");
    }

    @Test
    public void testSingleVertex() {
        Graph g = new Graph(1, true);

        TopologicalSort topo = new TopologicalSort(g);
        List<Integer> order = topo.sort();

        assertEquals(1, order.size(), "Should have 1 vertex");
        assertEquals(0, order.get(0), "Should be vertex 0");
    }

    @Test
    public void testDisconnectedDAG() {
        // Two separate chains: 0 -> 1 and 2 -> 3
        Graph g = new Graph(4, true);
        g.addEdge(0, 1, 1);
        g.addEdge(2, 3, 1);

        TopologicalSort topo = new TopologicalSort(g);
        List<Integer> order = topo.sort();

        assertEquals(4, order.size(), "Should have 4 vertices");
        assertTrue(order.indexOf(0) < order.indexOf(1), "0 should come before 1");
        assertTrue(order.indexOf(2) < order.indexOf(3), "2 should come before 3");
    }
}