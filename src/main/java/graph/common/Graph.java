package graph.common;

import java.util.*;

/**
 * Directed weighted graph representation using adjacency list.
 */
public class Graph {
    private final int n; // number of vertices
    private final List<List<Edge>> adj; // adjacency list
    private final boolean directed;

    /**
     * Edge class to store destination and weight
     */
    public static class Edge {
        public final int to;
        public final int weight;

        public Edge(int to, int weight) {
            this.to = to;
            this.weight = weight;
        }

        @Override
        public String toString() {
            return "(" + to + ", w=" + weight + ")";
        }
    }

    /**
     * Constructor
     * @param n number of vertices
     * @param directed whether graph is directed
     */
    public Graph(int n, boolean directed) {
        this.n = n;
        this.directed = directed;
        this.adj = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }
    }

    /**
     * Add edge to the graph
     * @param u source vertex
     * @param v destination vertex
     * @param weight edge weight
     */
    public void addEdge(int u, int v, int weight) {
        adj.get(u).add(new Edge(v, weight));
        if (!directed) {
            adj.get(v).add(new Edge(u, weight));
        }
    }

    /**
     * Get neighbors of vertex u
     */
    public List<Edge> getNeighbors(int u) {
        return adj.get(u);
    }

    /**
     * Get number of vertices
     */
    public int getVertexCount() {
        return n;
    }

    /**
     * Check if graph is directed
     */
    public boolean isDirected() {
        return directed;
    }

    /**
     * Get reverse graph (transpose)
     */
    public Graph getReverse() {
        Graph reverse = new Graph(n, true);
        for (int u = 0; u < n; u++) {
            for (Edge e : adj.get(u)) {
                reverse.addEdge(e.to, u, e.weight);
            }
        }
        return reverse;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Graph (").append(directed ? "directed" : "undirected")
                .append(", ").append(n).append(" vertices):\n");
        for (int u = 0; u < n; u++) {
            sb.append(u).append(": ").append(adj.get(u)).append("\n");
        }
        return sb.toString();
    }
}