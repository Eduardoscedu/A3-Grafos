package algos;

import java.util.*;

/**
 * Dijkstra sobre matriz de adjacência com pesos >= 0.
 * Conta "nós expandidos" quando remove da PQ para explorar vizinhos.
 */
public class Dijkstra {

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

    public static Result run(double[][] g, int src, int dest, int cols) {
        long t0 = System.nanoTime();
        int n = g.length;

        double[] dist = new double[n];
        int[] prev = new int[n];
        boolean[] closed = new boolean[n];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(prev, -1);
        dist[src] = 0.0;

        PriorityQueue<Integer> pq = new PriorityQueue<>(Comparator.comparingDouble(u -> dist[u]));
        pq.add(src);
        int nodesExpanded = 0;

        while (!pq.isEmpty()) {
            int u = pq.poll();
            if (closed[u]) continue;
            closed[u] = true;
            nodesExpanded++;

            if (u == dest) break;

            for (int v = 0; v < n; v++) {
                double w = g[u][v];
                if (w > 0 && !closed[v]) {
                    double nd = dist[u] + w;
                    if (nd < dist[v]) {
                        dist[v] = nd;
                        prev[v] = u;
                        pq.add(v);
                    }
                }
            }
        }

        List<Integer> idxs = new ArrayList<>();
        if (prev[dest] != -1 || src == dest) {
            for (int at = dest; at != -1; at = prev[at]) idxs.add(0, at);
        }

        List<int[]> path = new ArrayList<>();
        double cost = 0;
        for (int i = 0; i < idxs.size(); i++) {
            int at = idxs.get(i);
            path.add(new int[]{at / cols, at % cols});
            if (i > 0) cost += g[idxs.get(i - 1)][at];
        }

        double ms = (System.nanoTime() - t0) / 1_000_000.0;
        return new Result(path, nodesExpanded, path.isEmpty() ? 0 : cost, ms);
    }
}
