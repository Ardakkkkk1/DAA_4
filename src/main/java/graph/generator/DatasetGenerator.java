package graph.generator;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.FileWriter;
import java.util.*;

/**
 * Generator for test datasets with different graph structures.
 * Creates small, medium, and large graphs with varying properties.
 */
public class DatasetGenerator {
    private Random random;

    public DatasetGenerator() {
        this.random = new Random();
    }

    /**
     * Generate all required datasets (9 total: 3 small, 3 medium, 3 large)
     */
    public void generateAllDatasets(String outputDir) throws Exception {
        // Small datasets (6-10 nodes)
        generateDataset(outputDir + "/small_dag_1.json", 6, 8, false, 0.3);
        generateDataset(outputDir + "/small_cyclic_1.json", 8, 12, true, 0.4);
        generateDataset(outputDir + "/small_mixed_1.json", 10, 15, true, 0.35);

        // Medium datasets (10-20 nodes)
        generateDataset(outputDir + "/medium_dag_1.json", 12, 20, false, 0.25);
        generateDataset(outputDir + "/medium_cyclic_1.json", 15, 30, true, 0.35);
        generateDataset(outputDir + "/medium_mixed_1.json", 18, 35, true, 0.3);

        // Large datasets (20-50 nodes)
        generateDataset(outputDir + "/large_dag_1.json", 25, 50, false, 0.2);
        generateDataset(outputDir + "/large_cyclic_1.json", 35, 80, true, 0.25);
        generateDataset(outputDir + "/large_sparse_1.json", 45, 70, true, 0.15);
    }

    /**
     * Generate a single dataset
     * @param filename output file path
     * @param n number of vertices
     * @param targetEdges approximate number of edges
     * @param allowCycles whether to allow cycles
     * @param density edge density (0.0 to 1.0)
     */
    private void generateDataset(String filename, int n, int targetEdges,
                                 boolean allowCycles, double density) throws Exception {
        JSONObject json = new JSONObject();
        json.put("directed", true);
        json.put("n", n);

        Set<String> edges = new HashSet<>();
        JSONArray edgeArray = new JSONArray();

        if (allowCycles) {
            // Generate graph with potential cycles
            int edgeCount = 0;
            while (edgeCount < targetEdges) {
                int u = random.nextInt(n);
                int v = random.nextInt(n);

                if (u != v) {
                    String key = u + "-" + v;
                    if (!edges.contains(key)) {
                        edges.add(key);
                        int weight = 1 + random.nextInt(10);

                        JSONObject edge = new JSONObject();
                        edge.put("u", u);
                        edge.put("v", v);
                        edge.put("w", weight);
                        edgeArray.put(edge);
                        edgeCount++;
                    }
                }
            }
        } else {
            // Generate DAG (directed acyclic graph)
            int edgeCount = 0;
            while (edgeCount < targetEdges) {
                int u = random.nextInt(n);
                int v = random.nextInt(n);

                // Ensure u < v to maintain acyclic property
                if (u < v) {
                    String key = u + "-" + v;
                    if (!edges.contains(key)) {
                        edges.add(key);
                        int weight = 1 + random.nextInt(10);

                        JSONObject edge = new JSONObject();
                        edge.put("u", u);
                        edge.put("v", v);
                        edge.put("w", weight);
                        edgeArray.put(edge);
                        edgeCount++;
                    }
                }
            }
        }

        json.put("edges", edgeArray);
        json.put("source", 0); // Default source
        json.put("weight_model", "edge");

        // Write to file
        try (FileWriter file = new FileWriter(filename)) {
            file.write(json.toString(2)); // Pretty print with 2-space indent
        }

        System.out.println("Generated: " + filename +
                " (n=" + n + ", edges=" + edgeArray.length() +
                ", " + (allowCycles ? "cyclic" : "DAG") + ")");
    }

    /**
     * Main method to generate all datasets
     */
    public static void main(String[] args) {
        try {
            DatasetGenerator generator = new DatasetGenerator();
            generator.generateAllDatasets("data");
            System.out.println("All datasets generated successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}