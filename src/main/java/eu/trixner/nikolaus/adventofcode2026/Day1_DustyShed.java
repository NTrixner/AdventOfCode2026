package eu.trixner.nikolaus.adventofcode2026;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day1_DustyShed {
    public static void main(String[] args) throws IOException {
        HashMap<Integer, Integer> items = new HashMap<>();
        Files.lines(Path.of("src/main/resources/dustyShed1.txt"))
                .forEach(line -> {
                    Integer item = Integer.parseInt(line.trim());
                    if (items.containsKey(item)) {
                        items.put(item, items.get(item) + 1);
                    } else {
                        items.put(item, 1);
                    }
                });
        List<Map.Entry<Integer, Integer>> list = items.entrySet()
                .stream()
                .sorted(Comparator.comparing(Map.Entry::getValue, Comparator.reverseOrder()))
                .toList();
        int val2 = list.get(1).getKey();
        int val1 = list.get(0).getKey();
        int val3 = list.get(2).getKey();

        System.out.println(val1 * val2 * val3);
    }
}
