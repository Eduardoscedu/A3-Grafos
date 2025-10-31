package core;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Reads an adjacency matrix from a text file (NxN numbers separated by spaces).
 * Also provides helpers to convert between (row,col) and linear index, assuming
 * the graph comes from a square grid of size GxG, where G*G == N.
 */
public class GridParser {
    private final double[][] matrix;
    private final int n;      // number of nodes
    private final int gridG;  // inferred grid dimension (cols == rows)

    public GridParser(String path) throws IOException {
        List<double[]> rows = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(Paths.get(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] toks = line.split("\\s+");
                double[] vals = new double[toks.length];
                for (int i = 0; i < toks.length; i++) {
                    vals[i] = Double.parseDouble(toks[i]);
                }
                rows.add(vals);
            }
        }
        if (rows.isEmpty()) throw new IllegalArgumentException("Arquivo vazio: " + path);

        int N = rows.size();
        for (double[] r : rows) {
            if (r.length != N) {
                throw new IllegalArgumentException("Matriz deve ser NxN. Linha com tamanho inválido.");
            }
        }
        this.n = N;
        this.matrix = new double[N][N];
        for (int i = 0; i < N; i++) {
            System.arraycopy(rows.get(i), 0, this.matrix[i], 0, N);
        }

        int g = (int)Math.round(Math.sqrt(n));
        if (g * g != n) {
            // Not a perfect square; still allow, but set gridG = n to avoid crashes.
            // (Coordinates will be (i,0) when converting index to (r,c).)
            this.gridG = n;
        } else {
            this.gridG = g;
        }
    }

    public double[][] getMatrix() { return matrix; }

    public int getInferredGridCols() { return gridG; }

    public int toIndex(int r, int c) {
        if (r < 0 || c < 0 || r >= gridG || c >= gridG) {
            throw new IllegalArgumentException("Coordenada fora do grid: (" + r + "," + c + ")");
        }
        return r * gridG + c;
    }

    public int[] fromIndex(int idx) {
        if (idx < 0 || idx >= n) throw new IllegalArgumentException("Índice inválido: " + idx);
        int r = idx / gridG;
        int c = idx % gridG;
        return new int[]{r, c};
    }

    public int[] parseCoord(String s) {
        String t = s.trim().replaceAll("[()\\s]", "");
        String[] parts = t.split(",");
        if (parts.length != 2) throw new IllegalArgumentException("Coord inválida: " + s);
        int r = Integer.parseInt(parts[0]);
        int c = Integer.parseInt(parts[1]);
        return new int[]{r, c};
    }
}
