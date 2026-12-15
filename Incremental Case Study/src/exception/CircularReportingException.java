package exception;

public class CircularReportingException extends Exception {
    private static final long serialVersionUID = 1L;

    public CircularReportingException() {
        super("Circular reporting hierarchy detected.");
    }

    public CircularReportingException(String message) {
        super(message);
    }

    public CircularReportingException(String message, Throwable cause) {
        super(message, cause);
    }

    public CircularReportingException(Throwable cause) {
        super(cause);
    }
}
