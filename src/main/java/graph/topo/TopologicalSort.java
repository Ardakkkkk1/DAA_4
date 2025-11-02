package graph.topo;

import graph.common.Graph;
import graph.common.Metrics;
import java.util.*;

/**
 * Topological sorting using DFS.
 * Works only on DAGs (Directed Acyclic Graphs).
 */
public class TopologicalSort {
    private final Graph graph;
    private final Metrics metrics;
    private boolean[] visited;
    private Stack<Integer> stack;

    /**
     * Constructor
     * @param graph input DAG
     */
    public TopologicalSort(Graph graph) {
        this.graph = graph;
        this.metrics = new Metrics("Topological Sort");
    }

    /**
     * Compute topological order using DFS
     * @return list of vertices in topological order
     */
    public List<Integer> sort() {
        int n = graph.getVertexCount();
        visited = new boolean[n];
        stack = new Stack<>();

        metrics.startTimer();

        // Visit all unvisited vertices
        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                dfs(i);
            }
        }

        metrics.stopTimer();

        // Convert stack to list (reverse post-order)
        List<Integer> topoOrder = new ArrayList<>();
        while (!stack.isEmpty()) {
            topoOrder.add(stack.pop());
            metrics.incrementOperation(); // count pop
        }

        return topoOrder;
    }

    /**
     * DFS helper for topological sort
     */
    private void dfs(int u) {
        visited[u] = true;
        metrics.incrementOperation(); // count visit

        // Visit all neighbors
        for (Graph.Edge edge : graph.getNeighbors(u)) {
            int v = edge.to;
            if (!visited[v]) {
                dfs(v);
            }
        }

        // Push to stack after visiting all descendants
        stack.push(u);
        metrics.incrementOperation(); // count push
    }

    /**
     * Get metrics
     */
    public Metrics getMetrics() {
        return metrics;
    }
}