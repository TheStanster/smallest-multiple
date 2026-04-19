package org.sv.smallestmultiple;

import org.springframework.stereotype.Service;

@Service
public class SmallestMultipleService {
    /**
     * Computes the smallest positive integer that is evenly divisible by all numbers
     * within a given range [startInclusive, endInclusive].
     *
     * @param startInclusive the starting value of the range (inclusive); must be greater than or equal to 1
     * @param endInclusive the ending value of the range (inclusive); must be greater than or equal to startInclusive
     * @return the smallest positive integer that is divisible by all numbers in the specified range
     * @throws IllegalArgumentException if startInclusive is less than 1 or endInclusive is less than startInclusive
     */
    public long smallestDivisibleByRange(int startInclusive, int endInclusive) {
        if (startInclusive < 1 || endInclusive < startInclusive) {
            throw new IllegalArgumentException("Invalid range");
        }

        long result = 1;

        for (int i = startInclusive; i <= endInclusive; i++) {
            result = lcm(result, i);
        }

        return result;
    }

    /**
     * Computes the least common multiple (LCM) of two integers.
     * The LCM is the smallest positive integer that is divisible by both input values.
     *
     * @param a the first integer
     * @param b the second integer
     * @return the least common multiple of the two integers
     */
    private long lcm(long a, long b) {
        return a / gcd(a, b) * b;
    }

    /**
     * Computes the greatest common divisor (GCD) of two integers using the Euclidean algorithm.
     * The GCD is the largest positive integer that divides both input values without leaving a remainder.
     *
     * @param a the first integer
     * @param b the second integer
     * @return the greatest common divisor of the two integers
     */
    private long gcd(long a, long b) {
        while (b != 0) {
            long temp = b;
            b = a % b;
            a = temp;
        }
        return Math.abs(a);
    }
}
