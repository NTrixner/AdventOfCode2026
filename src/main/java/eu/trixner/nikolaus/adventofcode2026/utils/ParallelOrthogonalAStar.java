package eu.trixner.nikolaus.adventofcode2026.utils;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class ParallelOrthogonalAStar
{
    private static final int[] DX = {0, 0, -1, 1};
    private static final int[] DY = {-1, 1, 0, 0};
    private static final char[] DIRECTIONS = {'U', 'D', 'L', 'R'};

    private final char[][] grid;
    private final List<Point> start;
    private final List<Point> end;
    private final char wallChar;

    private int[][] ids;
    private int cellCount;
    private int[] moves;
    private int[][] distances;
    private int[] initial;

    public ParallelOrthogonalAStar(char[][] grid, List<Point> start, List<Point> end, char wallChar)
    {
        this.grid = grid;
        this.start = start;
        this.end = end;
        this.wallChar = wallChar;
    }

    /**
     * Returns a shortest shared instruction sequence taking start[i] to end[i], using grid[x][y] coordinates.
     * Walls and grid boundaries keep an agent in place; agents do not block each other.
     * Reaching a goal does not stop an agent from moving on later instructions.
     * In this string, "U" stands for up, "D" for down, "L" for left, and "R" for right.
     * If no path exists, returns an empty string.
     *
     * @return the movement string, or an empty string if no movement is needed or no path exists
     */
    public String solve()
    {
        getIdsAndMoves();

        distances = new int[start.size()][];
        initial = new int[start.size()];
        for (int agent = 0; agent < start.size(); agent++)
        {
            Point from = start.get(agent);
            Point to = end.get(agent);
            if (grid[from.x()][from.y()] == wallChar || grid[to.x()][to.y()] == wallChar)
            {
                return "";
            }
            initial[agent] = ids[from.x()][from.y()];
            distances[agent] = distancesTo(ids[to.x()][to.y()], moves);
            if (distances[agent][initial[agent]] < 0)
            {
                return "";
            }
        }

        PriorityQueue<Node> open = new PriorityQueue<>(
            Comparator.comparingLong(Node::estimate)
                .thenComparing(Comparator.comparingInt(Node::distance).reversed()));
        StateTable best = new StateTable();
        Node first = new Node(initial, hash(initial), 0, heuristic(initial, distances), null, '\0');
        best.put(first);
        open.add(first);
        int[] next = new int[initial.length];
        while (!open.isEmpty())
        {
            Node current = open.remove();
            if (best.get(current.positions(), current.hash()) != current)
            {
                continue;
            }
            if (current.estimate() == current.distance())
            {
                StringBuilder path = new StringBuilder(current.distance());
                for (Node node = current; node.previous() != null; node = node.previous())
                {
                    path.append(node.instruction());
                }
                return path.reverse().toString();
            }
            for (int direction = 0; direction < 4; direction++)
            {
                for (int agent = 0; agent < initial.length; agent++)
                {
                    next[agent] = moves[4 * current.positions()[agent] + direction];
                }
                int distance = current.distance() + 1;
                int hash = hash(next);
                Node known = best.get(next, hash);
                if (known == null || distance < known.distance())
                {
                    Node node = new Node(next.clone(), hash, distance, (long) distance + heuristic(next, distances),
                        current, DIRECTIONS[direction]);
                    best.put(node);
                    open.add(node);
                }
            }
        }
        return "";
    }

    private void getIdsAndMoves()
    {
        ids = new int[grid.length][];
        cellCount = 0;
        for (int x = 0; x < grid.length; x++)
        {
            ids[x] = new int[grid[x].length];
            Arrays.fill(ids[x], -1);
            for (int y = 0; y < grid[x].length; y++)
            {
                if (grid[x][y] != wallChar)
                {
                    ids[x][y] = cellCount++;
                }
            }
        }
        moves = new int[4 * cellCount];
        for (int x = 0; x < grid.length; x++)
        {
            for (int y = 0; y < grid[x].length; y++)
            {
                int cell = ids[x][y];
                if (cell < 0)
                {
                    continue;
                }
                for (int direction = 0; direction < 4; direction++)
                {
                    int nx = x + DX[direction];
                    int ny = y + DY[direction];
                    int next = inBounds(nx, ny) ? ids[nx][ny] : -1;
                    moves[4 * cell + direction] = next >= 0 ? next : cell;
                }
            }
        }
    }

    private boolean inBounds(int x, int y)
    {
        return x >= 0 && x < grid.length && y >= 0 && y < grid[x].length;
    }

    private int[] distancesTo(int goal, int[] moves)
    {
        int[] distances = new int[moves.length / 4];
        Arrays.fill(distances, -1);
        int[] pending = new int[distances.length];
        int read = 0;
        int write = 0;
        pending[write++] = goal;
        distances[goal] = 0;
        while (read < write)
        {
            int current = pending[read++];
            for (int direction = 0; direction < 4; direction++)
            {
                int next = moves[4 * current + direction];
                if (distances[next] < 0)
                {
                    distances[next] = distances[current] + 1;
                    pending[write++] = next;
                }
            }
        }
        return distances;
    }

    private int heuristic(int[] positions, int[][] distances)
    {
        // A shared instruction can reduce each individual shortest distance by at most one.
        int longest = 0;
        for (int agent = 0; agent < positions.length; agent++)
        {
            longest = Math.max(longest, distances[agent][positions[agent]]);
        }
        return longest;
    }

    private static int hash(int[] positions)
    {
        int hash = 0x811c9dc5;
        for (int position : positions)
        {
            hash = (hash ^ position) * 0x01000193;
        }
        hash ^= hash >>> 16;
        hash *= 0x85ebca6b;
        return hash ^ (hash >>> 13);
    }

    /**
     * Open addressing avoids map-entry allocations and compares primitive positions only on hash collisions.
     * Stored position arrays are immutable; candidate lookups reuse a scratch array.
     */
    private static final class StateTable
    {
        private Node[] entries = new Node[1024];
        private int size;

        private Node get(int[] positions, int hash)
        {
            int slot = hash & (entries.length - 1);
            while (entries[slot] != null)
            {
                Node node = entries[slot];
                if (node.hash() == hash && Arrays.equals(node.positions(), positions))
                {
                    return node;
                }
                slot = (slot + 1) & (entries.length - 1);
            }
            return null;
        }

        private void put(Node node)
        {
            if (size >= entries.length * 2 / 3)
            {
                Node[] old = entries;
                entries = new Node[2 * old.length];
                size = 0;
                for (Node entry : old)
                {
                    if (entry != null)
                    {
                        put(entry);
                    }
                }
            }
            int slot = node.hash() & (entries.length - 1);
            while (entries[slot] != null)
            {
                Node entry = entries[slot];
                if (entry.hash() == node.hash() && Arrays.equals(entry.positions(), node.positions()))
                {
                    entries[slot] = node;
                    return;
                }
                slot = (slot + 1) & (entries.length - 1);
            }
            entries[slot] = node;
            size++;
        }
    }

    private record Node(int[] positions, int hash, int distance, long estimate, Node previous, char instruction)
    {
    }
}
