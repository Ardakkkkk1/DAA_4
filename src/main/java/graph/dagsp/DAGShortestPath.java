package graph.dagsp;

import graph.common.Graph;


import graph.common.Graph;
import graph.common.Metrics;
import graph.topo.TopologicalSort;
import java.util.*;

/**
 * Shortest and longest path algorithms for DAGs.
 * Uses topological ordering for efficient computation.
 */
public class DAGShortestPath {
    private final Graph graph;
    private final Metrics metrics;

    /**
     * Constructor
     * @param graph input DAG
     */
    public DAGShortestPath(Graph graph) {
        this.graph = graph;
        this.metrics = new Metrics("DAG Shortest Path");
    }

    /**
     * Compute single-source shortest paths
     * @param source source vertex
     * @return PathResult containing distances and predecessors
     */
    public PathResult shortestPaths(int source) {
        int n = graph.getVertexCount();
        int[] dist = new int[n];
        int[] pred = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(pred, -1);
        dist[source] = 0;

        // Get topological order
        TopologicalSort topoSort = new TopologicalSort(graph);
        List<Integer> topoOrder = topoSort.sort();

        metrics.startTimer();

        // Process vertices in topological order
        for (int u : topoOrder) {
            if (dist[u] != Integer.MAX_VALUE) {
                for (Graph.Edge edge : graph.getNeighbors(u)) {
                    int v = edge.to;
                    int newDist = dist[u] + edge.weight;
                    metrics.incrementOperation(); // count relaxation

                    if (newDist < dist[v]) {
                        dist[v] = newDist;
                        pred[v] = u;
                    }
                }
            }
        }

        metrics.stopTimer();

        return new PathResult(dist, pred);
    }

    /**
     * Compute longest paths (critical path)
     * Uses negation trick: longest path = -shortest path with negated weights
     * @param source source vertex
     * @return PathResult containing distances and predecessors
     */
    public PathResult longestPaths(int source) {
        int n = graph.getVertexCount();
        int[] dist = new int[n];
        int[] pred = new int[n];
        Arrays.fill(dist, Integer.MIN_VALUE);
        Arrays.fill(pred, -1);
        dist[source] = 0;

        // Get topological order
        TopologicalSort topoSort = new TopologicalSort(graph);
        List<Integer> topoOrder = topoSort.sort();

        metrics.startTimer();

        // Process vertices in topological order (maximize distance)
        for (int u : topoOrder) {
            if (dist[u] != Integer.MIN_VALUE) {
                for (Graph.Edge edge : graph.getNeighbors(u)) {
                    int v = edge.to;
                    int newDist = dist[u] + edge.weight;
                    metrics.incrementOperation(); // count relaxation

                    if (newDist > dist[v]) {
                        dist[v] = newDist;
                        pred[v] = u;
                    }
                }
            }
        }

        metrics.stopTimer();

        return new PathResult(dist, pred);
    }

    /**
     * Reconstruct path from source to target
     * @param pred predecessor array
     * @param target target vertex
     * @return list of vertices in path, or empty list if no path exists
     */
    public static List<Integer> reconstructPath(int[] pred, int target) {
        List<Integer> path = new ArrayList<>();
        int current = target;

        while (current != -1) {
            path.add(current);
            current = pred[current];
        }

        if (path.size() == 1 && pred[target] == -1 && target != 0) {
            return new ArrayList<>(); // No path exists
        }

        Collections.reverse(path);
        return path;
    }

    /**
     * Get metrics
     */
    public Metrics getMetrics() {
        return metrics;
    }

    /**
     * Container class for path results
     */
    public static class PathResult {
        public final int[] distances;
        public final int[] predecessors;

        public PathResult(int[] distances, int[] predecessors) {
            this.distances = distances;
            this.predecessors = predecessors;
        }
    }
}