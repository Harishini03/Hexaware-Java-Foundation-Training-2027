package util;

import exception.InvalidLeaveRequestException;
import exception.InvalidTimesheetException;
import java.time.LocalDate;
import java.util.regex.Pattern;

public class ValidationUtil {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private ValidationUtil() {
    }

    public static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or blank.");
        }
    }

    public static void requirePositiveId(int id, String fieldName) {
        if (id <= 0) {
            throw new IllegalArgumentException(fieldName + " must be a positive integer.");
        }
    }

    public static void requireNonNegative(double value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " must be non-negative.");
        }
    }

    public static void requireValidEmail(String email) {
        requireNonBlank(email, "Email");
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Invalid email format: " + email);
        }
    }

    public static void requireValidRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5 inclusive, got: " + rating);
        }
    }

    public static void requireValidDateRange(LocalDate startDate, LocalDate endDate) throws InvalidLeaveRequestException {
        if (startDate == null || endDate == null) {
            throw new InvalidLeaveRequestException("Start date and end date cannot be null.");
        }
        if (endDate.isBefore(startDate)) {
            throw new InvalidLeaveRequestException(
                    "End date (" + endDate + ") must not be before start date (" + startDate + ").");
        }
    }

    public static void requireValidTimesheetHours(double hoursWorked, double overtimeHours) throws InvalidTimesheetException {
        if (hoursWorked < 0 || hoursWorked > 24) {
            throw new InvalidTimesheetException(
                    "Hours worked (" + hoursWorked + ") must be between 0 and 24 for a single day.");
        }
        if (overtimeHours < 0 || overtimeHours > 24) {
            throw new InvalidTimesheetException(
                    "Overtime hours (" + overtimeHours + ") must be between 0 and 24.");
        }
    }
}
