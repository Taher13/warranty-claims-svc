package demo.fleet.warranty.claims;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DecisionRequest(@NotNull ClaimStatus status, @Size(max = 500) String note) {
}
