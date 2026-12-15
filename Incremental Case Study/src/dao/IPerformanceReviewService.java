package dao;

import entity.PerformanceReview;
import exception.DuplicateReviewException;
import exception.EmployeeNotFoundException;
import java.util.List;

public interface IPerformanceReviewService {
    PerformanceReview getPerformanceReviewById(int reviewId);

    List<PerformanceReview> getAllPerformanceReviews();

    boolean addPerformanceReview(PerformanceReview review)
            throws DuplicateReviewException, EmployeeNotFoundException;

    boolean updatePerformanceReview(PerformanceReview review);

    boolean deletePerformanceReview(int reviewId);

    PerformanceReview submitReview(PerformanceReview review)
            throws DuplicateReviewException, EmployeeNotFoundException;
}
