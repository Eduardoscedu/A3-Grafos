package algos;

import java.util.*;

/**
 * AStar_Euclidiana
 * Implementa o algoritmo A* com heurística Euclidiana sobre uma matriz de adjacência.
 *
 * Regras:
 * - Arestas existem apenas quando o peso > 0.
 * - Conta "nós expandidos" quando remove da fila de prioridade.
 * - Heurística: distância Euclidiana entre dois nós (admissível para grids ortogonais).
 */
public class AStar_Euclidiana {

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

        double[] g = new double[n];        // custo acumulado
        double[] f = new double[n];        // f = g + h
        int[] prev = new int[n];           // reconstrução do caminho
        boolean[] closed = new boolean[n]; // nós já expandidos

        Arrays.fill(g, Double.POSITIVE_INFINITY);
        Arrays.fill(f, Double.POSITIVE_INFINITY);
        Arrays.fill(prev, -1);

        g[src] = 0.0;
        f[src] = heuristicEuclidiana(src, dest, cols);

        PriorityQueue<Integer> pq = new PriorityQueue<>(Comparator.comparingDouble(u -> f[u]));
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
                    double tentative = g[u] + w;
                    if (tentative < g[v]) {
                        g[v] = tentative;
                        prev[v] = u;
                        f[v] = tentative + heuristicEuclidiana(v, dest, cols);
                        pq.add(v);
                    }
                }
            }
        }

        // Reconstrução do caminho
        List<Integer> idxs = new ArrayList<>();
        if (prev[dest] != -1 || src == dest) {
            for (int at = dest; at != -1; at = prev[at]) idxs.add(0, at);
        }

        List<int[]> path = new ArrayList<>();
        double cost = 0.0;
        for (int i = 0; i < idxs.size(); i++) {
            int at = idxs.get(i);
            int r = at / cols, c = at % cols;
            path.add(new int[]{r, c});
            if (i > 0) {
                int p = idxs.get(i - 1);
                cost += graph[p][at];
            }
        }

        double timeMs = (System.nanoTime() - t0) / 1_000_000.0;
        return new Result(path, nodesExpanded, path.isEmpty() ? 0.0 : cost, timeMs);
    }

    private static double heuristicEuclidiana(int u, int goal, int cols) {
        int ur = u / cols, uc = u % cols;
        int gr = goal / cols, gc = goal % cols;
        int dr = ur - gr, dc = uc - gc;
        return Math.sqrt(dr * dr + dc * dc);
    }
}
