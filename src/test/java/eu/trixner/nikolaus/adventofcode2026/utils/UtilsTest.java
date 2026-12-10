package eu.trixner.nikolaus.adventofcode2026.utils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UtilsTest
{
    public static void main(String[] args)
    {
        check(Utils.toMatrix("####\n#ab#\n#ba#\n####"), new char[]{'a', 'b'},
            Set.of(Set.of(new Point(1, 1), new Point(1, 2), new Point(2, 1), new Point(2, 2))));
        check(Utils.toMatrix("a#b"), new char[]{'a', 'b'},
            Set.of(Set.of(new Point(0, 0)), Set.of(new Point(2, 0))));
        check(Utils.toMatrix("a.\n.b"), new char[]{'a', 'b'},
            Set.of(Set.of(new Point(0, 0)), Set.of(new Point(1, 1))));
        check(Utils.toMatrix("axb"), new char[]{'a', 'b'},
            Set.of(Set.of(new Point(0, 0)), Set.of(new Point(2, 0))));
        check(Utils.toMatrix("aba"), new char[]{'a', 'a', 'b'},
            Set.of(Set.of(new Point(0, 0), new Point(1, 0), new Point(2, 0))));
        check(Utils.toMatrix("ab"), new char[0], Set.of());
        check(Utils.toMatrix("##"), new char[]{'a'}, Set.of());
        check(new char[0][], new char[]{'a'}, Set.of());
        check(new char[][]{{'a', 'b'}, {}, {'a'}}, new char[]{'a', 'b'},
            Set.of(Set.of(new Point(0, 0), new Point(0, 1)), Set.of(new Point(2, 0))));
        check(new char[][]{{'\uFFFF'}}, new char[]{'\uFFFF'}, Set.of(Set.of(new Point(0, 0))));
        System.out.println("Utils blob checks passed");
    }

    private static void check(char[][] board, char[] included, Set<Set<Point>> expected)
    {
        char[][] original = Arrays.stream(board).map(char[]::clone).toArray(char[][]::new);
        List<List<Point>> blobs = Utils.findBlobs(board, included);
        Set<Set<Point>> actual = new HashSet<>();
        for (List<Point> blob : blobs)
        {
            Set<Point> points = new HashSet<>(blob);
            if (points.size() != blob.size() || !actual.add(points))
            {
                throw new AssertionError("Duplicate points or blobs");
            }
        }
        if (!actual.equals(expected))
        {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
        if (!Arrays.deepEquals(board, original))
        {
            throw new AssertionError("Board was modified");
        }
    }
}
