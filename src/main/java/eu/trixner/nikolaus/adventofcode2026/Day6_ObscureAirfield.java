package eu.trixner.nikolaus.adventofcode2026;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Day6_ObscureAirfield implements Runnable {

    public static final String INPUT_FILE_PATH = "src/main/resources/obscureAirfield.txt";

    @Override
    public void run() {
        try {
            List<String> lines = Files.readAllLines(Path.of(INPUT_FILE_PATH));
            Graph graph = Graph.fromLines(lines);
            System.out.println(graph.findMiddle());
            graph.orient();
            System.out.println(graph.lights[2026].coordinates);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    
    public static final class Graph {
        public Light[] lights;
        public Light[][] lightsOriented;

        public static Graph fromLines(List<String> lines) {
            List<int[]> parsedConnections = new ArrayList<>();
            int maxId = 0;

            for (String line : lines) {
                if (line == null || line.isBlank()) {
                    continue;
                }

                String[] parts = line.trim().split("-", 2);
                int id = Integer.parseInt(parts[0].trim());
                maxId = Math.max(maxId, id);

                String[] targets = parts.length > 1 && !parts[1].isBlank()
                        ? parts[1].split(",")
                        : new String[0];

                int[] edge = new int[targets.length + 1];
                edge[0] = id;
                for (int i = 0; i < targets.length; i++) {
                    int target = Integer.parseInt(targets[i].trim());
                    edge[i + 1] = target;
                    maxId = Math.max(maxId, target);
                }
                parsedConnections.add(edge);
            }

            Graph graph = new Graph();
            graph.lights = new Light[maxId + 1];
            @SuppressWarnings("unchecked")
            Set<Integer>[] adjacency = new Set[maxId + 1];

            for (int[] edge : parsedConnections) {
                int from = edge[0];
                ensureAdjacencySet(adjacency, from);
                for (int i = 1; i < edge.length; i++) {
                    int to = edge[i];
                    ensureAdjacencySet(adjacency, to);
                    adjacency[from].add(to);
                    adjacency[to].add(from);
                }
            }

            for (int id = 1; id <= maxId; id++) {
                if (adjacency[id] == null) {
                    continue;
                }

                Light light = new Light();
                light.id = id;
                light.connections = adjacency[id].stream().mapToInt(Integer::intValue).sorted().toArray();
                light.distances = new int[maxId + 1];
                Arrays.fill(light.distances, -1);
                graph.lights[id] = light;
            }

            return graph;
        }
        
        private static void ensureAdjacencySet(Set<Integer>[] adjacency, int id) {
            if (adjacency[id] == null) {
                adjacency[id] = new HashSet<>();
            }
        }

        public int findMiddle() {
            int[] corners = findCorners();
            populateDistances(corners);
            if (corners.length == 0) {
                throw new IllegalStateException("No corners found.");
            }

            return Arrays.stream(lights)
                    .skip(1)
                    .filter(l -> l != null)
                    .filter(l -> {
                        int expected = lights[corners[0]].distances[l.id];
                        return expected != -1
                                && Arrays.stream(corners).allMatch(corner -> lights[corner].distances[l.id] == expected);
                    })
                    .mapToInt(l -> l.id)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("No middle light found."));
        }

        private void populateDistances(int[] points) {
            for (int point : points) {
                Arrays.fill(lights[point].distances, -1);
                bfsDistances(lights[point]);
            }
        }
        
        private void bfsDistances(Light source) {
            ArrayDeque<Integer> queue = new ArrayDeque<>();
            source.distances[source.id] = 0;
            queue.add(source.id);

            while (!queue.isEmpty()) {
                int current = queue.removeFirst();
                int currentDistance = source.distances[current];
                Light currentLight = lights[current];

                for (int neighbor : currentLight.connections) {
                    if (source.distances[neighbor] != -1) {
                        continue;
                    }

                    source.distances[neighbor] = currentDistance + 1;
                    queue.addLast(neighbor);
                }
            }
        }

        public int[] findCorners() {
            return Arrays.stream(lights)                    
                    .skip(1)
                    .filter(l -> l != null)
                    .filter(l -> l.connections.length == 2)
                    .mapToInt(l -> l.id)
                    .toArray();
        }

        public void orient() {
            lightsOriented = new Light[lights.length][lights.length];
            lights[1].coordinates = new Point(47, 30);
            lightsOriented[47][30] = lights[1];
            lights[2].coordinates = new Point(29, 59);
            lightsOriented[29][59] = lights[2];
            lights[3].coordinates = new Point(56, 35);
            lightsOriented[56][35] = lights[3];

            Point anchor1 = lights[1].coordinates;
            Point anchor2 = lights[2].coordinates;
            Point anchor3 = lights[3].coordinates;
            populateDistances(new int[] {1, 2, 3});
            boolean progress;
            do {
                progress = false;
                for (Light light : lights) {
                    if (light == null || light.coordinates != null) {
                        continue;
                    }

                    int d1 = lights[1].distances[light.id];
                    int d2 = lights[2].distances[light.id];
                    int d3 = lights[3].distances[light.id];
                    if (d1 == -1 || d2 == -1 || d3 == -1) {
                        throw new IllegalStateException("Light " + light.id + " is not reachable from all anchors.");
                    }

                    List<Point> candidates = findCoordinates(anchor1, d1, anchor2, d2, anchor3, d3);
                    List<Point> valid = candidates.stream()
                            .filter(point -> matchesOrientedNeighbors(light, point))
                            .toList();

                    if (valid.size() == 1) {
                        placeLight(light, valid.getFirst());
                        progress = true;
                    }
                }
            } while (progress);

            for (Light light : lights) {
                if (light != null && light.coordinates == null) {
                    throw new IllegalStateException("Could not uniquely orient light " + light.id);
                }
            }
        }

        private List<Point> findCoordinates(Point anchor1, int d1, Point anchor2, int d2, Point anchor3, int d3) {
            List<Point> matches = new ArrayList<>();

            for (int dx = -d1; dx <= d1; dx++) {
                int x = anchor1.x() + dx;
                int remaining = d1 - Math.abs(dx);
                int yTop = anchor1.y() + remaining;
                int yBottom = anchor1.y() - remaining;

                considerCandidate(x, yTop, anchor2, d2, anchor3, d3, matches);
                if (yBottom != yTop) {
                    considerCandidate(x, yBottom, anchor2, d2, anchor3, d3, matches);
                }
            }

            return matches;
        }

        private void considerCandidate(
                int x, int y,
                Point anchor2, int d2,
                Point anchor3, int d3,
                List<Point> matches
        ) {
            if (x < 0 || y < 0 || x >= lightsOriented.length || y >= lightsOriented[0].length) {
                return;
            }
            if (manhattan(x, y, anchor2) != d2 || manhattan(x, y, anchor3) != d3) {
                return;
            }
            matches.add(new Point(x, y));
        }

        private int manhattan(int x, int y, Point point) {
            return Math.abs(x - point.x()) + Math.abs(y - point.y());
        }

        private boolean matchesOrientedNeighbors(Light light, Point candidate) {
            Light occupied = lightsOriented[candidate.x()][candidate.y()];
            if (occupied != null && occupied.id != light.id) {
                return false;
            }

            for (int neighborId : light.connections) {
                Light neighbor = lights[neighborId];
                if (neighbor == null || neighbor.coordinates == null) {
                    continue;
                }

                if (manhattan(candidate.x(), candidate.y(), neighbor.coordinates) != 1) {
                    return false;
                }
            }
            return true;
        }

        private void placeLight(Light light, Point point) {
            Light current = lightsOriented[point.x()][point.y()];
            if (current != null && current.id != light.id) {
                throw new IllegalStateException("Coordinate collision between " + current.id + " and " + light.id);
            }
            light.coordinates = point;
            lightsOriented[point.x()][point.y()] = light;
        }
    }
    
    public static final class Light {
        public int id;
        public int[] connections;
        public int[] distances;
        public Point coordinates;
    }
    
    public record Point(int x, int y){
        @Override
        public String toString() {
            return x + "," + y;
        }
    }
}
