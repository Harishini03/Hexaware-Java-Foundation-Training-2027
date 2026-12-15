package exception;

public class InsufficientLeaveBalanceException extends Exception {
    private static final long serialVersionUID = 1L;

    public InsufficientLeaveBalanceException() {
        super("Insufficient leave balance.");
    }

    public InsufficientLeaveBalanceException(String message) {
        super(message);
    }

    public InsufficientLeaveBalanceException(String message, Throwable cause) {
        super(message, cause);
    }

    public InsufficientLeaveBalanceException(Throwable cause) {
        super(cause);
    }
}
