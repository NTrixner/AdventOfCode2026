package eu.trixner.nikolaus.adventofcode2026.utils;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class ParallelOrthogonalAStarTest
{
    private static final int[] DX = {0, 0, -1, 1};
    private static final int[] DY = {-1, 1, 0, 0};

    public static void main(String[] args)
    {
        char[][] corridors = {{'.', '#', '.'}, {'.', '#', '.'}, {'.', '#', '.'}};
        check(corridors, List.of(new Point(0, 0), new Point(1, 2)),
            List.of(new Point(1, 0), new Point(1, 2)), 2);
        check(corridors, List.of(new Point(0, 0), new Point(1, 2)),
            List.of(new Point(1, 0), new Point(0, 2)), -1);
        check(corridors, List.of(new Point(0, 0)), List.of(new Point(2, 0)), 2);
        check(corridors, List.of(new Point(0, 0)), List.of(new Point(0, 2)), -1);
        check(corridors, List.of(new Point(0, 0)), List.of(new Point(0, 0)), 0);
        check(corridors, List.of(), List.of(), 0);
        check(corridors, List.of(new Point(0, 1)), List.of(new Point(0, 0)), -1);
        check(new char[][]{{'.', '#'}, {'#', '.'}},
            List.of(new Point(0, 0)), List.of(new Point(1, 1)), -1);
        check(corridors, List.of(new Point(0, 0), new Point(1, 0)),
            List.of(new Point(2, 0), new Point(2, 0)), 2);
        check(new char[][]{{'.', '.'}, {'.'}, {'.', '.'}},
            List.of(new Point(0, 1)), List.of(new Point(2, 1)), 4);

        char[][] longCorridor = new char[70][1];
        for (char[] column : longCorridor)
        {
            Arrays.fill(column, '.');
        }
        // Impossible ordering forces exhaustive search and multiple state-table resizes.
        check(longCorridor, List.of(new Point(0, 0), new Point(69, 0)),
            List.of(new Point(69, 0), new Point(0, 0)), -1);
        // State storage must not impose a packed-integer limit on the number of agents.
        check(corridors, java.util.Collections.nCopies(100, new Point(0, 0)),
            java.util.Collections.nCopies(100, new Point(2, 0)), 2);

        Random random = new Random(11);
        for (int sample = 0; sample < 500; sample++)
        {
            char[][] grid = new char[4][3];
            List<Point> available = new ArrayList<>();
            for (int x = 0; x < grid.length; x++)
            {
                for (int y = 0; y < grid[x].length; y++)
                {
                    grid[x][y] = random.nextInt(4) == 0 ? '#' : '.';
                    if (grid[x][y] == '.')
                    {
                        available.add(new Point(x, y));
                    }
                }
            }
            if (available.isEmpty())
            {
                continue;
            }
            List<Point> start = new ArrayList<>();
            List<Point> end = new ArrayList<>();
            for (int agent = 0; agent < 3; agent++)
            {
                start.add(available.get(random.nextInt(available.size())));
                end.add(available.get(random.nextInt(available.size())));
            }
            check(grid, start, end, shortestDistance(grid, start, end));
        }
        System.out.println("Parallel orthogonal A* checks passed");
    }

    private static void check(char[][] grid, List<Point> start, List<Point> end, int expected)
    {
        char[][] original = Arrays.stream(grid).map(char[]::clone).toArray(char[][]::new);
        ParallelOrthogonalAStar solver = new ParallelOrthogonalAStar(grid, start, end, '#');
        String path = solver.solve();
        if (path.length() != Math.max(0, expected) || !solver.solve().equals(path))
        {
            throw new AssertionError("Unexpected path: " + path + ", expected distance: " + expected);
        }
        List<Point> positions = start;
        for (char instruction : path.toCharArray())
        {
            int direction = "UDLR".indexOf(instruction);
            if (direction < 0)
            {
                throw new AssertionError("Invalid instruction");
            }
            positions = move(grid, positions, direction);
        }
        if (expected >= 0 && !positions.equals(end))
        {
            throw new AssertionError("Not all agents reached their targets");
        }
        if (!Arrays.deepEquals(grid, original))
        {
            throw new AssertionError("Grid modified");
        }
    }

    private static List<Point> move(char[][] grid, List<Point> positions, int direction)
    {
        List<Point> next = new ArrayList<>();
        for (Point position : positions)
        {
            int x = position.x() + DX[direction];
            int y = position.y() + DY[direction];
            next.add(x >= 0 && x < grid.length && y >= 0 && y < grid[x].length && grid[x][y] != '#'
                ? new Point(x, y) : position);
        }
        return List.copyOf(next);
    }

    private static int shortestDistance(char[][] grid, List<Point> start, List<Point> end)
    {
        Map<List<Point>, Integer> distances = new HashMap<>();
        ArrayDeque<List<Point>> pending = new ArrayDeque<>();
        distances.put(start, 0);
        pending.add(start);
        while (!pending.isEmpty())
        {
            List<Point> current = pending.remove();
            int distance = distances.get(current);
            if (current.equals(end))
            {
                return distance;
            }
            for (int direction = 0; direction < 4; direction++)
            {
                List<Point> next = move(grid, current, direction);
                if (distances.putIfAbsent(next, distance + 1) == null)
                {
                    pending.add(next);
                }
            }
        }
        return -1;
    }
}
