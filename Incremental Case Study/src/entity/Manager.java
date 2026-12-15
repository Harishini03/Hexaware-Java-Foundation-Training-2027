package entity;

import exception.CircularReportingException;
import exception.UnauthorizedApprovalException;
import java.time.LocalDate;

public class Manager extends Employee {

    public Manager() {
        super();
    }

    public Manager(int employeeId, String firstName, String lastName, String email,
                   int departmentId, Integer managerId, LocalDate hireDate, double salary) {
        super(employeeId, firstName, lastName, email, departmentId, managerId, hireDate, salary);
    }

    public Manager(int employeeId, String firstName, String lastName, String email,
                   Employee manager, double salary) throws CircularReportingException {
        super(employeeId, firstName, lastName, email, manager, salary);
    }

    public void approveLeave(LeaveRequest leaveRequest) throws UnauthorizedApprovalException {
        if (leaveRequest == null || leaveRequest.getEmployee() == null) {
            throw new UnauthorizedApprovalException("Leave request or requester is missing.");
        }
        Employee requester = leaveRequest.getEmployee();
        boolean isManager = (requester.getManager() != null && requester.getManager().getEmployeeId() == this.getEmployeeId())
                || (requester.getManagerId() != null && requester.getManagerId() == this.getEmployeeId());
        if (!isManager) {
            throw new UnauthorizedApprovalException(
                    "Employee " + this.getEmployeeId() + " is not authorized to approve leave for employee " + requester.getEmployeeId() + ".");
        }
        leaveRequest.approve();
    }

    public PerformanceReview conductReview(Employee employee) {
        return conductReview(employee, 3, "Completed review by " + getFullName().trim());
    }

    public PerformanceReview conductReview(Employee employee, int rating, String comments) {
        PerformanceReview review = new PerformanceReview();
        review.setEmployee(employee);
        review.setReviewer(this);
        review.setReviewDate(LocalDate.now());
        review.setRating(rating);
        review.setComments(comments);
        review.submit();
        return review;
    }

    @Override
    public double calculateAnnualBonus() {
        return getSalary() * 0.15 + (getDirectReports().size() * 500.0);
    }

    @Override
    public String getRoleSummary() {
        return "Manager: " + getFullName().trim()
                + " (ID=" + getEmployeeId()
                + ", DirectReports=" + getDirectReports().size()
                + ", Bonus=" + String.format("%.2f", calculateAnnualBonus()) + ")";
    }
}
