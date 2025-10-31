package algos;

import java.util.*;

/**
 * Greedy Best-First Search com heurística Euclidiana.
 * Versão separada do Manhattan para clareza e avaliação comparativa.
 */
public class GreedyBestFirst_Euclidiana {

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
        long t0 = System.nanoTime();
        int n = graph.length;
        boolean[] closed = new boolean[n];
        int[] prev = new int[n];
        Arrays.fill(prev, -1);

        PriorityQueue<Integer> pq = new PriorityQueue<>(Comparator.comparingDouble(u -> heuristic(u, dest, cols)));
        pq.add(src);

        int nodesExpanded = 0;

        while (!pq.isEmpty()) {
            int u = pq.poll();
            if (closed[u]) continue;
            closed[u] = true;
            nodesExpanded++;

            if (u == dest) break;

            for (int v = 0; v < n; v++) {
                double w = graph[u][v];
                if (w > 0 && !closed[v]) {
                    if (prev[v] == -1) {
                        prev[v] = u;
                        pq.add(v);
                    }
                }
            }
        }

        List<Integer> idxs = new ArrayList<>();
        if (prev[dest] != -1 || src == dest)
            for (int at = dest; at != -1; at = prev[at]) idxs.add(0, at);

        List<int[]> path = new ArrayList<>();
        double cost = 0;
        for (int i = 0; i < idxs.size(); i++) {
            int at = idxs.get(i);
            path.add(new int[]{at / cols, at % cols});
            if (i > 0) cost += graph[idxs.get(i - 1)][at];
        }

        double ms = (System.nanoTime() - t0) / 1_000_000.0;
        return new Result(path, nodesExpanded, path.isEmpty() ? 0 : cost, ms);
    }

    private static double heuristic(int u, int goal, int cols) {
        int ur = u / cols, uc = u % cols;
        int gr = goal / cols, gc = goal % cols;
        int dr = ur - gr, dc = uc - gc;
        return Math.sqrt(dr * dr + dc * dc);
    }
}
