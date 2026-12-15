package entity;

import java.time.LocalDate;
import java.util.Objects;

public class PerformanceReview {
    private int reviewId;
    private int employeeId;
    private Employee employee;
    private int reviewerId;
    private Employee reviewer;
    private LocalDate reviewDate;
    private int rating;
    private String comments;
    private boolean submitted;

    public PerformanceReview() {
    }

    public PerformanceReview(int reviewId, int employeeId, int reviewerId,
                             LocalDate reviewDate, int rating, String comments) {
        this.reviewId = reviewId;
        this.employeeId = employeeId;
        this.reviewerId = reviewerId;
        this.reviewDate = reviewDate;
        setRating(rating);
        this.comments = comments;
    }

    public PerformanceReview(int reviewId, Employee employee, Employee reviewer,
                             int rating, String comments) {
        this.reviewId = reviewId;
        setEmployee(employee);
        setReviewer(reviewer);
        this.reviewDate = LocalDate.now();
        setRating(rating);
        this.comments = comments;
    }

    public int getReviewId() {
        return reviewId;
    }

    public void setReviewId(int reviewId) {
        this.reviewId = reviewId;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
        if (employee != null) {
            this.employeeId = employee.getEmployeeId();
        }
    }

    public int getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(int reviewerId) {
        this.reviewerId = reviewerId;
    }

    public Employee getReviewer() {
        return reviewer;
    }

    public void setReviewer(Employee reviewer) {
        this.reviewer = reviewer;
        if (reviewer != null) {
            this.reviewerId = reviewer.getEmployeeId();
        }
    }

    public LocalDate getReviewDate() {
        return reviewDate;
    }

    public void setReviewDate(LocalDate reviewDate) {
        this.reviewDate = reviewDate;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5 inclusive, got: " + rating);
        }
        this.rating = rating;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public boolean isSubmitted() {
        return submitted;
    }

    public void submit() {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5 inclusive.");
        }
        if (this.reviewDate == null) {
            this.reviewDate = LocalDate.now();
        }
        this.submitted = true;
    }

    @Override
    public String toString() {
        return "PerformanceReview{reviewId=" + reviewId
                + ", employeeId=" + employeeId
                + ", reviewerId=" + reviewerId
                + ", reviewDate=" + reviewDate
                + ", rating=" + rating
                + ", comments='" + comments + "'}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PerformanceReview other)) return false;
        return reviewId == other.reviewId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(reviewId);
    }
}
