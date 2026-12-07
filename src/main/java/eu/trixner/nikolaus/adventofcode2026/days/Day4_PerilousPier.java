package eu.trixner.nikolaus.adventofcode2026.days;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day4_PerilousPier implements Runnable
{
    public static final String INPUT_FILE_PATH = "src/main/resources/perilousPier.txt";

    @Override
    public void run()
    {
        solvePart1();
        solvePart2();

    }

    private void solvePart1()
    {
        try (Stream<String> lines = Files.lines(Path.of(INPUT_FILE_PATH)))
        {
            System.out.println(lines
                .mapToInt(this::recreateCheapestBarCode)
                .sum());
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }


    private void solvePart2()
    {
        try (Stream<String> lines = Files.lines(Path.of(INPUT_FILE_PATH)))
        {
            String collect = lines.collect(Collectors.joining());
            System.out.println(recreateCheapestBarCode(collect));
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    private int recreateCheapestBarCode(String line)
    {
        int n = line.length();
        //Check each length, if it can solve the barcode
        for (int k = 1; k < n; k++)
        {
            if (isValidPatternLength(line, k))
            {
                return k;
            }
        }
        return line.length();
    }

    private boolean isValidPatternLength(String line, int k)
    {
        char[] forced = new char[k]; // '\0' = unset

        for (int i = 0; i < line.length(); i++)
        {
            char c = line.charAt(i);
            //Don't have to force ? into anything
            if (c == '?')
            {
                continue;
            }

            int slot = i % k;
            char existing = forced[slot];

            //haven't found a char for this "slot" in the pattern yet, so set it to the found char
            if (existing == '\0')
            {
                forced[slot] = c;
            }
            //This char in the pattern is already set and doesn't fit, so the length can't solve the barcode
            else if (existing != c)
            {
                return false;
            }
        }
        return true;
    }
}
