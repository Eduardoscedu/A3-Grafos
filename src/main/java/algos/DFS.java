package algos;

import java.util.*;

/**
 * DFS iterativo sobre matriz de adjacência.
 * Conta "nós expandidos" quando desempilha para explorar vizinhos.
 * Em grafo ponderado, DFS não minimiza custo; apenas reporta o caminho encontrado.
 */
public class DFS {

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

        boolean[] visited = new boolean[n];
        int[] prev = new int[n];
        Arrays.fill(prev, -1);

        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(src);
        visited[src] = true;

        int nodesExpanded = 0;

        while (!stack.isEmpty()) {
            int u = stack.pop();
            nodesExpanded++;

            if (u == dest) break;

            // Varre vizinhos (pode inverter ordem se quiser outro "desenho" do caminho)
            for (int v = n - 1; v >= 0; v--) {
                if (graph[u][v] > 0 && !visited[v]) {
                    visited[v] = true;
                    prev[v] = u;
                    stack.push(v);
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
            if (i > 0) cost += graph[idxs.get(i - 1)][at];
        }

        double ms = (System.nanoTime() - t0) / 1_000_000.0;
        return new Result(path, nodesExpanded, path.isEmpty() ? 0 : cost, ms);
    }
}
