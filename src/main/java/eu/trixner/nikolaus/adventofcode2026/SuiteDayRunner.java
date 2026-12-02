package eu.trixner.nikolaus.adventofcode2026;

public class SuiteDayRunner
{
    private static final int CURRENT_DAY = 2;

    static void main()
    {
        if (CURRENT_DAY < 1 || CURRENT_DAY > Suite.DAYS.size())
        {
            throw new IllegalArgumentException("Invalid day number: " + CURRENT_DAY);
        }

        Runnable day = Suite.DAYS.get(CURRENT_DAY - 1);
        System.out.println("# Running day " + CURRENT_DAY + "...");
        day.run();
    }

    private SuiteDayRunner() {
        //Empty private constructor
    }

}
