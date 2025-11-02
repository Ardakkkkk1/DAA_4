package graph.common;

import org.json.JSONArray;
import org.json.JSONObject;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Utility class to load graphs from JSON files.
 */
public class GraphLoader {

    /**
     * Load graph from JSON file
     * @param filename path to JSON file
     * @return Graph object and source vertex (if specified)
     */
    public static GraphData loadFromFile(String filename) throws Exception {
        String content = new String(Files.readAllBytes(Paths.get(filename)));
        JSONObject json = new JSONObject(content);

        boolean directed = json.getBoolean("directed");
        int n = json.getInt("n");

        Graph graph = new Graph(n, directed);

        JSONArray edges = json.getJSONArray("edges");
        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.getJSONObject(i);
            int u = edge.getInt("u");
            int v = edge.getInt("v");
            int w = edge.getInt("w");
            graph.addEdge(u, v, w);
        }

        // Optional source vertex for shortest path
        int source = json.has("source") ? json.getInt("source") : -1;
        String weightModel = json.optString("weight_model", "edge");

        return new GraphData(graph, source, weightModel);
    }

    /**
     * Container class for graph data
     */
    public static class GraphData {
        public final Graph graph;
        public final int source;
        public final String weightModel;

        public GraphData(Graph graph, int source, String weightModel) {
            this.graph = graph;
            this.source = source;
            this.weightModel = weightModel;
        }
    }
}