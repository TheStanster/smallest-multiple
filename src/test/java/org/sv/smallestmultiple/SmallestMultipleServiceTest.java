package org.sv.smallestmultiple;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.*;

class SmallestMultipleServiceTest {

    private final SmallestMultipleService service = new SmallestMultipleService();

    @Test
    void range_1_to_10_returns_2520() {
        assertEquals(BigInteger.valueOf(2520L), service.smallestDivisibleByRange(1, 10));
    }

    @Test
    void range_1_to_15_returns_360360() {
        assertEquals(BigInteger.valueOf(360360L), service.smallestDivisibleByRange(1, 15));
    }

    @Test
    void range_1_to_25_returns_correctAnswer() {
        assertEquals(BigInteger.valueOf(26771144400L), service.smallestDivisibleByRange(1, 25));
    }

    @Test
    void range_6_to_8_returns_168() {
        assertEquals(BigInteger.valueOf(168L), service.smallestDivisibleByRange(6, 8));
    }

    @Test
    void range_1_to_1_returns_1() {
        assertEquals(BigInteger.valueOf(1L), service.smallestDivisibleByRange(1, 1));
    }

    @Test
    void range_5_to_5_returns_5() {
        assertEquals(BigInteger.valueOf(5L), service.smallestDivisibleByRange(5, 5));
    }

    @Test
    void result_divisibleByAllInRange() {
        int from = 1;
        int to = 25;
        BigInteger result = service.smallestDivisibleByRange(from, to);

        for (int i = from; i <= to; i++) {
            assertEquals(BigInteger.ZERO, result.mod(BigInteger.valueOf(i)), "Result " + result + " should be divisible by " + i);
        }
    }

    @Test
    void result_isSmallest_dividingByAnySmallerNumberBreaksDivisibility() {
        BigInteger result = service.smallestDivisibleByRange(1, 10);
        assertTrue(result.compareTo(BigInteger.ZERO) > 0);

        for (BigInteger candidate = result.subtract(BigInteger.ONE);
             candidate.compareTo(BigInteger.ZERO) > 0;
             candidate = candidate.subtract(BigInteger.ONE)) {
            boolean allDivide = true;
            for (int i = 1; i <= 10; i++) {
                if (!candidate.mod(BigInteger.valueOf(i)).equals(BigInteger.ZERO)) {
                    allDivide = false;
                    break;
                }
            }
            if (allDivide) {
                fail("Found smaller valid number: " + candidate);
            }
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

    @Test
    void range_1_to_50_doesNotOverflowAndIsDivisibleByAll() {
        BigInteger result = service.smallestDivisibleByRange(1, 50);
        assertTrue(result.compareTo(BigInteger.ZERO) > 0);

        for (int i = 1; i <= 50; i++) {
            assertEquals(BigInteger.ZERO, result.mod(BigInteger.valueOf(i)), "Result should be divisible by " + i);
        }
    }

    @Test
    void range_1_to_50_resultExceedsLongMaxValue() {
        BigInteger result = service.smallestDivisibleByRange(1, 50);
        assertTrue(result.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0,
                "LCM(1..50) should exceed Long.MAX_VALUE but was " + result);
    }

    @Test
    void range_1_to_40_fitsInLong() {
        BigInteger result = service.smallestDivisibleByRange(1, 40);
        assertTrue(result.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) <= 0,
                "LCM(1..40) should fit in a long but was " + result);
        assertEquals(BigInteger.valueOf(5342931457063200L), result);
    }

    @Test
    void range_1_to_50_matchesBigIntegerOnlyComputation() {
        BigInteger fastPathResult = service.smallestDivisibleByRange(1, 50);

        BigInteger pureBigInt = BigInteger.ONE;
        for (int i = 1; i <= 50; i++) {
            BigInteger bi = BigInteger.valueOf(i);
            pureBigInt = pureBigInt.divide(pureBigInt.gcd(bi)).multiply(bi);
        }

        assertEquals(pureBigInt, fastPathResult,
                "Fast-path result should match pure BigInteger computation");
    }

    @Test
    void range_4000_to_6000_overflowBigInteger_correctAndDivisible() {
        BigInteger result = service.smallestDivisibleByRange(4000, 6000);
        assertTrue(result.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0,
                "LCM(4000..6000) should exceed Long.MAX_VALUE");

        for (int i = 4000; i <= 6000; i++) {
            assertEquals(BigInteger.ZERO, result.mod(BigInteger.valueOf(i)),
                    "Result should be divisible by " + i);
        }
    }
}
