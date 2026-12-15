package dao;

import entity.Employee;
import entity.LeaveRequest;
import exception.EmployeeNotFoundException;
import exception.InsufficientLeaveBalanceException;
import exception.InvalidLeaveRequestException;
import exception.UnauthorizedApprovalException;
import util.DBConnection;
import util.ValidationUtil;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class LeaveRequestService implements ILeaveRequestService {
    private static Connection connection;
    private final DatabaseContext dbContext;
    private final IEmployeeService employeeService;

    public LeaveRequestService() {
        try {
            connection = DBConnection.getConnection();
            this.dbContext = new DatabaseContext(connection);
            this.employeeService = new EmployeeService(this.dbContext);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to establish database connection in LeaveRequestService.", e);
        }
    }

    public LeaveRequestService(Connection conn) {
        connection = conn;
        this.dbContext = new DatabaseContext(conn);
        this.employeeService = new EmployeeService(this.dbContext);
    }

    public LeaveRequestService(DatabaseContext dbContext, IEmployeeService employeeService) {
        this.dbContext = dbContext;
        this.employeeService = employeeService;
    }

    private LeaveRequest mapRow(ResultSet rs) throws SQLException {
        int leaveId = rs.getInt("LeaveID");
        int empId = rs.getInt("EmployeeID");
        String leaveType = rs.getString("LeaveType");
        Date startSql = rs.getDate("StartDate");
        Date endSql = rs.getDate("EndDate");
        LocalDate start = startSql != null ? startSql.toLocalDate() : null;
        LocalDate end = endSql != null ? endSql.toLocalDate() : null;
        String status = rs.getString("Status");
        return new LeaveRequest(leaveId, empId, leaveType, start, end, status);
    }

    @Override
    public LeaveRequest getLeaveRequestById(int leaveRequestId) {
        ValidationUtil.requirePositiveId(leaveRequestId, "Leave ID");
        String sql = "SELECT LeaveID, EmployeeID, LeaveType, StartDate, EndDate, Status "
                + "FROM LeaveRequest WHERE LeaveID = ?";
        try {
            return dbContext.executeQuerySingle(sql, this::mapRow, leaveRequestId);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to retrieve leave request ID " + leaveRequestId, e);
        }
    }

    @Override
    public List<LeaveRequest> getAllLeaveRequests() {
        String sql = "SELECT LeaveID, EmployeeID, LeaveType, StartDate, EndDate, Status "
                + "FROM LeaveRequest ORDER BY LeaveID";
        try {
            return dbContext.executeQuery(sql, this::mapRow);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to retrieve leave requests.", e);
        }
    }

    public List<LeaveRequest> getLeaveRequestsByEmployee(int employeeId) {
        String sql = "SELECT LeaveID, EmployeeID, LeaveType, StartDate, EndDate, Status "
                + "FROM LeaveRequest WHERE EmployeeID = ? ORDER BY StartDate";
        try {
            return dbContext.executeQuery(sql, this::mapRow, employeeId);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to retrieve leave requests for employee ID " + employeeId, e);
        }
    }

    @Override
    public boolean addLeaveRequest(LeaveRequest leaveRequest)
            throws InvalidLeaveRequestException, InsufficientLeaveBalanceException, EmployeeNotFoundException {
        return requestLeave(leaveRequest) != null;
    }

    @Override
    public LeaveRequest requestLeave(LeaveRequest leaveRequest)
            throws InvalidLeaveRequestException, InsufficientLeaveBalanceException, EmployeeNotFoundException {
        if (leaveRequest == null) {
            throw new InvalidLeaveRequestException("Leave request cannot be null.");
        }
        ValidationUtil.requireNonBlank(leaveRequest.getLeaveType(), "Leave type");
        leaveRequest.validateDates();

        int empId = leaveRequest.getEmployeeId();
        ValidationUtil.requirePositiveId(empId, "Employee ID");
        Employee employee = employeeService.getEmployeeById(empId);
        leaveRequest.setEmployee(employee);

        List<LeaveRequest> existingRequests = getLeaveRequestsByEmployee(empId);
        if (existingRequests != null) {
            for (LeaveRequest existing : existingRequests) {
                if ("Approved".equalsIgnoreCase(existing.getStatus())
                        && existing.getLeaveId() != leaveRequest.getLeaveId()
                        && leaveRequest.overlaps(existing)) {
                    throw new InvalidLeaveRequestException(
                            "Requested leave (" + leaveRequest.getStartDate() + " to " + leaveRequest.getEndDate()
                                    + ") overlaps with an already-approved leave (LeaveID: " + existing.getLeaveId() + ").");
                }
            }
        }

        int requestedDays = (int) leaveRequest.calculateDays();
        int remainingBalance = computeRemainingBalance(employee, leaveRequest.getLeaveType(), existingRequests);
        if (requestedDays > remainingBalance) {
            throw new InsufficientLeaveBalanceException(
                    "Insufficient " + leaveRequest.getLeaveType() + " leave balance. Requested: "
                            + requestedDays + " day(s), Remaining: " + remainingBalance + " day(s).");
        }

        if (leaveRequest.getStatus() == null || leaveRequest.getStatus().isBlank()) {
            leaveRequest.setStatus("Pending");
        }

        String sql = "INSERT INTO LeaveRequest (EmployeeID, LeaveType, StartDate, EndDate, Status) "
                + "VALUES (?, ?, ?, ?, ?)";
        try {
            int generatedId = dbContext.executeInsertAndReturnKey(
                    sql,
                    empId,
                    leaveRequest.getLeaveType().trim(),
                    leaveRequest.getStartDate(),
                    leaveRequest.getEndDate(),
                    leaveRequest.getStatus());
            if (generatedId > 0) {
                leaveRequest.setLeaveId(generatedId);
            }
            return leaveRequest;
        } catch (SQLException e) {
            throw new InvalidLeaveRequestException("Failed to persist leave request.", e);
        }
    }

    @Override
    public boolean updateLeaveRequest(LeaveRequest leaveRequest) throws InvalidLeaveRequestException {
        if (leaveRequest == null) {
            throw new InvalidLeaveRequestException("Leave request cannot be null.");
        }
        ValidationUtil.requirePositiveId(leaveRequest.getLeaveId(), "Leave ID");
        leaveRequest.validateDates();
        String sql = "UPDATE LeaveRequest SET EmployeeID = ?, LeaveType = ?, StartDate = ?, EndDate = ?, Status = ? "
                + "WHERE LeaveID = ?";
        try {
            return dbContext.executeUpdate(
                    sql,
                    leaveRequest.getEmployeeId(),
                    leaveRequest.getLeaveType(),
                    leaveRequest.getStartDate(),
                    leaveRequest.getEndDate(),
                    leaveRequest.getStatus(),
                    leaveRequest.getLeaveId()) > 0;
        } catch (SQLException e) {
            throw new InvalidLeaveRequestException("Failed to update leave request.", e);
        }
    }

    @Override
    public boolean deleteLeaveRequest(int leaveRequestId) {
        ValidationUtil.requirePositiveId(leaveRequestId, "Leave ID");
        String sql = "DELETE FROM LeaveRequest WHERE LeaveID = ?";
        try {
            return dbContext.executeUpdate(sql, leaveRequestId) > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete leave request ID " + leaveRequestId, e);
        }
    }

    @Override
    public boolean approveLeave(int leaveRequestId, int approverId)
            throws UnauthorizedApprovalException, InvalidLeaveRequestException, EmployeeNotFoundException {
        ValidationUtil.requirePositiveId(leaveRequestId, "Leave ID");
        ValidationUtil.requirePositiveId(approverId, "Approver ID");

        LeaveRequest request = getLeaveRequestById(leaveRequestId);
        if (request == null) {
            throw new InvalidLeaveRequestException("Leave request not found with ID: " + leaveRequestId);
        }

        Employee requester = request.getEmployee() != null
                ? request.getEmployee()
                : employeeService.getEmployeeById(request.getEmployeeId());
        if (requester == null) {
            throw new EmployeeNotFoundException("Employee not found with ID: " + request.getEmployeeId());
        }

        if (requester.getManagerId() == null || requester.getManagerId() != approverId) {
            throw new UnauthorizedApprovalException(
                    "User ID " + approverId + " is not authorized to approve leave for employee ID "
                            + requester.getEmployeeId() + ".");
        }

        int days = (int) request.calculateDays();
        request.approve();

        String sql = "UPDATE LeaveRequest SET Status = ? WHERE LeaveID = ?";
        try {
            dbContext.beginTransaction();
            int updated = dbContext.executeUpdate(sql, request.getStatus(), leaveRequestId);
            int currentBalance = requester.getLeaveBalance(request.getLeaveType());
            requester.setLeaveBalance(request.getLeaveType(), Math.max(0, currentBalance - days));
            dbContext.commitTransaction();
            return updated > 0;
        } catch (SQLException e) {
            try {
                dbContext.rollbackTransaction();
            } catch (SQLException rollbackEx) {
                e.addSuppressed(rollbackEx);
            }
            throw new InvalidLeaveRequestException("Failed to approve leave request ID " + leaveRequestId, e);
        }
    }

    @Override
    public boolean rejectLeave(int leaveRequestId, int approverId)
            throws UnauthorizedApprovalException, InvalidLeaveRequestException, EmployeeNotFoundException {
        ValidationUtil.requirePositiveId(leaveRequestId, "Leave ID");
        ValidationUtil.requirePositiveId(approverId, "Approver ID");

        LeaveRequest request = getLeaveRequestById(leaveRequestId);
        if (request == null) {
            throw new InvalidLeaveRequestException("Leave request not found with ID: " + leaveRequestId);
        }

        Employee requester = employeeService.getEmployeeById(request.getEmployeeId());
        if (requester.getManagerId() == null || requester.getManagerId() != approverId) {
            throw new UnauthorizedApprovalException(
                    "User ID " + approverId + " is not authorized to reject leave for employee ID "
                            + requester.getEmployeeId() + ".");
        }

        request.reject();
        String sql = "UPDATE LeaveRequest SET Status = ? WHERE LeaveID = ?";
        try {
            return dbContext.executeUpdate(sql, request.getStatus(), leaveRequestId) > 0;
        } catch (SQLException e) {
            throw new InvalidLeaveRequestException("Failed to reject leave request ID " + leaveRequestId, e);
        }
    }

    @Override
    public int getRemainingLeaveBalance(int employeeId, String leaveType) throws EmployeeNotFoundException {
        ValidationUtil.requirePositiveId(employeeId, "Employee ID");
        ValidationUtil.requireNonBlank(leaveType, "Leave type");
        Employee employee = employeeService.getEmployeeById(employeeId);
        List<LeaveRequest> existingRequests = getLeaveRequestsByEmployee(employeeId);
        return computeRemainingBalance(employee, leaveType, existingRequests);
    }

    private int computeRemainingBalance(Employee employee, String leaveType, List<LeaveRequest> existingRequests) {
        int baseBalance = employee.getLeaveBalance(leaveType);
        if (existingRequests == null || existingRequests.isEmpty()) {
            return baseBalance;
        }
        int usedDays = 0;
        for (LeaveRequest req : existingRequests) {
            if ("Approved".equalsIgnoreCase(req.getStatus())
                    && leaveType.equalsIgnoreCase(req.getLeaveType())) {
                try {
                    usedDays += (int) req.calculateDays();
                } catch (InvalidLeaveRequestException ignored) {
                    // Ignore malformed historical rows
                }
            }
        }
        return Math.max(0, baseBalance - usedDays);
    }
}
