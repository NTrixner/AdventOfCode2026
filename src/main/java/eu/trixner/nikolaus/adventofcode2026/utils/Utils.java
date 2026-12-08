package eu.trixner.nikolaus.adventofcode2026.utils;

import java.math.BigInteger;

public class Utils {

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

    public static long sum0ToN(long n) {
        // return ((n+1) * n) / 2;
        return BigInteger.valueOf(n)
                .multiply(BigInteger.valueOf(n + 1))
                .divide(BigInteger.valueOf(2))
                .longValueExact();
    }

    private Utils() {
        //Empty private constructor
    }
}
