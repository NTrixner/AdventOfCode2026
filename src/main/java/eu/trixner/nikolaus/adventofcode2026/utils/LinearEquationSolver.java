package eu.trixner.nikolaus.adventofcode2026.utils;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.function.BiFunction;
import java.util.function.Function;

public final class LinearEquationSolver {
    private static final double EPSILON = 1e-9;

    public static double[] solve(int variableCount, List<Equation> equations) {
        int rows = equations.size();
        double[][] matrix = new double[rows][variableCount + 1];

        for (int row = 0; row < rows; row++) {
            Equation equation = equations.get(row);
            for (int i = 0; i < equation.indices().length; i++) {
                matrix[row][equation.indices()[i]] = equation.coefficients()[i];
            }
            matrix[row][variableCount] = equation.rhs();
        }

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
            if (bestAbs < EPSILON) {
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
                if (Math.abs(factor) < EPSILON) {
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
                if (Math.abs(matrix[row][col]) >= EPSILON) {
                    allZero = false;
                    break;
                }
            }
            if (allZero && Math.abs(matrix[row][variableCount]) >= EPSILON) {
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

    public record Equation(int[] indices, double[] coefficients, double rhs) {}
    
    public record PointEquation(int[] indices, double[] coefficients, Point rhs) {}

    public static <T> Map<String, Point> solvePointEquations(
            T source,
            Function<T, List<String>> collectVariableNames,
            BiFunction<T, Map<String, Integer>, List<PointEquation>> buildLinearEquations
    ) {
        List<String> variableNames = collectVariableNames.apply(source);
        Map<String, Integer> indexByName = new HashMap<>();
        for (int i = 0; i < variableNames.size(); i++) {
            indexByName.put(variableNames.get(i), i);
        }

        List<PointEquation> equations = buildLinearEquations.apply(source, indexByName);
        List<Equation> xEquations = equations.stream()
                .map(eq -> new Equation(eq.indices(), eq.coefficients(), eq.rhs().x()))
                .toList();
        List<Equation> yEquations = equations.stream()
                .map(eq -> new Equation(eq.indices(), eq.coefficients(), eq.rhs().y()))
                .toList();

        double[] xSolution = solve(variableNames.size(), xEquations);
        double[] ySolution = solve(variableNames.size(), yEquations);

        Map<String, Point> solved = new HashMap<>();
        for (int i = 0; i < variableNames.size(); i++) {
            solved.put(variableNames.get(i), new Point((int) Math.round(xSolution[i]), (int) Math.round(ySolution[i])));
        }
        return solved;
    }

    public static <T> Map<String, Double> solveEquations(
            T source,
            Function<T, List<String>> collectVariableNames,
            BiFunction<T, Map<String, Integer>, List<Equation>> buildLinearEquations
    ) {
        List<String> variableNames = collectVariableNames.apply(source);
        Map<String, Integer> indexByName = new HashMap<>();
        for (int i = 0; i < variableNames.size(); i++) {
            indexByName.put(variableNames.get(i), i);
        }

        List<Equation> equations = buildLinearEquations.apply(source, indexByName);

        Map<String, Double> solved = new HashMap<>();
        double[] solution = solve(variableNames.size(), equations);
        for (int i = 0; i < variableNames.size(); i++) {
            solved.put(variableNames.get(i), solution[i]);
        }
        return solved;
    }


    private LinearEquationSolver() {
        //Empty private constructor
    }
}
