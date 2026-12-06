package demo.fleet.warranty.claims;

public class ClaimNotFoundException extends RuntimeException {

    public ClaimNotFoundException(String id) {
        super("claim not found: " + id);
    }
}
