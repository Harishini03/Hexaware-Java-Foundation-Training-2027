package exception;

public class InvalidTimesheetException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidTimesheetException() {
        super("Invalid timesheet entry.");
    }

    public InvalidTimesheetException(String message) {
        super(message);
    }

    public InvalidTimesheetException(String message, Throwable cause) {
        super(message, cause);
    }

    public InvalidTimesheetException(Throwable cause) {
        super(cause);
    }
}
