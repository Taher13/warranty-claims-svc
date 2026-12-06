package demo.fleet.warranty.logs;

public class LogNotFoundException extends RuntimeException {

    public LogNotFoundException(String name) {
        super("log not found: " + name);
    }
}
