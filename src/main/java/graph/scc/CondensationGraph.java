package graph.scc;

import graph.common.Graph;
import java.util.*;

/**
 * Builds condensation graph (DAG of SCCs) from original graph and its SCCs.
 */
public class CondensationGraph {
    private final Graph originalGraph;
    private final List<List<Integer>> sccs;
    private Graph condensation;
    private int[] vertexToScc; // maps vertex to its SCC index

    /**
     * Constructor
     * @param originalGraph original directed graph
     * @param sccs list of strongly connected components
     */
    public CondensationGraph(Graph originalGraph, List<List<Integer>> sccs) {
        this.originalGraph = originalGraph;
        this.sccs = sccs;
        buildMapping();
        buildCondensation();
    }

    /**
     * Build mapping from vertex to SCC index
     */
    private void buildMapping() {
        vertexToScc = new int[originalGraph.getVertexCount()];
        for (int sccIdx = 0; sccIdx < sccs.size(); sccIdx++) {
            for (int vertex : sccs.get(sccIdx)) {
                vertexToScc[vertex] = sccIdx;
            }
        }
    }

    /**
     * Build condensation graph
     * Each SCC becomes a single vertex in the condensation
     * Edges between different SCCs are preserved
     */
    private void buildCondensation() {
        int numSccs = sccs.size();
        condensation = new Graph(numSccs, true);

        Set<String> addedEdges = new HashSet<>();

        // For each edge in original graph
        for (int u = 0; u < originalGraph.getVertexCount(); u++) {
            int sccU = vertexToScc[u];

            for (Graph.Edge edge : originalGraph.getNeighbors(u)) {
                int v = edge.to;
                int sccV = vertexToScc[v];

                // Add edge between different SCCs (avoid self-loops and duplicates)
                if (sccU != sccV) {
                    String edgeKey = sccU + "-" + sccV;
                    if (!addedEdges.contains(edgeKey)) {
                        condensation.addEdge(sccU, sccV, edge.weight);
                        addedEdges.add(edgeKey);
                    }
                }
            }
        }
    }

    /**
     * Get the condensation graph (DAG)
     */
    public Graph getCondensation() {
        return condensation;
    }

    /**
     * Get mapping from vertex to SCC index
     */
    public int[] getVertexToSccMapping() {
        return vertexToScc;
    }

    /**
     * Get SCC index for a given vertex
     */
    public int getSccIndex(int vertex) {
        return vertexToScc[vertex];
    }
}