package eu.trixner.nikolaus.adventofcode2026;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day5_RhythmicFactory implements Runnable {

    public static final String INPUT_FILE_PATH = "src/main/resources/rhythmicFactory.txt";

    // Combined pattern with named capturing groups
    private static final Pattern TAG_PATTERN = Pattern.compile(
            "\\[(?:(?<append>\\d+)|\\*(?<mult>\\d+)|/(?<div>\\d+)|(?<repA>\\d+)->(?<repB>\\d+)|(?<oct>oct)|(?<bksp>bksp))\\]"
    );
    public static final int MAX_SIZE = 9999;

    @Override
    public void run() {
        try {
            String line = Files.readString(Path.of(INPUT_FILE_PATH));
            List<IntUnaryOperator> operations = parseCommands(line);
            List<List<IntUnaryOperator>> upTo3Ops = Utils.getOrderedSetsUpToSize3(operations);
            part1(upTo3Ops);
            part2(operations);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    //append results, not operations
    private void part2(List<IntUnaryOperator> operations) {
        boolean[] visited = new boolean[MAX_SIZE + 1];
        ArrayDeque<Integer> queue = new ArrayDeque<>();

        visited[0] = true;
        queue.add(0);
        long sum = 0;

        while (!queue.isEmpty()) {
            int current = queue.removeFirst();
            sum += current;

            for (IntUnaryOperator operation : operations) {
                int next = operation.applyAsInt(current);

                if (next <= MAX_SIZE && !visited[next]) {
                    visited[next] = true;
                    queue.addLast(next);
                }
            }
        }

        System.out.println(sum);
    }

    private void part1(List<List<IntUnaryOperator>> upTo3Ops) {
        int sum = upTo3Ops.stream()
                .mapToInt(a -> {
                    int current = 0;
                    for (IntUnaryOperator op : a) {
                        current = op.applyAsInt(current);
                    }
                    return current;
                })
                .distinct()
                .sum();
        System.out.println(sum);
    }

    public static Integer append(Integer current, Integer a) {
        return current * 10 + a;
    }

    public static Integer multiply(Integer current, Integer a) {
        return current * a;
    }

    public static Integer divide(Integer current, Integer a) {
        return (int) Math.floor((double) current / (double) a);
    }

    public static Integer replace(Integer current, Integer a, Integer b) {
        return Integer.parseInt(String.valueOf(current).replace(a + "", b + ""));
    }

    public static Integer oct(Integer current) {
        return Integer.parseInt(Integer.toString(current, 8));
    }

    public static Integer bksp(Integer current) {
        return (int) Math.floor((double) current / 10d);
    }

    public static List<IntUnaryOperator> parseCommands(String line) {
        List<IntUnaryOperator> operations = new ArrayList<>();
        Matcher matcher = TAG_PATTERN.matcher(line);

        while (matcher.find()) {
            if (matcher.group("append") != null) {
                int a = Integer.parseInt(matcher.group("append"));
                operations.add(current -> append(current, a));

            } else if (matcher.group("mult") != null) {
                int a = Integer.parseInt(matcher.group("mult"));
                operations.add(current -> multiply(current, a));

            } else if (matcher.group("div") != null) {
                int a = Integer.parseInt(matcher.group("div"));
                operations.add(current -> divide(current, a));

            } else if (matcher.group("repA") != null) {
                int a = Integer.parseInt(matcher.group("repA"));
                int b = Integer.parseInt(matcher.group("repB"));
                operations.add(current -> replace(current, a, b));

            } else if (matcher.group("oct") != null) {
                operations.add(Day5_RhythmicFactory::oct);

            } else if (matcher.group("bksp") != null) {
                operations.add(Day5_RhythmicFactory::bksp);
            }
        }
        return operations;
    }
}
