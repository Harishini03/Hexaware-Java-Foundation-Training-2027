package exception;

public class InvalidLeaveRequestException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidLeaveRequestException() {
        super("Invalid leave request.");
    }

    public InvalidLeaveRequestException(String message) {
        super(message);
    }

    public InvalidLeaveRequestException(String message, Throwable cause) {
        super(message, cause);
    }

    public InvalidLeaveRequestException(Throwable cause) {
        super(cause);
    }
}
