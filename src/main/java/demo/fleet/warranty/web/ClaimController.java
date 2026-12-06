package demo.fleet.warranty.web;

import java.util.List;
import java.util.Map;

import demo.fleet.warranty.claims.Claim;
import demo.fleet.warranty.claims.ClaimService;
import demo.fleet.warranty.claims.DecisionRequest;
import demo.fleet.warranty.claims.NewClaimRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ClaimController {

    private final ClaimService claims;

    public ClaimController(ClaimService claims) {
        this.claims = claims;
    }

    @GetMapping("/healthz")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @GetMapping("/v1/claims")
    public Map<String, List<Claim>> list(@RequestParam(required = false) String vin) {
        return Map.of("claims", claims.list(vin));
    }

    @GetMapping("/v1/claims/{id}")
    public Claim get(@PathVariable String id) {
        return claims.get(id);
    }

    @PostMapping("/v1/claims")
    @ResponseStatus(HttpStatus.CREATED)
    public Claim submit(@Valid @RequestBody NewClaimRequest request) {
        return claims.submit(request);
    }

    @PostMapping("/v1/claims/{id}/decision")
    public Claim decide(@PathVariable String id, @Valid @RequestBody DecisionRequest decision) {
        return claims.decide(id, decision);
    }
}
