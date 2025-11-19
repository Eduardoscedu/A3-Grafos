package app;

import core.GridParser;
import algos.BFS;
import algos.AStar; // A* Manhattan
import algos.DFS;
import algos.Dijkstra;
import algos.AStar_Euclidiana;            // A* Euclidiana
import algos.GreedyBestFirst_Manhattan;  // GBS Manhattan
import algos.GreedyBestFirst_Euclidiana; // GBS Euclidiana

import java.io.*;
import java.nio.file.*;

public class Main {

    public static void main(String[] args) throws Exception {

        if (args.length > 0) {
            // modo "manual": caminho / origem / destino
            String inputPath = args[0];
            String origemStr = args.length > 1 ? args[1] : "(0,0)";
            String destinoStr = args.length > 2 ? args[2] : "(2,2)";
            runAllAlgorithms(inputPath, origemStr, destinoStr);
        } else {
            // modo "automático": roda as 4 matrizes pedidas
            runAllAlgorithms("inputs/matrix_4x4.txt",    "(0,0)", "(3,3)");
            runAllAlgorithms("inputs/matrix_16x16.txt",  "(0,0)", "(15,15)");
            runAllAlgorithms("inputs/matrix_32x32.txt",  "(0,0)", "(31,31)");
            runAllAlgorithms("inputs/matrix_64x64.txt",  "(0,0)", "(63,63)");
        }
    }

    private static void runAllAlgorithms(String inputPath, String origemStr, String destinoStr) throws Exception {

        System.out.println("\n==============================");
        System.out.println("ARQUIVO: " + inputPath);
        System.out.println("ORIGEM: " + origemStr + "  DESTINO: " + destinoStr);
        System.out.println("==============================\n");

        GridParser parser = new GridParser(inputPath);
        double[][] graph = parser.getMatrix();
        int cols = parser.getInferredGridCols();

        int[] srcRC = parser.parseCoord(origemStr);
        int[] dstRC = parser.parseCoord(destinoStr);
        int src = parser.toIndex(srcRC[0], srcRC[1]);
        int dest = parser.toIndex(dstRC[0], dstRC[1]);

        // ======== BFS =========
        BFS.Result bfsRes = BFS.run(graph, src, dest, cols);

        System.out.println("===== BFS =====");
        System.out.println("ALGORITMO: BFS");
        System.out.println("HEURISTICA: ");
        System.out.println("ORIGEM: (" + srcRC[0] + "," + srcRC[1] + ")");
        System.out.println("DESTINO: (" + dstRC[0] + "," + dstRC[1] + ")");
        System.out.print("CAMINHO: ");
        if (bfsRes.path.isEmpty()) {
            System.out.println();
        } else {
            for (int i = 0; i < bfsRes.path.size(); i++) {
                int[] p = bfsRes.path.get(i);
                System.out.print("(" + p[0] + "," + p[1] + ")");
                if (i < bfsRes.path.size() - 1) System.out.print(" -> ");
            }
            System.out.println();
        }
        System.out.println("CUSTO: " + bfsRes.cost);
        System.out.println("NOS EXPANDIDOS: " + bfsRes.nodesExpanded);
        System.out.printf("TEMPO (ms): %.3f%n", bfsRes.timeMs);

        Path in1 = Paths.get(inputPath).getFileName();
        String outName1 = in1.toString() + ".bfs";
        Path out1 = Paths.get("outputs").resolve(outName1);
        Files.createDirectories(out1.getParent());
        try (BufferedWriter bw = Files.newBufferedWriter(out1)) {
            bw.write("ALGORITMO: BFS\n");
            bw.write("HEURISTICA: \n");
            bw.write("ORIGEM: (" + srcRC[0] + "," + srcRC[1] + ")\n");
            bw.write("DESTINO: (" + dstRC[0] + "," + dstRC[1] + ")\n");
            bw.write("CAMINHO: ");
            if (!bfsRes.path.isEmpty()) {
                for (int i = 0; i < bfsRes.path.size(); i++) {
                    int[] p = bfsRes.path.get(i);
                    bw.write("(" + p[0] + "," + p[1] + ")");
                    if (i < bfsRes.path.size() - 1) bw.write(" -> ");
                }
            }
            bw.write("\n");
            bw.write("CUSTO: " + bfsRes.cost + "\n");
            bw.write("NOS EXPANDIDOS: " + bfsRes.nodesExpanded + "\n");
            bw.write(String.format("TEMPO (ms): %.3f\n", bfsRes.timeMs));
        }
        System.out.println("Arquivo gerado: " + out1.toAbsolutePath());

        // ======== A* (Manhattan) =========
        AStar.Result aMan = AStar.runManhattan(graph, src, dest, cols);

        System.out.println("\n===== A* (Manhattan) =====");
        System.out.println("ALGORITMO: A*");
        System.out.println("HEURISTICA: Manhattan");
        System.out.println("ORIGEM: (" + srcRC[0] + "," + srcRC[1] + ")");
        System.out.println("DESTINO: (" + dstRC[0] + "," + dstRC[1] + ")");
        System.out.print("CAMINHO: ");
        if (aMan.path.isEmpty()) {
            System.out.println();
        } else {
            for (int i = 0; i < aMan.path.size(); i++) {
                int[] p = aMan.path.get(i);
                System.out.print("(" + p[0] + "," + p[1] + ")");
                if (i < aMan.path.size() - 1) System.out.print(" -> ");
            }
            System.out.println();
        }
        System.out.println("CUSTO: " + aMan.cost);
        System.out.println("NOS EXPANDIDOS: " + aMan.nodesExpanded);
        System.out.printf("TEMPO (ms): %.3f%n", aMan.timeMs);

        String outName2 = in1.toString() + ".a.manhattan";
        Path out2 = Paths.get("outputs").resolve(outName2);
        Files.createDirectories(out2.getParent());
        try (BufferedWriter bw = Files.newBufferedWriter(out2)) {
            bw.write("ALGORITMO: A*\n");
            bw.write("HEURISTICA: Manhattan\n");
            bw.write("ORIGEM: (" + srcRC[0] + "," + srcRC[1] + ")\n");
            bw.write("DESTINO: (" + dstRC[0] + "," + dstRC[1] + ")\n");
            bw.write("CAMINHO: ");
            if (!aMan.path.isEmpty()) {
                for (int i = 0; i < aMan.path.size(); i++) {
                    int[] p = aMan.path.get(i);
                    bw.write("(" + p[0] + "," + p[1] + ")");
                    if (i < aMan.path.size() - 1) bw.write(" -> ");
                }
            }
            bw.write("\n");
            bw.write("CUSTO: " + aMan.cost + "\n");
            bw.write("NOS EXPANDIDOS: " + aMan.nodesExpanded + "\n");
            bw.write(String.format("TEMPO (ms): %.3f\n", aMan.timeMs));
        }
        System.out.println("Arquivo gerado: " + out2.toAbsolutePath());

        // ======== DFS =========
        DFS.Result dfs = DFS.run(graph, src, dest, cols);

        System.out.println("\n===== DFS =====");
        System.out.println("ALGORITMO: DFS");
        System.out.println("HEURISTICA: ");
        System.out.println("ORIGEM: (" + srcRC[0] + "," + srcRC[1] + ")");
        System.out.println("DESTINO: (" + dstRC[0] + "," + dstRC[1] + ")");
        System.out.print("CAMINHO: ");
        if (dfs.path.isEmpty()) {
            System.out.println();
        } else {
            for (int i = 0; i < dfs.path.size(); i++) {
                int[] p = dfs.path.get(i);
                System.out.print("(" + p[0] + "," + p[1] + ")");
                if (i < dfs.path.size() - 1) System.out.print(" -> ");
            }
            System.out.println();
        }
        System.out.println("CUSTO: " + dfs.cost);
        System.out.println("NOS EXPANDIDOS: " + dfs.nodesExpanded);
        System.out.printf("TEMPO (ms): %.3f%n", dfs.timeMs);

        String outName3 = in1.toString() + ".dfs";
        Path out3 = Paths.get("outputs").resolve(outName3);
        Files.createDirectories(out3.getParent());
        try (BufferedWriter bw = Files.newBufferedWriter(out3)) {
            bw.write("ALGORITMO: DFS\n");
            bw.write("HEURISTICA: \n");
            bw.write("ORIGEM: (" + srcRC[0] + "," + srcRC[1] + ")\n");
            bw.write("DESTINO: (" + dstRC[0] + "," + dstRC[1] + ")\n");
            bw.write("CAMINHO: ");
            if (!dfs.path.isEmpty()) {
                for (int i = 0; i < dfs.path.size(); i++) {
                    int[] p = dfs.path.get(i);
                    bw.write("(" + p[0] + "," + p[1] + ")");
                    if (i < dfs.path.size() - 1) bw.write(" -> ");
                }
            }
            bw.write("\n");
            bw.write("CUSTO: " + dfs.cost + "\n");
            bw.write("NOS EXPANDIDOS: " + dfs.nodesExpanded + "\n");
            bw.write(String.format("TEMPO (ms): %.3f\n", dfs.timeMs));
        }
        System.out.println("Arquivo gerado: " + out3.toAbsolutePath());

        // ======== Dijkstra =========
        Dijkstra.Result dij = Dijkstra.run(graph, src, dest, cols);

        System.out.println("\n===== Dijkstra =====");
        System.out.println("ALGORITMO: Dijkstra");
        System.out.println("HEURISTICA: ");
        System.out.println("ORIGEM: (" + srcRC[0] + "," + srcRC[1] + ")");
        System.out.println("DESTINO: (" + dstRC[0] + "," + dstRC[1] + ")");
        System.out.print("CAMINHO: ");
        if (dij.path.isEmpty()) {
            System.out.println();
        } else {
            for (int i = 0; i < dij.path.size(); i++) {
                int[] p = dij.path.get(i);
                System.out.print("(" + p[0] + "," + p[1] + ")");
                if (i < dij.path.size() - 1) System.out.print(" -> ");
            }
            System.out.println();
        }
        System.out.println("CUSTO: " + dij.cost);
        System.out.println("NOS EXPANDIDOS: " + dij.nodesExpanded);
        System.out.printf("TEMPO (ms): %.3f%n", dij.timeMs);

        String outName4 = in1.toString() + ".dijkstra";
        Path out4 = Paths.get("outputs").resolve(outName4);
        Files.createDirectories(out4.getParent());
        try (BufferedWriter bw = Files.newBufferedWriter(out4)) {
            bw.write("ALGORITMO: Dijkstra\n");
            bw.write("HEURISTICA: \n");
            bw.write("ORIGEM: (" + srcRC[0] + "," + srcRC[1] + ")\n");
            bw.write("DESTINO: (" + dstRC[0] + "," + dstRC[1] + ")\n");
            bw.write("CAMINHO: ");
            if (!dij.path.isEmpty()) {
                for (int i = 0; i < dij.path.size(); i++) {
                    int[] p = dij.path.get(i);
                    bw.write("(" + p[0] + "," + p[1] + ")");
                    if (i < dij.path.size() - 1) bw.write(" -> ");
                }
            }
            bw.write("\n");
            bw.write("CUSTO: " + dij.cost + "\n");
            bw.write("NOS EXPANDIDOS: " + dij.nodesExpanded + "\n");
            bw.write(String.format("TEMPO (ms): %.3f\n", dij.timeMs));
        }
        System.out.println("Arquivo gerado: " + out4.toAbsolutePath());

        // ======== A* (Euclidiana) =========
        AStar_Euclidiana.Result aEuc = AStar_Euclidiana.run(graph, src, dest, cols);

        System.out.println("\n===== A* (Euclidiana) =====");
        System.out.println("ALGORITMO: A*");
        System.out.println("HEURISTICA: Euclidiana");
        System.out.println("ORIGEM: (" + srcRC[0] + "," + srcRC[1] + ")");
        System.out.println("DESTINO: (" + dstRC[0] + "," + dstRC[1] + ")");
        System.out.print("CAMINHO: ");
        if (aEuc.path.isEmpty()) {
            System.out.println();
        } else {
            for (int i = 0; i < aEuc.path.size(); i++) {
                int[] p = aEuc.path.get(i);
                System.out.print("(" + p[0] + "," + p[1] + ")");
                if (i < aEuc.path.size() - 1) System.out.print(" -> ");
            }
            System.out.println();
        }
        System.out.println("CUSTO: " + aEuc.cost);
        System.out.println("NOS EXPANDIDOS: " + aEuc.nodesExpanded);
        System.out.printf("TEMPO (ms): %.3f%n", aEuc.timeMs);

        String outName5 = in1.toString() + ".a.euclidiana";
        Path out5 = Paths.get("outputs").resolve(outName5);
        Files.createDirectories(out5.getParent());
        try (BufferedWriter bw = Files.newBufferedWriter(out5)) {
            bw.write("ALGORITMO: A*\n");
            bw.write("HEURISTICA: Euclidiana\n");
            bw.write("ORIGEM: (" + srcRC[0] + "," + srcRC[1] + ")\n");
            bw.write("DESTINO: (" + dstRC[0] + "," + dstRC[1] + ")\n");
            bw.write("CAMINHO: ");
            if (!aEuc.path.isEmpty()) {
                for (int i = 0; i < aEuc.path.size(); i++) {
                    int[] p = aEuc.path.get(i);
                    bw.write("(" + p[0] + "," + p[1] + ")");
                    if (i < aEuc.path.size() - 1) bw.write(" -> ");
                }
            }
            bw.write("\n");
            bw.write("CUSTO: " + aEuc.cost + "\n");
            bw.write("NOS EXPANDIDOS: " + aEuc.nodesExpanded + "\n");
            bw.write(String.format("TEMPO (ms): %.3f\n", aEuc.timeMs));
        }
        System.out.println("Arquivo gerado: " + out5.toAbsolutePath());

        // ======== Greedy Best-First (Manhattan) =========
        GreedyBestFirst_Manhattan.Result gMan = GreedyBestFirst_Manhattan.run(graph, src, dest, cols);

        System.out.println("\n===== Greedy Best-First (Manhattan) =====");
        System.out.println("ALGORITMO: Greedy Best-First");
        System.out.println("HEURISTICA: Manhattan");
        System.out.println("ORIGEM: (" + srcRC[0] + "," + srcRC[1] + ")");
        System.out.println("DESTINO: (" + dstRC[0] + "," + dstRC[1] + ")");
        System.out.print("CAMINHO: ");
        if (gMan.path.isEmpty()) {
            System.out.println();
        } else {
            for (int i = 0; i < gMan.path.size(); i++) {
                int[] p = gMan.path.get(i);
                System.out.print("(" + p[0] + "," + p[1] + ")");
                if (i < gMan.path.size() - 1) System.out.print(" -> ");
            }
            System.out.println();
        }
        System.out.println("CUSTO: " + gMan.cost);
        System.out.println("NOS EXPANDIDOS: " + gMan.nodesExpanded);
        System.out.printf("TEMPO (ms): %.3f%n", gMan.timeMs);

        String outName6 = in1.toString() + ".gbs.manhattan";
        Path out6 = Paths.get("outputs").resolve(outName6);
        Files.createDirectories(out6.getParent());
        try (BufferedWriter bw = Files.newBufferedWriter(out6)) {
            bw.write("ALGORITMO: Greedy Best-First\n");
            bw.write("HEURISTICA: Manhattan\n");
            bw.write("ORIGEM: (" + srcRC[0] + "," + srcRC[1] + ")\n");
            bw.write("DESTINO: (" + dstRC[0] + "," + dstRC[1] + ")\n");
            bw.write("CAMINHO: ");
            if (!gMan.path.isEmpty()) {
                for (int i = 0; i < gMan.path.size(); i++) {
                    int[] p = gMan.path.get(i);
                    bw.write("(" + p[0] + "," + p[1] + ")");
                    if (i < gMan.path.size() - 1) bw.write(" -> ");
                }
            }
            bw.write("\n");
            bw.write("CUSTO: " + gMan.cost + "\n");
            bw.write("NOS EXPANDIDOS: " + gMan.nodesExpanded + "\n");
            bw.write(String.format("TEMPO (ms): %.3f\n", gMan.timeMs));
        }
        System.out.println("Arquivo gerado: " + out6.toAbsolutePath());

        // ======== Greedy Best-First (Euclidiana) =========
        GreedyBestFirst_Euclidiana.Result gEuc = GreedyBestFirst_Euclidiana.run(graph, src, dest, cols);

        System.out.println("\n===== Greedy Best-First (Euclidiana) =====");
        System.out.println("ALGORITMO: Greedy Best-First");
        System.out.println("HEURISTICA: Euclidiana");
        System.out.println("ORIGEM: (" + srcRC[0] + "," + srcRC[1] + ")");
        System.out.println("DESTINO: (" + dstRC[0] + "," + dstRC[1] + ")");
        System.out.print("CAMINHO: ");
        if (gEuc.path.isEmpty()) {
            System.out.println();
        } else {
            for (int i = 0; i < gEuc.path.size(); i++) {
                int[] p = gEuc.path.get(i);
                System.out.print("(" + p[0] + "," + p[1] + ")");
                if (i < gEuc.path.size() - 1) System.out.print(" -> ");
            }
            System.out.println();
        }
        System.out.println("CUSTO: " + gEuc.cost);
        System.out.println("NOS EXPANDIDOS: " + gEuc.nodesExpanded);
        System.out.printf("TEMPO (ms): %.3f%n", gEuc.timeMs);

        String outName7 = in1.toString() + ".gbs.euclidiana";
        Path out7 = Paths.get("outputs").resolve(outName7);
        Files.createDirectories(out7.getParent());
        try (BufferedWriter bw = Files.newBufferedWriter(out7)) {
            bw.write("ALGORITMO: Greedy Best-First\n");
            bw.write("HEURISTICA: Euclidiana\n");
            bw.write("ORIGEM: (" + srcRC[0] + "," + srcRC[1] + ")\n");
            bw.write("DESTINO: (" + dstRC[0] + "," + dstRC[1] + ")\n");
            bw.write("CAMINHO: ");
            if (!gEuc.path.isEmpty()) {
                for (int i = 0; i < gEuc.path.size(); i++) {
                    int[] p = gEuc.path.get(i);
                    bw.write("(" + p[0] + "," + p[1] + ")");
                    if (i < gEuc.path.size() - 1) bw.write(" -> ");
                }
            }
            bw.write("\n");
            bw.write("CUSTO: " + gEuc.cost + "\n");
            bw.write("NOS EXPANDIDOS: " + gEuc.nodesExpanded + "\n");
            bw.write(String.format("TEMPO (ms): %.3f\n", gEuc.timeMs));
        }
        System.out.println("Arquivo gerado: " + out7.toAbsolutePath());
    }
}
