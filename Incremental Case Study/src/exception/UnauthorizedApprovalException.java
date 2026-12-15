package exception;

public class UnauthorizedApprovalException extends Exception {
    private static final long serialVersionUID = 1L;

    public UnauthorizedApprovalException() {
        super("Unauthorized approval attempt.");
    }

    public UnauthorizedApprovalException(String message) {
        super(message);
    }

    public UnauthorizedApprovalException(String message, Throwable cause) {
        super(message, cause);
    }

    public UnauthorizedApprovalException(Throwable cause) {
        super(cause);
    }
}
