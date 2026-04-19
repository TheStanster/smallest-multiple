package org.sv.smallestmultiple;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SmallestMultipleController {

    private final SmallestMultipleService service;

    public SmallestMultipleController(SmallestMultipleService service) {
        this.service = service;
    }

    /**
     * Endpoint to compute the smallest positive integer that is evenly divisible by all numbers
     * within a specified range defined by minimum and maximum divisors.
     *
     * @param minDivisor the starting value of the range (inclusive); must be greater than or equal to 1.
     *                   Defaults to 1 if not provided.
     * @param maxDivisor the ending value of the range (inclusive); must be greater than or equal to minDivisor.
     *                   Defaults to 25 if not provided.
     * @return a {@code SmallestMultipleResponse} containing the range parameters and the computed result.
     * @throws IllegalArgumentException if {@code minDivisor} is less than 1 or {@code maxDivisor} is less than {@code minDivisor}.
     */
    @GetMapping("/smallest-multiple")
    public SmallestMultipleResponse getSmallestMultiple(
            @RequestParam(defaultValue = "1") int minDivisor,
            @RequestParam(defaultValue = "25") int maxDivisor) {
        long result = service.smallestDivisibleByRange(minDivisor, maxDivisor);
        return new SmallestMultipleResponse(minDivisor, maxDivisor, result);
    }

    public record SmallestMultipleResponse(int from, int to, long result) {}
}