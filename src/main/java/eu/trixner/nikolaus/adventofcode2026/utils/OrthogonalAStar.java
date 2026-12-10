package eu.trixner.nikolaus.adventofcode2026.utils;

import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

public class OrthogonalAStar
{
    private static final int[] DX = {0, 0, -1, 1};
    private static final int[] DY = {-1, 1, 0, 0};
    private static final char[] DIRECTIONS = {'U', 'D', 'L', 'R'};

    private final char[][] grid;
    private final Point start;
    private final Point end;
    private final char wallChar;

    public OrthogonalAStar(char[][] grid, Point start, Point end, char wallChar)
    {
        this.grid = grid;
        this.start = start;
        this.end = end;
        this.wallChar = wallChar;
    }

    /**
     * Returns a shortest path from start to end, using grid[x][y] coordinates.
     * In this string, "U" stands for up, "D" for down, "L" for left, and "R" for right.
     * If no path exists, returns an empty string.
     *
     * @return the movement string, or an empty string if no movement is needed or no path exists
     */
    public String solve()
    {
        if (!inBounds(start.x(), start.y()) || !inBounds(end.x(), end.y()))
        {
            throw new IllegalArgumentException("Start and end must be inside the grid");
        }
        if (grid[start.x()][start.y()] == wallChar || grid[end.x()][end.y()] == wallChar)
        {
            return "";
        }

        int[][] distances = new int[grid.length][];
        byte[][] previous = new byte[grid.length][];
        for (int x = 0; x < grid.length; x++)
        {
            distances[x] = new int[grid[x].length];
            previous[x] = new byte[grid[x].length];
            Arrays.fill(distances[x], Integer.MAX_VALUE);
        }
        PriorityQueue<Node> open = new PriorityQueue<>(
            Comparator.comparingLong(Node::estimate).thenComparingInt(Node::distance));
        distances[start.x()][start.y()] = 0;
        open.add(new Node(start.x(), start.y(), 0, heuristic(start.x(), start.y())));
        while (!open.isEmpty())
        {
            Node current = open.remove();
            int x = current.x();
            int y = current.y();
            if (current.distance() != distances[x][y])
            {
                continue;
            }
            if (x == end.x() && y == end.y())
            {
                StringBuilder path = new StringBuilder(current.distance());
                while (x != start.x() || y != start.y())
                {
                    int direction = previous[x][y];
                    path.append(DIRECTIONS[direction]);
                    x -= DX[direction];
                    y -= DY[direction];
                }
                return path.reverse().toString();
            }
            for (byte direction = 0; direction < 4; direction++)
            {
                int nx = x + DX[direction];
                int ny = y + DY[direction];
                int distance = current.distance() + 1;
                if (inBounds(nx, ny) && grid[nx][ny] != wallChar && distance < distances[nx][ny])
                {
                    distances[nx][ny] = distance;
                    previous[nx][ny] = direction;
                    open.add(new Node(nx, ny, distance, distance + heuristic(nx, ny)));
                }
            }
        }
        return "";
    }

    private boolean inBounds(int x, int y)
    {
        return x >= 0 && x < grid.length && y >= 0 && y < grid[x].length;
    }

    private long heuristic(int x, int y)
    {
        return Math.abs((long) x - end.x()) + Math.abs((long) y - end.y());
    }

    private record Node(int x, int y, int distance, long estimate)
    {
    }
}
