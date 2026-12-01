package eu.trixner.nikolaus.adventofcode2026;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public class Day1_DustyShed {

    public static final String INPUT_FILE_PATH = "src/main/resources/dustyShed1.txt";

    static void main() throws IOException {
        HashMap<Integer, Integer> items = countIntLines();

        Stream<Map.Entry<Integer, Integer>> maxVals = findFirstVals(items, 3, true);
        multiplyKeys(maxVals).ifPresent(e -> System.out.println(e.getKey()));

        Stream<Map.Entry<Integer, Integer>> minVals = findFirstVals(items, 3, false);
        multiplyKeys(minVals).ifPresent(e -> System.out.println(e.getKey()));
    }

    private static Optional<Map.Entry<Integer, Integer>> multiplyKeys(Stream<Map.Entry<Integer, Integer>> vals) {
        return vals.reduce((entry1, entry2) -> Map.entry(entry1.getKey() * entry2.getKey(), 0));
    }

    private static <T extends Comparable<T>> Stream<Map.Entry<T, T>> findFirstVals(HashMap<T, T> items, int limit, boolean reverse) {
        Comparator<T> comp = reverse ? Comparator.reverseOrder() : Comparator.naturalOrder();
        return items.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByValue(comp))
                .limit(limit);
    }

    private static HashMap<Integer, Integer> countIntLines() throws IOException {
        HashMap<Integer, Integer> items = new HashMap<>();
        try (Stream<String> lines = Files.lines(Path.of(INPUT_FILE_PATH))) {
            lines.forEach(line -> {
                Integer item = Integer.parseInt(line.trim());
                if (!items.containsKey(item))
                    items.put(item, 0);
                items.put(item, items.get(item) + 1);
            });

        }
        return items;
    }
}
