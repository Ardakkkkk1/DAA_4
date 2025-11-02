package graph.scc;

import graph.common.Graph;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Kosaraju SCC algorithm
 */
public class KosarajuSCCTest {

    @Test
    public void testSimpleCycle() {
        // Graph: 0 -> 1 -> 2 -> 0 (one SCC with 3 vertices)
        Graph g = new Graph(3, true);
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);
        g.addEdge(2, 0, 1);

        KosarajuSCC scc = new KosarajuSCC(g);
        List<List<Integer>> sccs = scc.findSCCs();

        assertEquals(1, sccs.size(), "Should have 1 SCC");
        assertEquals(3, sccs.get(0).size(), "SCC should contain 3 vertices");
    }

    @Test
    public void testDAG() {
        // Graph: 0 -> 1 -> 2 (no cycles, each vertex is its own SCC)
        Graph g = new Graph(3, true);
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);

        KosarajuSCC scc = new KosarajuSCC(g);
        List<List<Integer>> sccs = scc.findSCCs();

        assertEquals(3, sccs.size(), "Should have 3 SCCs (no cycles)");
        for (List<Integer> component : sccs) {
            assertEquals(1, component.size(), "Each SCC should have 1 vertex");
        }
    }

    @Test
    public void testMultipleSCCs() {
        // Graph with 2 SCCs: {0,1,2} and {3,4}
        Graph g = new Graph(5, true);
        // First SCC: 0 <-> 1 <-> 2
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);
        g.addEdge(2, 0, 1);
        // Second SCC: 3 <-> 4
        g.addEdge(3, 4, 1);
        g.addEdge(4, 3, 1);
        // Connection between SCCs (not bidirectional)
        g.addEdge(2, 3, 1);

        KosarajuSCC scc = new KosarajuSCC(g);
        List<List<Integer>> sccs = scc.findSCCs();

        assertEquals(2, sccs.size(), "Should have 2 SCCs");
    }

    @Test
    public void testSingleVertex() {
        // Single vertex with no edges
        Graph g = new Graph(1, true);

        KosarajuSCC scc = new KosarajuSCC(g);
        List<List<Integer>> sccs = scc.findSCCs();

        assertEquals(1, sccs.size(), "Should have 1 SCC");
        assertEquals(1, sccs.get(0).size(), "SCC should contain 1 vertex");
        assertEquals(0, sccs.get(0).get(0), "Should be vertex 0");
    }

    @Test
    public void testDisconnectedGraph() {
        // Two separate vertices with no edges
        Graph g = new Graph(2, true);

        KosarajuSCC scc = new KosarajuSCC(g);
        List<List<Integer>> sccs = scc.findSCCs();

        assertEquals(2, sccs.size(), "Should have 2 SCCs (disconnected)");
    }

    @Test
    public void testComplexGraph() {
        // Graph from common textbook example
        // 0 -> 1 -> 2 -> 0 (SCC1)
        // 2 -> 3 -> 4 -> 3 (SCC2)
        Graph g = new Graph(5, true);
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);
        g.addEdge(2, 0, 1);
        g.addEdge(2, 3, 1);
        g.addEdge(3, 4, 1);
        g.addEdge(4, 3, 1);

        KosarajuSCC scc = new KosarajuSCC(g);
        List<List<Integer>> sccs = scc.findSCCs();

        assertEquals(2, sccs.size(), "Should have 2 SCCs");
    }
}