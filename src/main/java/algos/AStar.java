package algos;

import java.util.*;

/**
 * A* com heurística de Manhattan sobre matriz de adjacência.
 * Regras:
 * - Aresta existe se weight > 0.
 * - Conta "nós expandidos" quando retira da fila de prioridade para explorar vizinhos.
 * - g[v] = custo acumulado; f[v] = g[v] + h(v).
 * - h = Manhattan (admissível em grid ortogonal com custos não negativos).
 */
public class AStar {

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

    public static Result runManhattan(double[][] graph, int src, int dest, int cols) {
        long t0 = System.nanoTime();

        int n = graph.length;
        double[] g = new double[n];
        double[] f = new double[n];
        int[] prev = new int[n];
        boolean[] closed = new boolean[n];

        Arrays.fill(g, Double.POSITIVE_INFINITY);
        Arrays.fill(f, Double.POSITIVE_INFINITY);
        Arrays.fill(prev, -1);

        g[src] = 0.0;
        f[src] = heuristicManhattan(src, dest, cols);

        // PQ guarda índices, ordenados por f[u]
        PriorityQueue<Integer> pq = new PriorityQueue<>(Comparator.comparingDouble(u -> f[u]));
        pq.add(src);

        int nodesExpanded = 0;

        while (!pq.isEmpty()) {
            int u = pq.poll();
            if (closed[u]) continue; // já expandido por uma entrada antiga
            closed[u] = true;
            nodesExpanded++;

            if (u == dest) break;

            for (int v = 0; v < n; v++) {
                double w = graph[u][v];
                if (w > 0 && !closed[v]) {
                    double tentative = g[u] + w;
                    if (tentative < g[v]) {
                        g[v] = tentative;
                        prev[v] = u;
                        f[v] = tentative + heuristicManhattan(v, dest, cols);
                        pq.add(v);
                    }
                }
            }
        }

        // Reconstrução do caminho
        List<Integer> pathIdx = new ArrayList<>();
        if (prev[dest] != -1 || src == dest) {
            for (int at = dest; at != -1; at = prev[at]) {
                pathIdx.add(0, at);
            }
        }

        List<int[]> path = new ArrayList<>();
        double cost = 0.0;
        for (int i = 0; i < pathIdx.size(); i++) {
            int at = pathIdx.get(i);
            int r = at / cols, c = at % cols;
            path.add(new int[]{r, c});
            if (i > 0) {
                int p = pathIdx.get(i - 1);
                cost += graph[p][at];
            }
        }

        double timeMs = (System.nanoTime() - t0) / 1_000_000.0;
        return new Result(path, nodesExpanded, path.isEmpty() ? 0.0 : cost, timeMs);
    }

    private static double heuristicManhattan(int u, int goal, int cols) {
        int ur = u / cols, uc = u % cols;
        int gr = goal / cols, gc = goal % cols;
        return Math.abs(ur - gr) + Math.abs(uc - gc);
    }
}
