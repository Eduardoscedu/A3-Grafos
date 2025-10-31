package algos;

import java.util.*;

/**
 * Breadth-First Search over an adjacency matrix.
 * Treats any edge with weight > 0 as existing.
 * Note: on weighted graphs, BFS does not minimize path cost; it just finds
 * the fewest edges. Here we still compute the cost by summing the weights
 * on the returned path for reporting.
 */
public class BFS {

    public static class Result {
        public final List<int[]> path;
        public final int nodesExpanded;
        public final double cost;
        public final double timeMs;

        public Result(List<int[]> path, int nodesExpanded, double cost, double timeMs) {
            this.path = path;
            this.nodesExpanded = nodesExpanded;
            this.cost = cost;
            this.timeMs = timeMs;
        }
    }

    public static Result run(double[][] graph, int src, int dest, int cols) {
        long start = System.nanoTime();

        int n = graph.length;
        boolean[] visited = new boolean[n];
        int[] prev = new int[n];
        Arrays.fill(prev, -1);

        Queue<Integer> queue = new LinkedList<>();
        queue.add(src);
        visited[src] = true;

        int nodesExpanded = 0;

        while (!queue.isEmpty()) {
            int u = queue.poll();
            nodesExpanded++;

            if (u == dest) break;

            for (int v = 0; v < n; v++) {
                if (graph[u][v] > 0 && !visited[v]) {
                    visited[v] = true;
                    prev[v] = u;
                    queue.add(v);
                }
            }
        }

        // Reconstruct path
        List<Integer> pathIdx = new ArrayList<>();
        if (prev[dest] != -1 || src == dest) {
            for (int at = dest; at != -1; at = prev[at]) {
                pathIdx.add(0, at);
            }
        }
        // Convert to (r,c) and compute cost
        List<int[]> path = new ArrayList<>();
        double cost = 0;
        for (int i = 0; i < pathIdx.size(); i++) {
            int at = pathIdx.get(i);
            int r = at / cols;
            int c = at % cols;
            path.add(new int[]{r, c});
            if (i > 0) {
                int prevIdx = pathIdx.get(i - 1);
                cost += graph[prevIdx][at];
            }
        }

        double timeMs = (System.nanoTime() - start) / 1_000_000.0;

        return new Result(path, nodesExpanded, cost, timeMs);
    }
}
