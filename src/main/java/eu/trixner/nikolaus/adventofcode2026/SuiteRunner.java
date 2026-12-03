package eu.trixner.nikolaus.adventofcode2026;

public class SuiteRunner
{
    static void main()
    {
        long millisTotal = System.currentTimeMillis();
        for (int i = 0; i < Suite.DAYS.size(); i++)
        {
            Runnable day = Suite.DAYS.get(i);
            System.out.println("# Running day " + (i + 1) + "...");
            long millis = System.currentTimeMillis();
            day.run();
            System.out.println("Took " + (System.currentTimeMillis() - millis) + "ms");
            System.out.println();
        }
        System.out.println("Total Suite took " + (System.currentTimeMillis() - millisTotal) + "ms");
    }

    private SuiteRunner() {
        //Empty private constructor
    }
}
