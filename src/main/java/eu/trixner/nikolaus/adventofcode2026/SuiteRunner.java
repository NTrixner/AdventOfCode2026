package eu.trixner.nikolaus.adventofcode2026;

public class SuiteRunner
{
    static void main()
    {
        for (int i = 0; i < Suite.DAYS.size(); i++)
        {
            Runnable day = Suite.DAYS.get(i);
            System.out.println("# Running day " + (i + 1) + "...");
            day.run();
            System.out.println();
        }
    }

    private SuiteRunner() {
        //Empty private constructor
    }
}
