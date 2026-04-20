package org.sv.smallestmultiple;

import org.springframework.stereotype.Service;

import java.math.BigInteger;

@Service
public class SmallestMultipleService {
    /**
     * Computes the smallest positive integer that is evenly divisible by all numbers
     * within a given range [startInclusive, endInclusive].
     * <p>
     * Uses long arithmetic as a fast path, falling back to BigInteger when overflow
     * is detected.
     *
     * @param startInclusive the starting value of the range (inclusive); must be >= 1
     * @param endInclusive the ending value of the range (inclusive); must be >= startInclusive
     * @return the smallest positive integer that is divisible by all numbers in the specified range
     * @throws IllegalArgumentException if startInclusive < 1 or endInclusive < startInclusive
     */
    public BigInteger smallestDivisibleByRange(int startInclusive, int endInclusive) {
        if (startInclusive < 1 || endInclusive < startInclusive) {
            throw new IllegalArgumentException("Invalid range");
        }

        long result = 1;

        for (int i = startInclusive; i <= endInclusive; i++) {
            long g = gcd(result, i);
            long quotient = result / g;
            // Check if the quotient will overflow when multiplied by i
            if (quotient > Long.MAX_VALUE / i) {
                return computeWithBigInteger(startInclusive, endInclusive);
            }
            result = quotient * i;
        }

        return BigInteger.valueOf(result);
    }

    private BigInteger computeWithBigInteger(int startInclusive, int endInclusive) {
        BigInteger result = BigInteger.ONE;

        for (int i = startInclusive; i <= endInclusive; i++) {
            BigInteger bi = BigInteger.valueOf(i);
            result = result.divide(result.gcd(bi)).multiply(bi);
        }

        return result;
    }

    private long gcd(long a, long b) {
        while (b != 0) {
            long temp = b;
            b = a % b;
            a = temp;
        }
        return Math.abs(a);
    }
}
