package eu.trixner.nikolaus.adventofcode2026.days;

import eu.trixner.nikolaus.adventofcode2026.utils.OrthogonalAStar;
import eu.trixner.nikolaus.adventofcode2026.utils.Point;
import eu.trixner.nikolaus.adventofcode2026.utils.Utils;
import io.arxila.javatuples.Pair;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Day12_UnfathomableWorkshop implements Runnable{

    private static final String INPUT_FILE_PATH = "src/main/resources/unfathomableWorkshop.txt";
    private static final long INF = Long.MAX_VALUE / 4;
    private static final int LEFT = 0;
    private static final int RIGHT = 1;
    private static final int UP = 2;
    private static final int DOWN = 3;

    @Override
    public void run() {
        try {
            List<String> lines = Files.readAllLines(Path.of(INPUT_FILE_PATH));
            HashMap<Character, Room> rooms = readRooms(lines);

            System.out.println(shortestLeftRightPathSolveRecursion(rooms,  'T', 9));

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static HashMap<Character, Room> readRooms(List<String> lines) {
        char RoomName = 0;
        List<String> roomLines = new ArrayList<>();
        char[][] recursive = null;
        char[][] mundane = null;
        HashMap<Character, Room> rooms = new HashMap<>();
        for(String line : lines) {
            if(line.contains("Room")) {
                if(RoomName != 0) {
                    rooms.put(RoomName, new Room(RoomName, recursive, mundane));
                    roomLines.clear();
                    recursive = null;
                    mundane = null;
                }
                RoomName = line.charAt(line.indexOf('"') + 1);
            } else if(line.isEmpty()) {
                if(recursive == null && !roomLines.isEmpty()) {
                    recursive = Utils.toMatrix(String.join("\n", roomLines));
                    roomLines.clear();
                } else if(mundane == null && !roomLines.isEmpty()) {
                    mundane = Utils.toMatrix(String.join("\n", roomLines));
                    roomLines.clear();
                }
            } else {
                roomLines.add(line);
            }
        }
        if(mundane == null && !roomLines.isEmpty()) {
            mundane = Utils.toMatrix(String.join("\n", roomLines));
        }
        if(RoomName != 0) {
            rooms.put(RoomName, new Room(RoomName, recursive, mundane));
        }
        return rooms;
    }

    private long shortestLeftRightPathSolveRecursion(HashMap<Character, Room> rooms, char topLevelRoom, int recursionLevels) {
        HashMap<Character, long[][]> depthDistances = new HashMap<>();
        for (Room room : rooms.values()) {
            depthDistances.put(room.name, calculateMundaneSideDistances(room.mundane));
        }

        for (int level = 1; level <= recursionLevels; level++) {
            HashMap<Character, long[][]> next = new HashMap<>();
            for (Room room : rooms.values()) {
                next.put(room.name, calculateRecursiveSideDistances(room, depthDistances));
            }
            depthDistances = next;
        }

        long result = depthDistances.get(topLevelRoom)[LEFT][RIGHT];
        if (result >= INF) {
            throw new IllegalStateException("No left-right path found for room " + topLevelRoom + " at recursion " + recursionLevels);
        }
        return result;
    }

    private static long[][] calculateMundaneSideDistances(char[][] grid) {
        long[][] distances = new long[4][4];
        for (int from = 0; from < 4; from++) {
            for (int to = 0; to < 4; to++) {
                distances[from][to] = INF;
            }
        }

        Point[] sidePoints = sidePoints(grid.length, grid[0].length);
        for (int side = 0; side < 4; side++) {
            Point p = sidePoints[side];
            if (grid[p.x()][p.y()] != '#') {
                distances[side][side] = 0;
            }
        }

        for (int from = 0; from < 4; from++) {
            for (int to = 0; to < 4; to++) {
                if (from == to || distances[from][from] >= INF || distances[to][to] >= INF) {
                    continue;
                }
                OrthogonalAStar astar = new OrthogonalAStar(grid, sidePoints[from], sidePoints[to], '#');
                String path = astar.solve();
                if (!path.isEmpty()) {
                    distances[from][to] = path.length();
                }
            }
        }
        return distances;
    }

    private static long[][] calculateRecursiveSideDistances(Room room, HashMap<Character, long[][]> childDistancesByRoom) {
        int width = room.recursive.length;
        int height = room.recursive[0].length;
        int nodeCount = width * height * 4;
        List<List<Edge>> graph = new ArrayList<>(nodeCount);
        for (int i = 0; i < nodeCount; i++) {
            graph.add(new ArrayList<>());
        }

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                long[][] childDistances = childDistancesByRoom.get(room.recursive[x][y]);
                if (childDistances == null) {
                    throw new IllegalStateException("Unknown child room: " + room.recursive[x][y]);
                }

                for (int from = 0; from < 4; from++) {
                    if (childDistances[from][from] >= INF) {
                        continue;
                    }
                    for (int to = 0; to < 4; to++) {
                        if (from == to || childDistances[from][to] >= INF) {
                            continue;
                        }
                        addUndirectedEdge(graph, nodeId(x, y, from, height), nodeId(x, y, to, height), childDistances[from][to]);
                    }
                }
            }
        }

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                long[][] here = childDistancesByRoom.get(room.recursive[x][y]);
                if (x + 1 < width) {
                    long[][] right = childDistancesByRoom.get(room.recursive[x + 1][y]);
                    if (here[RIGHT][RIGHT] < INF && right[LEFT][LEFT] < INF) {
                        addUndirectedEdge(
                            graph,
                            nodeId(x, y, RIGHT, height),
                            nodeId(x + 1, y, LEFT, height),
                            1
                        );
                    }
                }
                if (y + 1 < height) {
                    long[][] down = childDistancesByRoom.get(room.recursive[x][y + 1]);
                    if (here[DOWN][DOWN] < INF && down[UP][UP] < INF) {
                        addUndirectedEdge(
                            graph,
                            nodeId(x, y, DOWN, height),
                            nodeId(x, y + 1, UP, height),
                            1
                        );
                    }
                }
            }
        }

        int centerX = width / 2;
        int centerY = height / 2;
        int[] parentSideNodes = new int[]{
            nodeId(0, centerY, LEFT, height),
            nodeId(width - 1, centerY, RIGHT, height),
            nodeId(centerX, 0, UP, height),
            nodeId(centerX, height - 1, DOWN, height)
        };

        long[][] result = new long[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                result[i][j] = INF;
            }
        }

        for (int side = 0; side < 4; side++) {
            int source = parentSideNodes[side];
            if (!isNodeAvailable(room, side, childDistancesByRoom)) {
                continue;
            }
            long[] shortest = dijkstra(graph, source);
            result[side][side] = 0;
            for (int other = 0; other < 4; other++) {
                long distance = shortest[parentSideNodes[other]];
                if (distance < result[side][other]) {
                    result[side][other] = distance;
                }
            }
        }
        return result;
    }

    private static boolean isNodeAvailable(Room room, int side, HashMap<Character, long[][]> childDistancesByRoom) {
        int width = room.recursive.length;
        int height = room.recursive[0].length;
        int centerX = width / 2;
        int centerY = height / 2;
        int x = switch (side) {
            case LEFT -> 0;
            case RIGHT -> width - 1;
            case UP, DOWN -> centerX;
            default -> throw new IllegalArgumentException("Invalid side: " + side);
        };
        int y = switch (side) {
            case UP -> 0;
            case DOWN -> height - 1;
            case LEFT, RIGHT -> centerY;
            default -> throw new IllegalArgumentException("Invalid side: " + side);
        };
        char childName = room.recursive[x][y];
        long[][] childDistances = childDistancesByRoom.get(childName);
        return childDistances != null && childDistances[side][side] < INF;
    }

    private static long[] dijkstra(List<List<Edge>> graph, int source) {
        long[] dist = new long[graph.size()];
        Arrays.fill(dist, INF);
        dist[source] = 0;

        PriorityQueue<State> pq = new PriorityQueue<>((a, b) -> Long.compare(a.distance, b.distance));
        pq.add(new State(source, 0));
        while (!pq.isEmpty()) {
            State current = pq.remove();
            if (current.distance != dist[current.node]) {
                continue;
            }
            for (Edge edge : graph.get(current.node)) {
                long candidate = current.distance + edge.weight;
                if (candidate < dist[edge.to]) {
                    dist[edge.to] = candidate;
                    pq.add(new State(edge.to, candidate));
                }
            }
        }
        return dist;
    }

    private static Point[] sidePoints(int width, int height) {
        int centerX = width / 2;
        int centerY = height / 2;
        return new Point[]{
            new Point(0, centerY),
            new Point(width - 1, centerY),
            new Point(centerX, 0),
            new Point(centerX, height - 1)
        };
    }

    private static int nodeId(int x, int y, int side, int height) {
        return ((x * height) + y) * 4 + side;
    }

    private static void addUndirectedEdge(List<List<Edge>> graph, int a, int b, long weight) {
        graph.get(a).add(new Edge(b, weight));
        graph.get(b).add(new Edge(a, weight));
    }

    private static final class Edge {
        private final int to;
        private final long weight;

        private Edge(int to, long weight) {
            this.to = to;
            this.weight = weight;
        }
    }

    private static final class State {
        private final int node;
        private final long distance;

        private State(int node, long distance) {
            this.node = node;
            this.distance = distance;
        }
    }

    private static final class Room {
        public final char name;
        public final char[][] recursive;
        public final char[][] mundane;


        public Room(char name, char[][] recursive, char[][] mundane) {
            this.name = name;
            this.recursive = recursive;
            this.mundane = mundane;
        }

    }
}
