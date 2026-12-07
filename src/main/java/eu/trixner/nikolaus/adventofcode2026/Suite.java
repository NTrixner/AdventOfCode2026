package eu.trixner.nikolaus.adventofcode2026;

import eu.trixner.nikolaus.adventofcode2026.days.Day1_DustyShed;
import eu.trixner.nikolaus.adventofcode2026.days.Day2_FulminatingFarmland;
import eu.trixner.nikolaus.adventofcode2026.days.Day3_FoggyForest;
import eu.trixner.nikolaus.adventofcode2026.days.Day4_PerilousPier;
import eu.trixner.nikolaus.adventofcode2026.days.Day5_RhythmicFactory;
import eu.trixner.nikolaus.adventofcode2026.days.Day6_ObscureAirfield;
import eu.trixner.nikolaus.adventofcode2026.days.Day7_LavaFlows;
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
