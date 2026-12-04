package eu.trixner.nikolaus.adventofcode2026;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Day3_FoggyForest implements Runnable
{
    public static final String INPUT_FILE_PATH = "src/main/resources/foggyForest.txt";

    @Override
    public void run()
    {
        try
        {
            String s = Files.readString(Path.of(INPUT_FILE_PATH));
            char[][] matrix = Utils.toMatrix(s);
            Set<Point> trees = new HashSet<>();

            for (int x = 0; x < matrix.length; x++)
            {
                for (int y = 0; y < matrix[x].length; y++)
                {
                    if (matrix[x][y] == '#')
                    {
                        trees.add(new Point(x, y));
                    }
                }
            }

            System.out.println(countAlignedSquares(trees));
            System.out.println(countAllSquares(trees));
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    private static long countAllSquares(Set<Point> trees)
    {
        List<Point> points = new ArrayList<>(trees);
        long count = 0;

        for (int i = 0; i < points.size(); i++)
        {
            Point a = points.get(i);
            for (int j = i + 1; j < points.size(); j++)
            {
                Point b = points.get(j);
                int dx = b.x() - a.x();
                int dy = b.y() - a.y();

                // rotate (dx,dy) by +90: (-dy, dx)
                Point c1 = new Point(a.x() - dy, a.y() + dx);
                Point d1 = new Point(b.x() - dy, b.y() + dx);
                if (trees.contains(c1) && trees.contains(d1))
                {
                    count++;
                }

                // rotate by -90: (dy, -dx)
                Point c2 = new Point(a.x() + dy, a.y() - dx);
                Point d2 = new Point(b.x() + dy, b.y() - dx);
                if (trees.contains(c2) && trees.contains(d2))
                {
                    count++;
                }
            }
        }

        // Every square is found once per side.
        return count / 4;
    }

    private static long countAlignedSquares(Set<Point> trees)
    {
        List<Point> points = new ArrayList<>(trees);
        long count = 0;

        for (int i = 0; i < points.size(); i++)
        {
            Point a = points.get(i);
            for (int j = i + 1; j < points.size(); j++)
            {
                Point b = points.get(j);

                if (a.y() != b.y())
                {
                    continue;
                }

                int leftX = Math.min(a.x(), b.x());
                int rightX = Math.max(a.x(), b.x());
                int y = a.y();
                int sideLength = rightX - leftX;

                // Check both directions; each square is found twice (top + bottom edge).
                Point upLeft = new Point(leftX, y - sideLength);
                Point upRight = new Point(rightX, y - sideLength);
                if (trees.contains(upLeft) && trees.contains(upRight))
                {
                    count++;
                }

                Point downLeft = new Point(leftX, y + sideLength);
                Point downRight = new Point(rightX, y + sideLength);
                if (trees.contains(downLeft) && trees.contains(downRight))
                {
                    count++;
                }
            }
        }
        // Every square is found twice (top + bottom edge).
        return count / 2;
    }

    private record Point(int x, int y)
    {
        @Override
        public boolean equals(Object o)
        {
            if (o == null || getClass() != o.getClass())
            {
                return false;
            }
            Point point = (Point) o;
            return x == point.x && y == point.y;
        }

        @Override
        public int hashCode()
        {
            return 31 * x + y;
        }
    }
}
