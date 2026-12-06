package demo.fleet.warranty.claims;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ClaimServiceTest {

    private ClaimService service;

    @BeforeEach
    void setUp() {
        service = new ClaimService(Clock.fixed(Instant.parse("2026-12-01T09:00:00Z"), ZoneOffset.UTC));
    }

    @Test
    void listsSeededClaimsSortedById() {
        assertThat(service.list(null)).extracting(Claim::id).containsExactly("WC-00001", "WC-00002");
    }

    @Test
    void filtersByVin() {
        assertThat(service.list("ZZZEV1A20RA000103")).extracting(Claim::component).containsExactly("door-handle");
    }

    @Test
    void submitsNewClaim() {
        Claim claim = service.submit(new NewClaimRequest("ZZZEV1A29RA000102", "charge-port", "P0D27", 30_000, "Latch stuck"));
        assertThat(claim.id()).isEqualTo("WC-00003");
        assertThat(claim.status()).isEqualTo(ClaimStatus.SUBMITTED);
        assertThat(claim.createdAt()).isEqualTo(Instant.parse("2026-12-01T09:00:00Z"));
    }

    @Test
    void rejectsClaimsOverMileageLimit() {
        Claim claim = service.submit(new NewClaimRequest("ZZZEV1A29RA000102", "seat-motor", null, 170_000, null));
        assertThat(claim.status()).isEqualTo(ClaimStatus.REJECTED);
        assertThat(claim.decisionNote()).isEqualTo("Outside mileage limit");
    }

    @Test
    void decidesSubmittedClaimOnce() {
        Claim approved = service.decide("WC-00002", new DecisionRequest(ClaimStatus.APPROVED, "Known issue"));
        assertThat(approved.status()).isEqualTo(ClaimStatus.APPROVED);
        assertThatThrownBy(() -> service.decide("WC-00002", new DecisionRequest(ClaimStatus.REJECTED, null)))
                .isInstanceOf(InvalidDecisionException.class);
    }

    @Test
    void unknownClaimIsNotFound() {
        assertThatThrownBy(() -> service.get("WC-99999")).isInstanceOf(ClaimNotFoundException.class);
    }
}
