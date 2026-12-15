package exception;

public class DuplicateReviewException extends Exception {
    private static final long serialVersionUID = 1L;

    public DuplicateReviewException() {
        super("Duplicate performance review for the same review cycle.");
    }

    public DuplicateReviewException(String message) {
        super(message);
    }

    public DuplicateReviewException(String message, Throwable cause) {
        super(message, cause);
    }

    public DuplicateReviewException(Throwable cause) {
        super(cause);
    }
}
