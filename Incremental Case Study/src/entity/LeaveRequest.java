package entity;

import exception.InvalidLeaveRequestException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class LeaveRequest {
    private int leaveId;
    private int employeeId;
    private Employee employee;
    private String leaveType;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status = "Pending";

    public LeaveRequest() {
    }

    public LeaveRequest(int leaveId, int employeeId, String leaveType,
                        LocalDate startDate, LocalDate endDate, String status) {
        this.leaveId = leaveId;
        this.employeeId = employeeId;
        this.leaveType = leaveType;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = (status != null && !status.isBlank()) ? status : "Pending";
    }

    public LeaveRequest(int leaveId, Employee employee, String leaveType,
                        LocalDate startDate, LocalDate endDate, String status) {
        this(leaveId, employee != null ? employee.getEmployeeId() : 0, leaveType, startDate, endDate, status);
        this.employee = employee;
    }

    public int getLeaveId() {
        return leaveId;
    }

    public void setLeaveId(int leaveId) {
        this.leaveId = leaveId;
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

    public String getLeaveType() {
        return leaveType;
    }

    public void setLeaveType(String leaveType) {
        this.leaveType = leaveType;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = (status != null && !status.isBlank()) ? status : "Pending";
    }

    public void validateDates() throws InvalidLeaveRequestException {
        if (startDate == null || endDate == null) {
            throw new InvalidLeaveRequestException("Start date and end date are required.");
        }
        if (endDate.isBefore(startDate)) {
            throw new InvalidLeaveRequestException(
                    "End date (" + endDate + ") cannot be before start date (" + startDate + ").");
        }
    }

    public boolean overlaps(LeaveRequest other) {
        if (other == null || startDate == null || endDate == null
                || other.startDate == null || other.endDate == null) {
            return false;
        }
        return !this.endDate.isBefore(other.startDate) && !this.startDate.isAfter(other.endDate);
    }

    public void approve() {
        this.status = "Approved";
    }

    public void reject() {
        this.status = "Rejected";
    }

    public long calculateDays() throws InvalidLeaveRequestException {
        validateDates();
        return ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }

    @Override
    public String toString() {
        return "LeaveRequest{leaveId=" + leaveId
                + ", employeeId=" + employeeId
                + ", leaveType='" + leaveType + '\''
                + ", startDate=" + startDate
                + ", endDate=" + endDate
                + ", status='" + status + "'}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LeaveRequest other)) return false;
        return leaveId == other.leaveId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(leaveId);
    }
}
