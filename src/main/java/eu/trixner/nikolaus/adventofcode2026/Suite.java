package eu.trixner.nikolaus.adventofcode2026;

import java.util.List;

public final class Suite
{
    public static final List<Runnable> DAYS = List.of(
        new Day1_DustyShed(),
        new Day2_FulminatingFarmland(),
        new Day3_FoggyForest()
    );

    private Suite() {
        //Empty private constructor
    }
}
