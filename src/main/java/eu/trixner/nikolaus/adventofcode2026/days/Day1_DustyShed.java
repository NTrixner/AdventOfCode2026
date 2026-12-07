package eu.trixner.nikolaus.adventofcode2026.days;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalLong;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day1_DustyShed implements Runnable
{
    public static final String INPUT_FILE_PATH = "src/main/resources/dustyShed.txt";

    @Override
    public void run()
    {
        try
        {
            HashMap<Integer, Long> items = countIntLines();
            Stream<Map.Entry<Integer, Long>> maxVals = findFirstVals(items, 3, true);
            multiplyKeys(maxVals).ifPresent(System.out::println);

            Stream<Map.Entry<Integer, Long>> minVals = findFirstVals(items, 3, false);
            multiplyKeys(minVals).ifPresent(System.out::println);
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    private static OptionalLong multiplyKeys(Stream<Map.Entry<Integer, Long>> vals)
    {
        return vals.mapToLong(Map.Entry::getKey)
            .reduce((left, right) -> left * right);
    }

    private static Stream<Map.Entry<Integer, Long>> findFirstVals(HashMap<Integer, Long> items, int limit,
        boolean reverse)
    {
        Comparator<Long> comp = reverse ? Comparator.reverseOrder() : Comparator.naturalOrder();
        return items.entrySet()
            .stream()
            .sorted(Map.Entry.comparingByValue(comp))
            .limit(limit);
    }

    private static HashMap<Integer, Long> countIntLines() throws IOException
    {
        try (Stream<String> lines = Files.lines(Path.of(INPUT_FILE_PATH)))
        {
            return lines.map(String::trim)
                .map(Integer::parseInt)
                .collect(Collectors.groupingBy(number -> number, HashMap::new, Collectors.counting()));

        }
    }

}
