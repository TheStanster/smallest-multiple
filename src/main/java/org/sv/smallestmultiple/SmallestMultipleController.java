package org.sv.smallestmultiple;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigInteger;

@RestController
@Validated
@Tag(name = "Smallest Multiple", description = "Compute the least common multiple over a range of integers")
public class SmallestMultipleController {

    private final SmallestMultipleService service;

    public SmallestMultipleController(SmallestMultipleService service) {
        this.service = service;
    }

    @Operation(summary = "Find the smallest number divisible by all numbers in a range")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Successful computation",
            content = @Content(schema = @Schema(implementation = SmallestMultipleResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input parameters",
            content = @Content(schema = @Schema(implementation = org.springframework.http.ProblemDetail.class)))
    })
    @GetMapping("/smallest-multiple")
    public SmallestMultipleResponse getSmallestMultiple(
            @Parameter(description = "Minimum divisor (inclusive), must be ≥ 1") @Min(1) @RequestParam(defaultValue = "1") int minDivisor,
            @Parameter(description = "Maximum divisor (inclusive), must be ≥ minDivisor") @Min(1) @RequestParam(defaultValue = "25") int maxDivisor) {
        BigInteger result = service.smallestDivisibleByRange(minDivisor, maxDivisor);
        return new SmallestMultipleResponse(minDivisor, maxDivisor, result);
    }

    public record SmallestMultipleResponse(
            int from,
            int to,
            @Schema(description = "Arbitrary-precision integer; may exceed the range of a 64-bit long", example = "26771144400")
            BigInteger result) {}
}