package demo.fleet.warranty.claims;

import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Service;

@Service
public class ClaimService {

    private static final int WARRANTY_LIMIT_KM = 160_000;

    private final Map<String, Claim> claims = new ConcurrentHashMap<>();
    private final AtomicInteger sequence = new AtomicInteger();
    private final Clock clock;

    public ClaimService() {
        this(Clock.systemUTC());
    }

    ClaimService(Clock clock) {
        this.clock = clock;
        seed();
    }

    private void seed() {
        Instant t = Instant.parse("2026-11-03T15:20:00Z");
        save(new Claim(nextId(), "ZZZEV1A27RA000101", "battery-module", "P0A80", 48_210,
                "Module 7 imbalance after fast charge", ClaimStatus.APPROVED, "Covered: HV battery", t));
        save(new Claim(nextId(), "ZZZEV1A20RA000103", "door-handle", "B1325", 12_904,
                "Driver door handle does not present", ClaimStatus.SUBMITTED, null, t.plusSeconds(3600)));
    }

    private String nextId() {
        return "WC-%05d".formatted(sequence.incrementAndGet());
    }

    private Claim save(Claim claim) {
        claims.put(claim.id(), claim);
        return claim;
    }

    public List<Claim> list(String vin) {
        return claims.values().stream()
                .filter(c -> vin == null || vin.isBlank() || c.vin().equals(vin))
                .sorted(Comparator.comparing(Claim::id))
                .toList();
    }

    public Claim get(String id) {
        Claim claim = claims.get(id);
        if (claim == null) {
            throw new ClaimNotFoundException(id);
        }
        return claim;
    }

    public Claim submit(NewClaimRequest request) {
        ClaimStatus status = ClaimStatus.SUBMITTED;
        String note = null;
        if (request.odometerKm() > WARRANTY_LIMIT_KM) {
            status = ClaimStatus.REJECTED;
            note = "Outside mileage limit";
        }
        return save(new Claim(nextId(), request.vin(), request.component(), request.dtcCode(),
                request.odometerKm(), request.description(), status, note, clock.instant()));
    }

    public Claim decide(String id, DecisionRequest decision) {
        Claim claim = get(id);
        if (claim.status() != ClaimStatus.SUBMITTED) {
            throw new InvalidDecisionException("claim already decided");
        }
        if (decision.status() == ClaimStatus.SUBMITTED) {
            throw new InvalidDecisionException("decision must be APPROVED or REJECTED");
        }
        return save(claim.withDecision(decision.status(), decision.note()));
    }
}
