package eu.trixner.nikolaus.adventofcode2026;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Day7_LavaFlows implements Runnable {

    public static final String INPUT_FILE_PATH = "src/main/resources/lavaFlows.txt";

    @Override
    public void run() {
        try {
            List<String> lines = Files.readAllLines(Path.of(INPUT_FILE_PATH));
            HashMap<String, List<String>> statements = getStatements(lines);
            HashMap<String, Point> resolvedPoints = new HashMap<>();
            statements.forEach((key, defs) -> defs.stream()
                    .filter(def -> def.startsWith("at"))
                    .findFirst()
                    .ifPresent(def -> resolvedPoints.put(key, getAt(def))));
            
            System.out.println(resolveCoordinates("SHOVEL", statements, resolvedPoints));
            System.out.println(resolveCoordinates("X", statements, resolvedPoints));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private Point resolveCoordinates(String key, HashMap<String, List<String>> statements, HashMap<String, Point> resolvedPoints) {
        solveWithLinearSystem(statements, resolvedPoints);
        Point resolved = resolvedPoints.get(key);
        if (resolved == null) {
            throw new IllegalStateException("Could not resolve " + key);
        }
        return resolved;
    }

    private HashMap<String, List<String>> getStatements(List<String> lines) {
        return lines.stream()
                .map(line -> line.split("is", 2))
                .collect(HashMap::new, (map, parts) -> map.computeIfAbsent(parts[0].trim(), k -> new ArrayList<>()).add(parts[1].trim()), HashMap::putAll);
    }
    
    private Point getAt(String atStatement) {
        String[] coords = atStatement.substring(2).split(",");
        return new Point(Integer.parseInt(coords[0].trim()), Integer.parseInt(coords[1].trim()));
    }
    

    private void solveWithLinearSystem(HashMap<String, List<String>> statements, HashMap<String, Point> resolvedPoints) {
        List<String> variableNames = collectVariableNames(statements);
        Map<String, Integer> indexByName = new HashMap<>();
        for (int i = 0; i < variableNames.size(); i++) {
            indexByName.put(variableNames.get(i), i);
        }

        List<LinearEquation> equations = buildLinearEquations(statements, indexByName);
        double[] xSolution = solveLinear(equations, variableNames.size(), true);
        double[] ySolution = solveLinear(equations, variableNames.size(), false);

        for (int i = 0; i < variableNames.size(); i++) {
            int x = (int) Math.round(xSolution[i]);
            int y = (int) Math.round(ySolution[i]);
            resolvedPoints.put(variableNames.get(i), new Point(x, y));
        }
    }

    private List<String> collectVariableNames(HashMap<String, List<String>> statements) {
        Set<String> names = new HashSet<>();

        for (Map.Entry<String, List<String>> entry : statements.entrySet()) {
            String definedKey = entry.getKey();
            names.add(definedKey);

            for (String statement : entry.getValue()) {
                if (statement.startsWith("at")) {
                    continue;
                }
                if (statement.contains("from")) {
                    String otherKey = statement.split("from")[1].trim();
                    names.add(otherKey);
                } else if (statement.startsWith("between")) {
                    String[] parts = statement.substring(7).split("and");
                    names.add(parts[0].trim());
                    names.add(parts[1].trim());
                }
            }
        }

        return names.stream().sorted().toList();
    }

    private List<LinearEquation> buildLinearEquations(HashMap<String, List<String>> statements, Map<String, Integer> indexByName) {
        List<LinearEquation> equations = new ArrayList<>();

        for (Map.Entry<String, List<String>> entry : statements.entrySet()) {
            String definedKey = entry.getKey();
            int definedIndex = indexByName.get(definedKey);

            for (String statement : entry.getValue()) {
                if (statement.startsWith("at")) {
                    Point point = getAt(statement);
                    equations.add(new LinearEquation(new int[] {definedIndex}, new double[] {1d}, point.x, point.y));
                    continue;
                }

                if (statement.contains("from")) {
                    String[] parts = statement.split("from");
                    String[] offsets = parts[0].trim().split(",");
                    int dx = Integer.parseInt(offsets[0].trim());
                    int dy = Integer.parseInt(offsets[1].trim());
                    String otherKey = parts[1].trim();
                    int otherIndex = indexByName.get(otherKey);

                    equations.add(new LinearEquation(new int[] {definedIndex, otherIndex}, new double[] {1d, -1d}, dx, dy));
                    continue;
                }

                if (statement.startsWith("between")) {
                    String[] parts = statement.substring(7).split("and");
                    int firstIndex = indexByName.get(parts[0].trim());
                    int secondIndex = indexByName.get(parts[1].trim());

                    equations.add(new LinearEquation(new int[] {definedIndex, firstIndex, secondIndex}, new double[] {2d, -1d, -1d}, 0d, 0d));
                    continue;
                }

                throw new IllegalStateException("Unknown statement for " + definedKey + ": " + statement);
            }
        }
        return equations;
    }

    private double[] solveLinear(List<LinearEquation> equations, int variableCount, boolean solveX) {
        int rows = equations.size();
        double[][] matrix = new double[rows][variableCount + 1];
        for (int row = 0; row < rows; row++) {
            LinearEquation equation = equations.get(row);
            for (int i = 0; i < equation.indices.length; i++) {
                matrix[row][equation.indices[i]] = equation.coefficients[i];
            }
            matrix[row][variableCount] = solveX ? equation.rhsX : equation.rhsY;
        }

        final double eps = 1e-9;
        int pivotRow = 0;
        int[] pivotCols = new int[Math.min(rows, variableCount)];
        int pivotCount = 0;

        for (int col = 0; col < variableCount && pivotRow < rows; col++) {
            int bestRow = pivotRow;
            double bestAbs = Math.abs(matrix[bestRow][col]);
            for (int row = pivotRow + 1; row < rows; row++) {
                double candidate = Math.abs(matrix[row][col]);
                if (candidate > bestAbs) {
                    bestAbs = candidate;
                    bestRow = row;
                }
            }
            if (bestAbs < eps) {
                continue;
            }

            double[] tmp = matrix[pivotRow];
            matrix[pivotRow] = matrix[bestRow];
            matrix[bestRow] = tmp;

            double pivot = matrix[pivotRow][col];
            for (int c = col; c <= variableCount; c++) {
                matrix[pivotRow][c] /= pivot;
            }

            for (int row = 0; row < rows; row++) {
                if (row == pivotRow) {
                    continue;
                }
                double factor = matrix[row][col];
                if (Math.abs(factor) < eps) {
                    continue;
                }
                for (int c = col; c <= variableCount; c++) {
                    matrix[row][c] -= factor * matrix[pivotRow][c];
                }
            }

            pivotCols[pivotCount++] = col;
            pivotRow++;
        }

        for (int row = 0; row < rows; row++) {
            boolean allZero = true;
            for (int col = 0; col < variableCount; col++) {
                if (Math.abs(matrix[row][col]) >= eps) {
                    allZero = false;
                    break;
                }
            }
            if (allZero && Math.abs(matrix[row][variableCount]) >= eps) {
                throw new IllegalStateException("Inconsistent statement system.");
            }
        }

        double[] solution = new double[variableCount];
        for (int i = 0; i < pivotCount; i++) {
            int col = pivotCols[i];
            solution[col] = matrix[i][variableCount];
        }
        return solution;
    }

    private record LinearEquation(int[] indices, double[] coefficients, double rhsX, double rhsY) {}

    public record Point(int x, int y){
        @Override
        public String toString() {
            return x + "," + y;
        }
    }

}
