package eu.trixner.nikolaus.adventofcode2026.days;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static eu.trixner.nikolaus.adventofcode2026.utils.Utils.sum0ToN;

public class Day8_WordPass implements Runnable{

    public static final String INPUT_FILE_PATH = "src/main/resources/wordPass.txt";

    @Override
    public void run() {
        try {
            List<String> lines = Files.readAllLines(Path.of(INPUT_FILE_PATH));
            String seed = lines.get(0).split(": ")[1];
            int passwordStart = Integer.parseInt(lines.get(1).split(": ")[1]);
            int passwordLength = Integer.parseInt(lines.get(2).split(": ")[1]);
            System.out.println(findPassword(seed, passwordStart, passwordLength));
            System.out.println(findPassword(seed, passwordStart + 100_000_000_000_000L, passwordLength));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    static String findPassword(String seed, long passwordStart, int passwordLength) {
        long startIndex = passwordStart - 1;
        StringBuilder password = new StringBuilder(passwordLength);
        for (int i = 0; i < passwordLength; i++) {
            password.append(characterAt(seed, startIndex + i));
        }
        return password.toString();
    }

    private static char characterAt(String seed, long index) {
        while (index >= seed.length()) {
            long offset = index - seed.length();
            long low = 0;
            // sqrt(2 * Long.MAX_VALUE) is approximately
            // 4_294_967_296, just a usable upper bound
            long high = 4_294_967_296L;
            // Binary search largest low such that
            // sum0ToN(low) <= offset
            while (low + 1 < high) {
                long mid = low + (high - low) / 2;
                if (sum0ToN(mid) <= offset) {
                    low = mid;
                } else {
                    high = mid;
                }
            }

            // Find the index in seed or already appended
            // characters after reversal, if applicable
            index = 2 * low - (offset - sum0ToN(low));
        }
        return seed.charAt((int) index);
    }
}
