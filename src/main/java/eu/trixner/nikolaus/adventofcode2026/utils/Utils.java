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

    public static List<Point> findAll(char[][] board, List<Point> subset, char c)
    {
        List<Point> points = new ArrayList<>();
        for(Point p : subset){
            if(board[p.x()][p.y()] == c){
                points.add(p);
            }
        }
        return points;
    }

    public static boolean inBounds(char[][] matrix, int x, int y)
    {
        return x >= 0 && x < matrix.length && y >= 0 && y < matrix[x].length;
    }

    /**
     * Finds orthogonally connected groups of any of the given characters.
     * Coordinates follow matrix[x][y]; the matrix is not modified.
     */
    public static List<List<Point>> findBlobs(char[][] matrix, char[] inBlobChars)
    {
        boolean[] included = new boolean[Character.MAX_VALUE + 1];
        for (char c : inBlobChars)
        {
            included[c] = true;
        }
        boolean[][] visited = new boolean[matrix.length][];
        for (int x = 0; x < matrix.length; x++)
        {
            visited[x] = new boolean[matrix[x].length];
        }

        List<List<Point>> blobs = new ArrayList<>();
        int[] dx = {0, 1, 0, -1};
        int[] dy = {-1, 0, 1, 0};
        for (int x = 0; x < matrix.length; x++)
        {
            for (int y = 0; y < matrix[x].length; y++)
            {
                if (visited[x][y] || !included[matrix[x][y]])
                {
                    continue;
                }
                List<Point> blob = new ArrayList<>();
                blob.add(new Point(x, y));
                visited[x][y] = true;
                for (int i = 0; i < blob.size(); i++)
                {
                    Point point = blob.get(i);
                    for (int direction = 0; direction < 4; direction++)
                    {
                        int nx = point.x() + dx[direction];
                        int ny = point.y() + dy[direction];
                        if (nx >= 0 && nx < matrix.length && ny >= 0 && ny < matrix[nx].length
                            && !visited[nx][ny] && included[matrix[nx][ny]])
                        {
                            visited[nx][ny] = true;
                            blob.add(new Point(nx, ny));
                        }
                    }
                }
                blobs.add(blob);
            }
        }
        return blobs;
    }
}
