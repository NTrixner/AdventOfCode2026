package eu.trixner.nikolaus.adventofcode2026.days;

import eu.trixner.nikolaus.adventofcode2026.utils.Point;
import eu.trixner.nikolaus.adventofcode2026.utils.Utils;
import io.arxila.javatuples.Pair;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class Day12_UnfathomableWorkshop implements Runnable{

    private static final String INPUT_FILE_PATH = "src/main/resources/unfathomableWorkshop.txt";

    @Override
    public void run() {
        try {
            List<String> lines = Files.readAllLines(Path.of(INPUT_FILE_PATH));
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
                    } else if(mundane == null && !roomLines.isEmpty()) {
                        mundane = Utils.toMatrix(String.join("\n", roomLines));
                    }
                } else {
                    roomLines.add(line);
                }
            }
            if(RoomName != 0) {
                rooms.put(RoomName, new Room(RoomName, recursive, mundane));
            }

            System.out.println();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static final class Room {
        private final char name;
        private final char[][] recursive;
        private final char[][] mundane;

        private final HashMap<Pair<Point, Point>, String> paths;

        public Room(char name, char[][] recursive, char[][] mundane) {
            this.name = name;
            this.recursive = recursive;
            this.mundane = mundane;
            this.paths = new HashMap<>();
        }

    }
}
