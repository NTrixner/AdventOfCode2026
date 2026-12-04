package eu.trixner.nikolaus.adventofcode2026;

public class SuiteRunnerAvgTimer
{
    private static final int RUNS = 10;

    static void main()
    {
        long[] dayNanosTotal = new long[Suite.DAYS.size()];
        long suiteNanosTotal = 0L;

        for (int run = 1; run <= RUNS; run++)
        {
            System.out.println("# Suite run " + run + "/" + RUNS + "...");
            long suiteStart = System.nanoTime();

            for (int i = 0; i < Suite.DAYS.size(); i++)
            {
                Runnable day = Suite.DAYS.get(i);
                System.out.println("## Running day " + (i + 1) + "...");
                long dayStart = System.nanoTime();
                day.run();
                long dayNanos = System.nanoTime() - dayStart;
                dayNanosTotal[i] += dayNanos;
                System.out.println("Took " + toMillis(dayNanos) + "ms");
                System.out.println();
            }

            long suiteNanos = System.nanoTime() - suiteStart;
            suiteNanosTotal += suiteNanos;
            System.out.println("# Suite run " + run + " total took " + toMillis(suiteNanos) + "ms");
            System.out.println();
        }

        System.out.println("# Average timings over " + RUNS + " runs");
        for (int i = 0; i < dayNanosTotal.length; i++)
        {
            double avgMillis = toMillis(dayNanosTotal[i]) / RUNS;
            System.out.println("Day " + (i + 1) + " average took " + avgMillis + "ms");
        }
        System.out.println("Total Suite average took " + (toMillis(suiteNanosTotal) / RUNS) + "ms");
    }

    private static double toMillis(long nanos)
    {
        return nanos / 1_000_000.0;
    }

    private SuiteRunnerAvgTimer() {
        //Empty private constructor
    }
}
