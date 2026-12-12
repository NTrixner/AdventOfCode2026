package eu.trixner.nikolaus.adventofcode2026;

import eu.trixner.nikolaus.adventofcode2026.days.*;

import java.util.List;

public final class Suite
{
    public static final List<Runnable> DAYS = List.of(
        new Day1_DustyShed(),
        new Day2_FulminatingFarmland(),
        new Day3_FoggyForest(),
        new Day4_PerilousPier(),
        new Day5_RhythmicFactory(),
        new Day6_ObscureAirfield(),
        new Day7_LavaFlows(),
        new Day8_WordPass(),
        new Day9_PeacefulParlor(),
        new Day10_IcyExpanse(),
        new Day11_SprawlingWarehouse(),
        new Day12_UnfathomableWorkshop()
    );

    private Suite()
    {
        //Empty private constructor
    }
}
