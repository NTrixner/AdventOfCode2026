package eu.trixner.nikolaus.adventofcode2026.days;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Day2_FulminatingFarmland implements Runnable
{
    public static final String INPUT_FILE_PATH = "src/main/resources/fulminatingFarmland.txt";

    private static final String PATTERN = "roygbv";

    @Override
    public void run()
    {
        try (var lines = Files.lines(Path.of(INPUT_FILE_PATH)))
        {
            lines.forEach(line ->
            {
                System.out.println();
                System.out.println(line);
                measureDistance(line);
                rearrange(line);
            });
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    private static void rearrange(String line)
    {
        Map<Character, Long> counts = line.chars()
            .mapToObj(c -> (char) c)
            .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        Set<Character> remaining = new HashSet<>(counts.keySet());
        StringBuilder result = new StringBuilder(line.length());
        char current = 'r';

        while (!remaining.isEmpty())
        {
            if (remaining.remove(current))
            {
                result.repeat(current, counts.get(current).intValue());
            }

            char from = current;
            current = remaining.stream()
                .max(Comparator.comparingInt(c -> distance(from, c)))
                .orElse(Character.MIN_VALUE);
        }

        String rearranged = result.toString();
        System.out.println(rearranged);
        measureDistance(rearranged);
    }

    private static void measureDistance(String line)
    {
        int totalDistance = 0;
        char previous = 'r';

        for (char current : line.toCharArray())
        {
            totalDistance += distance(previous, current);
            previous = current;
        }

        System.out.println(totalDistance);
    }

    static int distance(int oldChar, int newChar)
    {
        int dist = PATTERN.indexOf((char) newChar) - PATTERN.indexOf((char) oldChar);
        if (dist <= 0)
        {
            dist += PATTERN.length();
        }
        return dist;
    }


}
