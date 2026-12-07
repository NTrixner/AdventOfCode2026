package eu.trixner.nikolaus.adventofcode2026.days;

import eu.trixner.nikolaus.adventofcode2026.utils.Point;
import eu.trixner.nikolaus.adventofcode2026.utils.Utils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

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
            List<Point> trees = new ArrayList<>();
            boolean[][] hasTree = new boolean[matrix.length][];

            for (int x = 0; x < matrix.length; x++)
            {
                hasTree[x] = new boolean[matrix[x].length];
                for (int y = 0; y < matrix[x].length; y++)
                {
                    if (matrix[x][y] == '#')
                    {
                        trees.add(new Point(x, y));
                        hasTree[x][y] = true;
                    }
                }
            }

            System.out.println(countAlignedSquares(trees, hasTree));
            System.out.println(countAllSquares(trees, hasTree));
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    private static long countAllSquares(List<Point> points, boolean[][] hasTree)
    {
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
                if (hasTree(hasTree, a.x() - dy, a.y() + dx)
                    && hasTree(hasTree, b.x() - dy, b.y() + dx))
                {
                    count++;
                }

                // rotate by -90: (dy, -dx)
                if (hasTree(hasTree, a.x() + dy, a.y() - dx)
                    && hasTree(hasTree, b.x() + dy, b.y() - dx))
                {
                    count++;
                }
            }
        }

        // Every square is found once per side.
        return count / 4;
    }

    private static long countAlignedSquares(List<Point> points, boolean[][] hasTree)
    {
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
                if (hasTree(hasTree, leftX, y - sideLength) && hasTree(hasTree, rightX, y - sideLength))
                {
                    count++;
                }

                if (hasTree(hasTree, leftX, y + sideLength) && hasTree(hasTree, rightX, y + sideLength))
                {
                    count++;
                }
            }
        }
        // Every square is found twice (top + bottom edge).
        return count / 2;
    }

    private static boolean hasTree(boolean[][] hasTree, int x, int y)
    {
        return x >= 0
            && x < hasTree.length
            && y >= 0
            && y < hasTree[x].length
            && hasTree[x][y];
    }
}
