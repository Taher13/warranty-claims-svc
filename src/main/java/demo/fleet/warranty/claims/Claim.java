package demo.fleet.warranty.claims;

import java.time.Instant;

public record Claim(
        String id,
        String vin,
        String component,
        String dtcCode,
        int odometerKm,
        String description,
        ClaimStatus status,
        String decisionNote,
        Instant createdAt) {

    public Claim withDecision(ClaimStatus newStatus, String note) {
        return new Claim(id, vin, component, dtcCode, odometerKm, description, newStatus, note, createdAt);
    }
}
