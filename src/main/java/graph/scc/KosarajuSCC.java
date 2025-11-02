package graph.scc;

import graph.common.Graph;
import graph.common.Metrics;
import java.util.*;

/**
 * Kosaraju's algorithm for finding Strongly Connected Components.
 * Simple two-pass DFS approach:
 * 1. First DFS on original graph to get finish order
 * 2. Second DFS on transposed graph in reverse finish order
 *
 * Time complexity: O(V + E)
 *
 */
public class KosarajuSCC {
    private final Graph graph;
    private final Metrics metrics;

    private boolean[] visited;
    private Stack<Integer> finishStack; // stores vertices by finish time
    private List<List<Integer>> sccs;   // list of all SCCs found

    /**
     * Constructor
     * @param graph input directed graph
     */
    public KosarajuSCC(Graph graph) {
        this.graph = graph;
        this.metrics = new Metrics("Kosaraju SCC");
        this.sccs = new ArrayList<>();
    }

    /**
     * Find all strongly connected components using Kosaraju's algorithm
     * @return list of SCCs (each SCC is a list of vertices)
     */
    public List<List<Integer>> findSCCs() {
        int n = graph.getVertexCount();
        visited = new boolean[n];
        finishStack = new Stack<>();

        metrics.startTimer();

        // Step 1: First DFS to fill finish stack
        // Visit vertices in any order and record finish times
        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                firstDFS(i);
            }
        }

        // Step 2: Get transposed (reversed) graph
        Graph transposed = graph.getReverse();

        // Step 3: Second DFS on transposed graph in reverse finish order
        Arrays.fill(visited, false); // reset visited array

        while (!finishStack.isEmpty()) {
            int v = finishStack.pop();
            if (!visited[v]) {
                // Each DFS from here finds one SCC
                List<Integer> scc = new ArrayList<>();
                secondDFS(transposed, v, scc);
                sccs.add(scc);
            }
        }

        metrics.stopTimer();

        return sccs;
    }

    /**
     * First DFS: traverse graph and record finish times in stack
     * Vertices are pushed to stack when DFS completes for them
     */
    private void firstDFS(int u) {
        visited[u] = true;
        metrics.incrementOperation(); // count vertex visit

        // Visit all neighbors
        for (Graph.Edge edge : graph.getNeighbors(u)) {
            int v = edge.to;
            metrics.incrementOperation(); // count edge traversal

            if (!visited[v]) {
                firstDFS(v);
            }
        }

        // Push to stack when all descendants are processed
        finishStack.push(u);
    }

    /**
     * Second DFS: traverse transposed graph and collect SCC members
     * Each call finds exactly one SCC
     */
    private void secondDFS(Graph transposed, int u, List<Integer> scc) {
        visited[u] = true;
        scc.add(u); // add vertex to current SCC
        metrics.incrementOperation(); // count vertex visit

        // Visit all neighbors in transposed graph
        for (Graph.Edge edge : transposed.getNeighbors(u)) {
            int v = edge.to;
            metrics.incrementOperation(); // count edge traversal

            if (!visited[v]) {
                secondDFS(transposed, v, scc);
            }
        }
    }

    /**
     * Get metrics for performance analysis
     */
    public Metrics getMetrics() {
        return metrics;
    }

    /**
     * Get number of SCCs found
     */
    public int getSccCount() {
        return sccs.size();
    }

    /**
     * Get sizes of all SCCs
     */
    public List<Integer> getSccSizes() {
        List<Integer> sizes = new ArrayList<>();
        for (List<Integer> scc : sccs) {
            sizes.add(scc.size());
        }
        return sizes;
    }
}