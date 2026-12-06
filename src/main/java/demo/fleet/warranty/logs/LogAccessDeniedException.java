package demo.fleet.warranty.logs;

public class LogAccessDeniedException extends RuntimeException {

    public LogAccessDeniedException() {
        super("access denied");
    }
}
