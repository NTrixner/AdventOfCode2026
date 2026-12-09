package eu.trixner.nikolaus.adventofcode2026.days;

import eu.trixner.nikolaus.adventofcode2026.utils.Utils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class Day9_PeacefulParlor implements Runnable
{

    public static final String INPUT_FILE_PATH = "src/main/resources/peacefulParlor.txt";

    @Override
    public void run()
    {
        try
        {
            char[][] board = Utils.toMatrix(Files.readString(Path.of(INPUT_FILE_PATH)));
            boolean progress;
            do
            {
                progress = tryConnect(board);
            } while (progress);
            System.out.println(Utils.toString(board));
            System.out.println(calcCosts(board));

            slitherLink(board);
            System.out.println(Utils.toString(board));
            System.out.println(calcCosts(board));
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    /**
     * Fills every non-blocked cell with one loop; input has exactly one solution.
     */
    private void slitherLink(char[][] board)
    {
        PipeSolver solver = new PipeSolver(board);
        if (!solver.initialize(board) || !solver.solve())
        {
            throw new IllegalStateException("No single-loop solution");
        }
        for (int x = 0; x < board.length; x++)
        {
            for (int y = 0; y < board[x].length; y++)
            {
                if (board[x][y] != '#')
                {
                    int cell = x * board[0].length + y;
                    int mask = 0;
                    for (int direction = 0; direction < 4; direction++)
                    {
                        int edge = solver.edges[4 * cell + direction];
                        if (edge >= 0 && solver.state[edge] == 1)
                        {
                            mask |= 1 << direction;
                        }
                    }
                    board[x][y] = shape(mask);
                }
            }
        }
    }

    private static final class PipeSolver
    {
        private final int[] edges;
        private final int[] first;
        private final int[] second;
        private final byte[] state;
        private final int[] on;
        private final int[] unknown;
        private final int[] parent;
        private final int[] size;
        private final int[] unionChild;
        private final int[] trail;
        private final int[] pending;
        private int pendingRead;
        private int pendingWrite;
        private int edgeCount;
        private int trailSize;
        private int activeCells;

        private PipeSolver(char[][] board)
        {
            int height = board[0].length;
            int cells = board.length * height;
            edges = new int[4 * cells];
            first = new int[2 * cells];
            second = new int[2 * cells];
            state = new byte[2 * cells];
            on = new int[cells];
            unknown = new int[cells];
            parent = new int[cells];
            size = new int[cells];
            unionChild = new int[2 * cells];
            trail = new int[2 * cells];
            // Each edge queues two endpoints at most once between propagation passes.
            pending = new int[5 * cells];
            Arrays.fill(edges, -1);
            Arrays.fill(unionChild, -1);
            for (int cell = 0; cell < cells; cell++)
            {
                parent[cell] = cell;
                size[cell] = 1;
            }
            for (int x = 0; x < board.length; x++)
            {
                for (int y = 0; y < height; y++)
                {
                    if (board[x][y] == '#')
                    {
                        continue;
                    }
                    int cell = x * height + y;
                    activeCells++;
                    pending[pendingWrite++] = cell;
                    if (x + 1 < board.length && board[x + 1][y] != '#')
                    {
                        addEdge(cell, cell + height, 1);
                    }
                    if (y + 1 < height && board[x][y + 1] != '#')
                    {
                        addEdge(cell, cell + 1, 2);
                    }
                }
            }
        }

        private void addEdge(int a, int b, int direction)
        {
            // Both cells refer to the same edge, so their states cannot diverge.
            edges[4 * a + direction] = edgeCount;
            edges[4 * b + ((direction + 2) & 3)] = edgeCount;
            first[edgeCount] = a;
            second[edgeCount++] = b;
            unknown[a]++;
            unknown[b]++;
        }

        private boolean initialize(char[][] board)
        {
            for (int x = 0; x < board.length; x++)
            {
                for (int y = 0; y < board[x].length; y++)
                {
                    int mask = mask(board[x][y]);
                    if (mask == 0)
                    {
                        continue;
                    }
                    int cell = x * board[0].length + y;
                    for (int direction = 0; direction < 4; direction++)
                    {
                        int edge = edges[4 * cell + direction];
                        if (edge >= 0 && !setEdge(edge, (mask & (1 << direction)) != 0 ? (byte) 1 : (byte) -1))
                        {
                            return false;
                        }
                    }
                }
            }
            return true;
        }

        private int find(int cell)
        {
            // No path compression: each union must be reversible during backtracking.
            while (parent[cell] != cell)
            {
                cell = parent[cell];
            }
            return cell;
        }

        private boolean setEdge(int edge, byte value)
        {
            if (state[edge] != 0)
            {
                return state[edge] == value;
            }
            int a = first[edge];
            int b = second[edge];
            if (value == 1)
            {
                if (on[a] == 2 || on[b] == 2)
                {
                    return false;
                }
                int rootA = find(a);
                int rootB = find(b);
                if (rootA == rootB)
                {
                    if (size[rootA] != activeCells)
                    {
                        return false;
                    }
                }
                else
                {
                    if (size[rootA] < size[rootB])
                    {
                        int swap = rootA;
                        rootA = rootB;
                        rootB = swap;
                    }
                    parent[rootB] = rootA;
                    size[rootA] += size[rootB];
                    unionChild[edge] = rootB;
                }
                on[a]++;
                on[b]++;
            }
            state[edge] = value;
            unknown[a]--;
            unknown[b]--;
            trail[trailSize++] = edge;
            pending[pendingWrite++] = a;
            pending[pendingWrite++] = b;
            return true;
        }

        private boolean propagate()
        {
            while (pendingRead < pendingWrite)
            {
                int cell = pending[pendingRead++];
                if (on[cell] + unknown[cell] < 2)
                {
                    return false;
                }
                byte forced = on[cell] == 2 ? (byte) -1
                    : on[cell] + unknown[cell] == 2 ? (byte) 1 : 0;
                if (forced != 0)
                {
                    for (int direction = 0; direction < 4; direction++)
                    {
                        int edge = edges[4 * cell + direction];
                        if (edge >= 0 && state[edge] == 0 && !setEdge(edge, forced))
                        {
                            return false;
                        }
                    }
                }
            }
            pendingRead = pendingWrite = 0;
            return true;
        }

        private boolean solve()
        {
            if (!propagate())
            {
                return false;
            }
            int chosenCell = -1;
            for (int cell = 0; cell < on.length; cell++)
            {
                if (unknown[cell] > 0 && (chosenCell < 0
                    || on[cell] > on[chosenCell]
                    || (on[cell] == on[chosenCell] && unknown[cell] < unknown[chosenCell])))
                {
                    chosenCell = cell;
                    if (on[cell] == 1 && unknown[cell] == 2)
                    {
                        break;
                    }
                }
            }
            if (chosenCell < 0)
            {
                return true;
            }
            int chosenEdge = -1;
            for (int direction = 0; direction < 4; direction++)
            {
                int edge = edges[4 * chosenCell + direction];
                if (edge >= 0 && state[edge] == 0)
                {
                    chosenEdge = edge;
                    break;
                }
            }
            int checkpoint = trailSize;
            if (setEdge(chosenEdge, (byte) 1) && solve())
            {
                return true;
            }
            rollback(checkpoint);
            if (setEdge(chosenEdge, (byte) -1) && solve())
            {
                return true;
            }
            rollback(checkpoint);
            return false;
        }

        private void rollback(int checkpoint)
        {
            pendingRead = pendingWrite = 0;
            while (trailSize > checkpoint)
            {
                int edge = trail[--trailSize];
                int a = first[edge];
                int b = second[edge];
                if (state[edge] == 1)
                {
                    on[a]--;
                    on[b]--;
                    int child = unionChild[edge];
                    if (child >= 0)
                    {
                        size[parent[child]] -= size[child];
                        parent[child] = child;
                        unionChild[edge] = -1;
                    }
                }
                unknown[a]++;
                unknown[b]++;
                state[edge] = 0;
            }
        }
    }

    private boolean tryConnect(char[][] board)
    {
        boolean progress = false;
        for (int x = 0; x < board.length; x++)
        {
            for (int y = 0; y < board[x].length; y++)
            {
                if (board[x][y] == '.')
                {
                    int required = 0;
                    int available = 0;
                    for (int direction = 0; direction < 4; direction++)
                    {
                        int nx = x + DX[direction];
                        int ny = y + DY[direction];
                        if (nx < 0 || nx >= board.length || ny < 0 || ny >= board[x].length)
                        {
                            continue;
                        }
                        char neighbor = board[nx][ny];
                        if ((mask(neighbor) & (1 << ((direction + 2) & 3))) != 0)
                        {
                            required |= 1 << direction;
                            available |= 1 << direction;
                        }
                        else if (neighbor == '.')
                        {
                            available |= 1 << direction;
                        }
                    }
                    int forced = Integer.bitCount(required) == 2 ? required
                        : Integer.bitCount(available) == 2 ? available : 0;
                    if (forced != 0)
                    {
                        board[x][y] = shape(forced);
                        progress = true;
                    }
                }
            }
        }
        return progress;
    }

    private long calcCosts(char[][] board)
    {
        long costs = 0;
        for (int x = 0; x < board.length; x++)
        {
            for (int y = 0; y < board[0].length; y++)
            {
                int baseCost = switch (board[x][y])
                {
                    case '|' -> 2;
                    case '-' -> 3;
                    case 'F' -> 5;
                    case '7' -> 7;
                    case 'L' -> 11;
                    case 'J' -> 13;
                    default -> 0;
                };
                costs += (1 + y + 1000L * x) * baseCost;
            }
        }
        return costs;
    }

    private static final int[] DX = {0, 1, 0, -1};
    private static final int[] DY = {-1, 0, 1, 0};

    private static int mask(char shape)
    {
        // Bits are up, right, down, left.
        return switch (shape)
        {
            case '|' -> 5;
            case '-' -> 10;
            case 'F' -> 6;
            case '7' -> 12;
            case 'L' -> 3;
            case 'J' -> 9;
            default -> 0;
        };
    }

    private static char shape(int mask)
    {
        return switch (mask)
        {
            case 5 -> '|';
            case 10 -> '-';
            case 6 -> 'F';
            case 12 -> '7';
            case 3 -> 'L';
            case 9 -> 'J';
            default -> throw new IllegalStateException("Invalid pipe mask: " + mask);
        };
    }
}
