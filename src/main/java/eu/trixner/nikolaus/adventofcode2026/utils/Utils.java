package eu.trixner.nikolaus.adventofcode2026.utils;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class Utils
{

    public static char[][] toMatrix(String input)
    {
        String[] lines = input.lines().toArray(String[]::new);
        int height = lines.length;
        int width = 0;

        for (String line : lines)
        {
            width = Math.max(width, line.length());
        }

        char[][] result = new char[width][height];

        for (int y = 0; y < height; y++)
        {
            String line = lines[y];
            for (int x = 0; x < width; x++)
            {
                result[x][y] = x < line.length() ? line.charAt(x) : ' ';
            }
        }

        return result;
    }

    public static String toString(char[][] matrix)
    {
        StringBuilder result = new StringBuilder();
        for (int y = 0; y < matrix[0].length; y++)
        {
            for (char[] chars : matrix)
            {
                result.append(chars[y]);
            }
            result.append('\n');
        }
        return result.toString();
    }

    public static long sum0ToN(long n)
    {
        // return ((n+1) * n) / 2;
        return BigInteger.valueOf(n)
            .multiply(BigInteger.valueOf(n + 1))
            .divide(BigInteger.valueOf(2))
            .longValueExact();
    }

    private Utils()
    {
        //Empty private constructor
    }

    public static List<Point> findAll(char[][] board, char c)
    {
        List<Point> points = new ArrayList<>();
        for(int x = 0; x < board.length; x++){
            for(int y = 0; y < board[0].length; y++){
                if(board[x][y] == c){
                    points.add(new Point(x, y));
                }
            }
        }
        return points;
    }
}
