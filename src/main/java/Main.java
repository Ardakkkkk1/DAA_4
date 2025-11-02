import graph.common.*;
import graph.scc.*;
import graph.topo.*;
import graph.dagsp.*;
import java.util.*;

/**
 * Main class to run all graph algorithms on test datasets.
 */
public class Main {

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java Main <path-to-json-file>");
            System.out.println("Example: java Main data/small_dag_1.json");
            return;
        }

        String filename = args[0];

        try {
            System.out.println("=== Processing: " + filename + " ===\n");

            // Load graph
            GraphLoader.GraphData data = GraphLoader.loadFromFile(filename);
            Graph graph = data.graph;

            System.out.println("Graph loaded: " + graph.getVertexCount() + " vertices");
            System.out.println("Weight model: " + data.weightModel);
            System.out.println();

            // Step 1: Find Strongly Connected Components
            System.out.println("--- Step 1: Finding SCCs (Kosaraju) ---");
            KosarajuSCC sccFinder = new KosarajuSCC(graph);
            List<List<Integer>> sccs = sccFinder.findSCCs();

            System.out.println("Number of SCCs: " + sccs.size());
            for (int i = 0; i < sccs.size(); i++) {
                System.out.println("  SCC " + i + ": " + sccs.get(i));
            }
            System.out.println("SCC sizes: " + sccFinder.getSccSizes());
            System.out.println(sccFinder.getMetrics());
            System.out.println();

            // Step 2: Build Condensation Graph
            System.out.println("--- Step 2: Building Condensation Graph ---");
            CondensationGraph condensation = new CondensationGraph(graph, sccs);
            Graph condGraph = condensation.getCondensation();

            System.out.println("Condensation graph: " + condGraph.getVertexCount() + " vertices (SCCs)");
            System.out.println();

            // Step 3: Topological Sort of Condensation
            System.out.println("--- Step 3: Topological Sort ---");
            TopologicalSort topoSort = new TopologicalSort(condGraph);
            List<Integer> topoOrder = topoSort.sort();

            System.out.println("Topological order of SCCs: " + topoOrder);
            System.out.println(topoSort.getMetrics());
            System.out.println();

            // Step 4: Shortest and Longest Paths in DAG
            if (data.source >= 0 && condGraph.getVertexCount() > 1) {
                System.out.println("--- Step 4: DAG Shortest/Longest Paths ---");

                // Map original source to SCC
                int sourceScc = condensation.getSccIndex(data.source);
                System.out.println("Source vertex: " + data.source + " (in SCC " + sourceScc + ")");

                DAGShortestPath dagSP = new DAGShortestPath(condGraph);

                // Shortest paths
                DAGShortestPath.PathResult shortestResult = dagSP.shortestPaths(sourceScc);
                System.out.println("\nShortest distances from SCC " + sourceScc + ":");
                for (int i = 0; i < condGraph.getVertexCount(); i++) {
                    if (shortestResult.distances[i] != Integer.MAX_VALUE) {
                        System.out.println("  To SCC " + i + ": " + shortestResult.distances[i]);
                    }
                }

                // Longest paths (Critical Path)
                DAGShortestPath.PathResult longestResult = dagSP.longestPaths(sourceScc);
                System.out.println("\nLongest distances (Critical Path) from SCC " + sourceScc + ":");
                int maxDist = Integer.MIN_VALUE;
                int maxVertex = -1;
                for (int i = 0; i < condGraph.getVertexCount(); i++) {
                    if (longestResult.distances[i] != Integer.MIN_VALUE) {
                        System.out.println("  To SCC " + i + ": " + longestResult.distances[i]);
                        if (longestResult.distances[i] > maxDist) {
                            maxDist = longestResult.distances[i];
                            maxVertex = i;
                        }
                    }
                }

                if (maxVertex != -1) {
                    System.out.println("\nCritical path length: " + maxDist);
                    List<Integer> criticalPath = DAGShortestPath.reconstructPath(
                            longestResult.predecessors, maxVertex);
                    System.out.println("Critical path: " + criticalPath);
                }

                System.out.println("\n" + dagSP.getMetrics());
            } else {
                System.out.println("--- Step 4: Skipped (no source or single SCC) ---");
            }

            System.out.println("\n=== Processing Complete ===");

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}