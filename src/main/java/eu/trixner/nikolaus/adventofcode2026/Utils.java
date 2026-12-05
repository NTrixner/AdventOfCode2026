package eu.trixner.nikolaus.adventofcode2026;

import java.util.ArrayList;
import java.util.List;

public class Utils {
    public static <T> List<List<T>> getOrderedSetsUpToSize3(List<T> input) {
        List<List<T>> result = new ArrayList<>();

        // Generate permutations of size 1, 2, and 3
        for (int size = 1; size <= 3; size++) {
            backtrack(input, size, new ArrayList<>(), result);
        }
        return result;
    }

    private static <T> void backtrack(List<T> input, int targetSize,
                                      List<T> current, List<List<T>> result) {
        if (current.size() == targetSize) {
            result.add(new ArrayList<>(current));
            return;
        }

        // Always start at 0 so earlier elements can be picked after later ones
        for (int i = 0; i < input.size(); i++) {
            current.add(input.get(i));
            backtrack(input, targetSize, current, result);
            current.remove(current.size() - 1); // Backtrack
        }
    }

    public static char[][] toMatrix(String input) {
        String[] lines = input.lines().toArray(String[]::new);
        int height = lines.length;
        int width = 0;

        for (String line : lines) {
            width = Math.max(width, line.length());
        }

        char[][] result = new char[width][height];

        for (int y = 0; y < height; y++) {
            String line = lines[y];
            for (int x = 0; x < width; x++) {
                result[x][y] = x < line.length() ? line.charAt(x) : ' ';
            }
        }

        return result;
    }

    private Utils() {
        //Empty private constructor
    }
}
