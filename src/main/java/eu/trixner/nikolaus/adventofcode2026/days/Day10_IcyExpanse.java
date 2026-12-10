package eu.trixner.nikolaus.adventofcode2026.days;

import eu.trixner.nikolaus.adventofcode2026.utils.OrthogonalAStar;
import eu.trixner.nikolaus.adventofcode2026.utils.ParallelOrthogonalAStar;
import eu.trixner.nikolaus.adventofcode2026.utils.Point;
import eu.trixner.nikolaus.adventofcode2026.utils.Utils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Day10_IcyExpanse implements Runnable
{

    public static final String INPUT_FILE_PATH = "src/main/resources/icyExpanse.txt";

    @Override
    public void run()
    {
        try {
            List<String> lines = Files.readAllLines(Path.of(INPUT_FILE_PATH));

            List<List<String>> matriceStrings = new ArrayList<>();
            List<String> currentMatrix = new ArrayList<>();
            for (String line : lines)
            {
                if(line.isBlank())
                {
                    matriceStrings.add(currentMatrix);
                    currentMatrix = new ArrayList<>();
                }
                else
                {
                    currentMatrix.add(line);
                }
            }
            // Add the last matrix if the file doesn't end with a blank line
            if (!currentMatrix.isEmpty()) {
                matriceStrings.add(currentMatrix);
            }

            part1(matriceStrings);
            part2(matriceStrings);

        }catch (Exception e){
            throw new RuntimeException(e);
        }

    }

    private static void part1(List<List<String>> matriceStrings)
    {
        long s = matriceStrings.stream()
            .map(matrixLines -> String.join("\n", matrixLines))
            .map(Utils::toMatrix)
            .mapToLong(m ->
            {
                List<List<Point>> areas = Utils.findBlobs(m, new char[]{'.', '@', 'S'});
                long totalSteps = 0;
                for (List<Point> area : areas)
                {
                    Point start = Utils.findAll(m, area, '@').stream().findFirst().orElseThrow();
                    Point end = Utils.findAll(m, area, 'S').stream().findFirst().orElseThrow();
                    OrthogonalAStar astar = new OrthogonalAStar(m, start, end, '#');
                    String path = astar.solve();
                    totalSteps += path.length();
                }
                return totalSteps;

            })
            .reduce((l1, l2) -> l1 * l2)
            .orElse(0L);

        if(s != 46464897024L){
            throw new IllegalStateException("Part 1 result is not as expected: " + s);
        }
        System.out.println(s);
    }

    private static void part2(List<List<String>> matriceStrings)
    {
        long s = matriceStrings.stream()
            .map(matrixLines -> String.join("\n", matrixLines))
            .map(Utils::toMatrix)
            .mapToLong(m ->
            {
                List<List<Point>> areas = Utils.findBlobs(m, new char[]{'.', '@', 'S'});
                List<Point> starts = new ArrayList<>();
                List<Point> ends = new ArrayList<>();
                for (List<Point> area : areas)
                {
                    starts.add(Utils.findAll(m, area, '@').stream().findFirst().orElseThrow());
                    ends.add(Utils.findAll(m, area, 'S').stream().findFirst().orElseThrow());
                }
                ParallelOrthogonalAStar astar = new ParallelOrthogonalAStar(m, starts, ends, '#');

                return astar.solve().length();

            })
            .reduce((l1, l2) -> l1 * l2)
            .orElse(0L);

        if(s != 937186875L){
            throw new IllegalStateException("Part 2 result is not as expected: " + s);
        }

        System.out.println(s);
    }
}
