package org.sv.smallestmultiple;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.*;

class PerformanceProofTest {

    private static final long THIRTY_SECONDS_MS = 30_000L;

    private final SmallestMultipleService service = new SmallestMultipleService();

    private void assertPerformanceAndCorrectness(int max) {
        long start = System.nanoTime();
        BigInteger result = service.smallestDivisibleByRange(1, max);
        double elapsedMs = (System.nanoTime() - start) / 1_000_000.0;

        for (int i = 1; i <= max; i++) {
            assertEquals(BigInteger.ZERO, result.mod(BigInteger.valueOf(i)), "Result should be divisible by " + i);
        }

        assertTrue((long) elapsedMs < THIRTY_SECONDS_MS,
                "LCM(1.." + max + ") took " + elapsedMs + "ms, exceeding 30s limit");

        System.out.printf("LCM(1..%-6d) = %5d digits, took %8.2f ms%n", max, result.toString().length(), elapsedMs);
    }

    @Test
    void range_1_to_25_underThirtySeconds() {
        assertPerformanceAndCorrectness(25);
    }

    @Test
    void range_1_to_100_underThirtySeconds() {
        assertPerformanceAndCorrectness(100);
    }

    @Test
    void range_1_to_500_underThirtySeconds() {
        assertPerformanceAndCorrectness(500);
    }

    @Test
    void range_1_to_1000_underThirtySeconds() {
        assertPerformanceAndCorrectness(1000);
    }

    @Test
    void range_1_to_5000_underThirtySeconds() {
        assertPerformanceAndCorrectness(5000);
    }

    @Test
    void range_1_to_10000_underThirtySeconds() {
        assertPerformanceAndCorrectness(10000);
    }
}
