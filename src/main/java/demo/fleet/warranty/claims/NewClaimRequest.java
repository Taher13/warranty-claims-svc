package demo.fleet.warranty.claims;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record NewClaimRequest(
        @NotBlank @Pattern(regexp = "^[A-HJ-NPR-Z0-9]{17}$") String vin,
        @NotBlank String component,
        @Pattern(regexp = "^[PBCU][0-9A-F]{4}$") String dtcCode,
        @Min(0) @Max(2_000_000) int odometerKm,
        @Size(max = 2000) String description) {
}
