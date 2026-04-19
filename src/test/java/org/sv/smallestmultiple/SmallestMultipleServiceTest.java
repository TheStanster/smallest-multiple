package org.sv.smallestmultiple;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SmallestMultipleServiceTest {

    private final SmallestMultipleService service = new SmallestMultipleService();

    @Test
    void range_1_to_10_returns_2520() {
        assertEquals(2520L, service.smallestDivisibleByRange(1, 10));
    }

    @Test
    void range_1_to_15_returns_360360() {
        assertEquals(360360L, service.smallestDivisibleByRange(1, 15));
    }

    @Test
    void range_1_to_25_returns_correctAnswer() {
        assertEquals(26771144400L, service.smallestDivisibleByRange(1, 25));
    }

    @Test
    void range_6_to_8_returns_168() {
        assertEquals(168L, service.smallestDivisibleByRange(6, 8));
    }

    @Test
    void range_1_to_1_returns_1() {
        assertEquals(1L, service.smallestDivisibleByRange(1, 1));
    }

    @Test
    void range_5_to_5_returns_5() {
        assertEquals(5L, service.smallestDivisibleByRange(5, 5));
    }

    @Test
    void result_divisibleByAllInRange() {
        int from = 1;
        int to = 25;
        long result = service.smallestDivisibleByRange(from, to);

        for (int i = from; i <= to; i++) {
            assertEquals(0, result % i,
                    "Result " + result + " should be divisible by " + i);
        }
    }

    @Test
    void result_isSmallest_dividingByAnySmallerNumberBreaksDivisibility() {
        long result = service.smallestDivisibleByRange(1, 10);
        assertTrue(result > 0);

        long candidate = result - 1;
        while (candidate > 0) {
            boolean allDivide = true;
            for (int i = 1; i <= 10; i++) {
                if (candidate % i != 0) {
                    allDivide = false;
                    break;
                }
            }
            if (allDivide) {
                fail("Found smaller valid number: " + candidate);
            }
            candidate--;
        }
    }

    @Test
    void invalidRange_startGreaterThanEnd_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> service.smallestDivisibleByRange(5, 2));
    }

    @Test
    void invalidRange_negativeStart_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> service.smallestDivisibleByRange(-1, 10));
    }

    @Test
    void invalidRange_containsZero_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> service.smallestDivisibleByRange(0, 5));
    }
}