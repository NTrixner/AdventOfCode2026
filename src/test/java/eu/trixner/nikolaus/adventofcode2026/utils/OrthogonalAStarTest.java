package eu.trixner.nikolaus.adventofcode2026.utils;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Random;

public class OrthogonalAStarTest
{
    private static final int[] DX = {0, 0, -1, 1};
    private static final int[] DY = {-1, 1, 0, 0};

    public static void main(String[] args)
    {
        check(new char[][]{{'.'}, {'.'}, {'.'}}, new Point(0, 0), new Point(2, 0), 2);
        check(new char[][]{{'.', '.', '.'}}, new Point(0, 2), new Point(0, 0), 2);
        check(new char[][]{{'.', '.'}, {'#', '.'}, {'.', '.'}},
            new Point(0, 0), new Point(2, 0), 4);
        check(new char[][]{{'.', '#'}, {'#', '.'}}, new Point(0, 0), new Point(1, 1), -1);
        check(new char[][]{{'.'}}, new Point(0, 0), new Point(0, 0), 0);
        check(new char[][]{{'#'}, {'.'}}, new Point(0, 0), new Point(1, 0), -1);
        check(new char[][]{{'.'}, {'#'}}, new Point(0, 0), new Point(1, 0), -1);
        check(new char[][]{{'.', '.'}, {'.'}, {'.', '.'}}, new Point(0, 1), new Point(2, 1), 4);

        Random random = new Random(10);
        for (int sample = 0; sample < 1000; sample++)
        {
            char[][] grid = new char[12][8];
            for (char[] column : grid)
            {
                for (int y = 0; y < column.length; y++)
                {
                    column[y] = random.nextInt(4) == 0 ? '#' : '.';
                }
            }
            Point start = new Point(random.nextInt(12), random.nextInt(8));
            Point end = new Point(random.nextInt(12), random.nextInt(8));
            check(grid, start, end, shortestDistance(grid, start, end));
        }
        System.out.println("Orthogonal A* checks passed");
    }

    private static void check(char[][] grid, Point start, Point end, int expected)
    {
        char[][] original = Arrays.stream(grid).map(char[]::clone).toArray(char[][]::new);
        OrthogonalAStar solver = new OrthogonalAStar(grid, start, end, '#');
        String path = solver.solve();
        if (path.length() != Math.max(0, expected) || !solver.solve().equals(path))
        {
            throw new AssertionError("Unexpected path: " + path + ", expected distance: " + expected);
        }
        Point current = start;
        for (char step : path.toCharArray())
        {
            int direction = "UDLR".indexOf(step);
            if (direction < 0)
            {
                throw new AssertionError("Invalid direction: " + step);
            }
            current = new Point(current.x() + DX[direction], current.y() + DY[direction]);
            if (!walkable(grid, current.x(), current.y()))
            {
                throw new AssertionError("Path leaves traversable cells");
            }
        }
        if (expected >= 0 && !current.equals(end))
        {
            throw new AssertionError("Path does not reach destination");
        }
        if (!Arrays.deepEquals(grid, original))
        {
            throw new AssertionError("Grid modified");
        }
    }

    private static int shortestDistance(char[][] grid, Point start, Point end)
    {
        if (!walkable(grid, start.x(), start.y()) || !walkable(grid, end.x(), end.y()))
        {
            return -1;
        }
        int[][] distance = new int[grid.length][];
        for (int x = 0; x < grid.length; x++)
        {
            distance[x] = new int[grid[x].length];
            Arrays.fill(distance[x], -1);
        }
        ArrayDeque<Point> queue = new ArrayDeque<>();
        queue.add(start);
        distance[start.x()][start.y()] = 0;
        while (!queue.isEmpty())
        {
            Point current = queue.remove();
            if (current.equals(end))
            {
                return distance[current.x()][current.y()];
            }
            for (int direction = 0; direction < 4; direction++)
            {
                int x = current.x() + DX[direction];
                int y = current.y() + DY[direction];
                if (walkable(grid, x, y) && distance[x][y] == -1)
                {
                    distance[x][y] = distance[current.x()][current.y()] + 1;
                    queue.add(new Point(x, y));
                }
            }
        }
        return -1;
    }

    private static boolean walkable(char[][] grid, int x, int y)
    {
        return x >= 0 && x < grid.length && y >= 0 && y < grid[x].length && grid[x][y] != '#';
    }
}
