package eu.trixner.nikolaus.adventofcode2026.utils;

import java.util.List;

public final class LinearEquationSolver {
    private static final double EPSILON = 1e-9;

    public static double[] solve(int variableCount, List<Equation> equations) {
        int rows = equations.size();
        double[][] matrix = new double[rows][variableCount + 1];

        for (int row = 0; row < rows; row++) {
            Equation equation = equations.get(row);
            for (int i = 0; i < equation.indices.length; i++) {
                matrix[row][equation.indices[i]] = equation.coefficients[i];
            }
            matrix[row][variableCount] = equation.rhs;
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

    private LinearEquationSolver() {
        //Empty private constructor
    }
}
