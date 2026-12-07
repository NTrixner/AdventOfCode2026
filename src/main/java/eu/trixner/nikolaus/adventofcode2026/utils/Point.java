package eu.trixner.nikolaus.adventofcode2026.utils;

public record Point(int x, int y) {
    @Override
    public String toString() {
        return x + "," + y;
    }
}
