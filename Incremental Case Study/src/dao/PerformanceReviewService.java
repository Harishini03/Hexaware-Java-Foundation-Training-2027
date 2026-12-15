package dao;

import entity.Employee;
import entity.PerformanceReview;
import exception.DuplicateReviewException;
import exception.EmployeeNotFoundException;
import util.DBConnection;
import util.ValidationUtil;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class PerformanceReviewService implements IPerformanceReviewService {
    private static Connection connection;
    private final DatabaseContext dbContext;
    private final IEmployeeService employeeService;

    public PerformanceReviewService() {
        try {
            connection = DBConnection.getConnection();
            this.dbContext = new DatabaseContext(connection);
            this.employeeService = new EmployeeService(this.dbContext);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to establish database connection in PerformanceReviewService.", e);
        }
    }

    public PerformanceReviewService(Connection conn) {
        connection = conn;
        this.dbContext = new DatabaseContext(conn);
        this.employeeService = new EmployeeService(this.dbContext);
    }

    public PerformanceReviewService(DatabaseContext dbContext, IEmployeeService employeeService) {
        this.dbContext = dbContext;
        this.employeeService = employeeService;
    }

    private PerformanceReview mapRow(ResultSet rs) throws SQLException {
        int reviewId = rs.getInt("ReviewID");
        int empId = rs.getInt("EmployeeID");
        int reviewerId = rs.getInt("ReviewerID");
        Date dateSql = rs.getDate("ReviewDate");
        LocalDate reviewDate = dateSql != null ? dateSql.toLocalDate() : null;
        int rating = rs.getInt("Rating");
        String comments = rs.getString("Comments");
        return new PerformanceReview(reviewId, empId, reviewerId, reviewDate, rating, comments);
    }

    @Override
    public PerformanceReview getPerformanceReviewById(int reviewId) {
        ValidationUtil.requirePositiveId(reviewId, "Review ID");
        String sql = "SELECT ReviewID, EmployeeID, ReviewerID, ReviewDate, Rating, Comments "
                + "FROM PerformanceReview WHERE ReviewID = ?";
        try {
            return dbContext.executeQuerySingle(sql, this::mapRow, reviewId);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to retrieve performance review ID " + reviewId, e);
        }
    }

    @Override
    public List<PerformanceReview> getAllPerformanceReviews() {
        String sql = "SELECT ReviewID, EmployeeID, ReviewerID, ReviewDate, Rating, Comments "
                + "FROM PerformanceReview ORDER BY ReviewID";
        try {
            return dbContext.executeQuery(sql, this::mapRow);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to retrieve performance reviews.", e);
        }
    }

    public List<PerformanceReview> getReviewsByEmployee(int employeeId) {
        String sql = "SELECT ReviewID, EmployeeID, ReviewerID, ReviewDate, Rating, Comments "
                + "FROM PerformanceReview WHERE EmployeeID = ? ORDER BY ReviewDate";
        try {
            return dbContext.executeQuery(sql, this::mapRow, employeeId);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to retrieve reviews for employee ID " + employeeId, e);
        }
    }

    @Override
    public boolean addPerformanceReview(PerformanceReview review)
            throws DuplicateReviewException, EmployeeNotFoundException {
        return submitReview(review) != null;
    }

    @Override
    public PerformanceReview submitReview(PerformanceReview review)
            throws DuplicateReviewException, EmployeeNotFoundException {
        if (review == null) {
            throw new IllegalArgumentException("Performance review cannot be null.");
        }
        ValidationUtil.requirePositiveId(review.getEmployeeId(), "Employee ID");
        ValidationUtil.requirePositiveId(review.getReviewerId(), "Reviewer ID");
        ValidationUtil.requireValidRating(review.getRating());

        if (review.getReviewDate() == null) {
            review.setReviewDate(LocalDate.now());
        }

        Employee emp = employeeService.getEmployeeById(review.getEmployeeId());
        Employee reviewer = employeeService.getEmployeeById(review.getReviewerId());
        review.setEmployee(emp);
        review.setReviewer(reviewer);

        int cycleYear = review.getReviewDate().getYear();
        List<PerformanceReview> existingReviews = getReviewsByEmployee(review.getEmployeeId());
        if (existingReviews != null) {
            for (PerformanceReview existing : existingReviews) {
                if (existing.getReviewDate() != null && existing.getReviewDate().getYear() == cycleYear) {
                    throw new DuplicateReviewException(
                            "Duplicate review detected: Employee ID " + review.getEmployeeId()
                                    + " already has a performance review in cycle year " + cycleYear + ".");
                }
            }
        }

        review.submit();
        String sql = "INSERT INTO PerformanceReview (EmployeeID, ReviewerID, ReviewDate, Rating, Comments) "
                + "VALUES (?, ?, ?, ?, ?)";
        try {
            int generatedId = dbContext.executeInsertAndReturnKey(
                    sql,
                    review.getEmployeeId(),
                    review.getReviewerId(),
                    review.getReviewDate(),
                    review.getRating(),
                    review.getComments());
            if (generatedId > 0) {
                review.setReviewId(generatedId);
            }
            return review;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to submit performance review: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updatePerformanceReview(PerformanceReview review) {
        if (review == null) {
            throw new IllegalArgumentException("Performance review cannot be null.");
        }
        ValidationUtil.requirePositiveId(review.getReviewId(), "Review ID");
        ValidationUtil.requireValidRating(review.getRating());
        String sql = "UPDATE PerformanceReview SET EmployeeID = ?, ReviewerID = ?, ReviewDate = ?, "
                + "Rating = ?, Comments = ? WHERE ReviewID = ?";
        try {
            return dbContext.executeUpdate(
                    sql,
                    review.getEmployeeId(),
                    review.getReviewerId(),
                    review.getReviewDate(),
                    review.getRating(),
                    review.getComments(),
                    review.getReviewId()) > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to update performance review ID " + review.getReviewId(), e);
        }
    }

    @Override
    public boolean deletePerformanceReview(int reviewId) {
        ValidationUtil.requirePositiveId(reviewId, "Review ID");
        String sql = "DELETE FROM PerformanceReview WHERE ReviewID = ?";
        try {
            return dbContext.executeUpdate(sql, reviewId) > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete performance review ID " + reviewId, e);
        }
    }
}
