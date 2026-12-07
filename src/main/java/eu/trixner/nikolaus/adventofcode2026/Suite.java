package eu.trixner.nikolaus.adventofcode2026;

import java.util.List;

public final class Suite {
    public static final List<Runnable> DAYS = List.of(
            new Day1_DustyShed(),
            new Day2_FulminatingFarmland(),
            new Day3_FoggyForest(),
            new Day4_PerilousPier(),
            new Day5_RhythmicFactory(),
            new Day6_ObscureAirfield(),
            new Day7_LavaFlows()
    );

    private Suite() {
        //Empty private constructor
    }
}
