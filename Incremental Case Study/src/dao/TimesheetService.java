package dao;

import entity.Employee;
import entity.PayrollRecord;
import entity.Timesheet;
import exception.EmployeeNotFoundException;
import exception.InvalidTimesheetException;
import util.DBConnection;
import util.ValidationUtil;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class TimesheetService implements ITimesheetService {
    private static Connection connection;
    private final DatabaseContext dbContext;
    private final IEmployeeService employeeService;

    public TimesheetService() {
        try {
            connection = DBConnection.getConnection();
            this.dbContext = new DatabaseContext(connection);
            this.employeeService = new EmployeeService(this.dbContext);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to establish database connection in TimesheetService.", e);
        }
    }

    public TimesheetService(Connection conn) {
        connection = conn;
        this.dbContext = new DatabaseContext(conn);
        this.employeeService = new EmployeeService(this.dbContext);
    }

    public TimesheetService(DatabaseContext dbContext, IEmployeeService employeeService) {
        this.dbContext = dbContext;
        this.employeeService = employeeService;
    }

    private Timesheet mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("TimesheetID");
        int empId = rs.getInt("EmployeeID");
        Date dateSql = rs.getDate("WorkDate");
        LocalDate workDate = dateSql != null ? dateSql.toLocalDate() : null;
        double hoursWorked = rs.getDouble("HoursWorked");
        double overtimeHours = rs.getDouble("OvertimeHours");
        return new Timesheet(id, empId, workDate, hoursWorked, overtimeHours);
    }

    @Override
    public Timesheet getTimesheetById(int timesheetId) {
        ValidationUtil.requirePositiveId(timesheetId, "Timesheet ID");
        String sql = "SELECT TimesheetID, EmployeeID, WorkDate, HoursWorked, OvertimeHours "
                + "FROM Timesheet WHERE TimesheetID = ?";
        try {
            return dbContext.executeQuerySingle(sql, this::mapRow, timesheetId);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to retrieve timesheet ID " + timesheetId, e);
        }
    }

    @Override
    public List<Timesheet> getAllTimesheets() {
        String sql = "SELECT TimesheetID, EmployeeID, WorkDate, HoursWorked, OvertimeHours "
                + "FROM Timesheet ORDER BY TimesheetID";
        try {
            return dbContext.executeQuery(sql, this::mapRow);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to retrieve timesheets.", e);
        }
    }

    @Override
    public boolean addTimesheet(Timesheet timesheet) throws InvalidTimesheetException, EmployeeNotFoundException {
        return submitTimesheet(timesheet) != null;
    }

    @Override
    public Timesheet submitTimesheet(Timesheet timesheet) throws InvalidTimesheetException, EmployeeNotFoundException {
        if (timesheet == null) {
            throw new InvalidTimesheetException("Timesheet cannot be null.");
        }
        timesheet.validateHours();
        if (timesheet.getWorkDate() == null) {
            timesheet.setWorkDate(LocalDate.now());
        }

        ValidationUtil.requirePositiveId(timesheet.getEmployeeId(), "Employee ID");
        Employee employee = employeeService.getEmployeeById(timesheet.getEmployeeId());
        timesheet.setEmployee(employee);

        String sql = "INSERT INTO Timesheet (EmployeeID, WorkDate, HoursWorked, OvertimeHours) VALUES (?, ?, ?, ?)";
        try {
            int generatedId = dbContext.executeInsertAndReturnKey(
                    sql,
                    timesheet.getEmployeeId(),
                    timesheet.getWorkDate(),
                    timesheet.getHoursWorked(),
                    timesheet.getOvertimeHours());
            if (generatedId > 0) {
                timesheet.setTimesheetId(generatedId);
            }
            return timesheet;
        } catch (SQLException e) {
            throw new InvalidTimesheetException("Failed to persist timesheet.", e);
        }
    }

    @Override
    public boolean updateTimesheet(Timesheet timesheet) throws InvalidTimesheetException {
        if (timesheet == null) {
            throw new InvalidTimesheetException("Timesheet cannot be null.");
        }
        ValidationUtil.requirePositiveId(timesheet.getTimesheetId(), "Timesheet ID");
        timesheet.validateHours();
        String sql = "UPDATE Timesheet SET EmployeeID = ?, WorkDate = ?, HoursWorked = ?, OvertimeHours = ? "
                + "WHERE TimesheetID = ?";
        try {
            return dbContext.executeUpdate(
                    sql,
                    timesheet.getEmployeeId(),
                    timesheet.getWorkDate(),
                    timesheet.getHoursWorked(),
                    timesheet.getOvertimeHours(),
                    timesheet.getTimesheetId()) > 0;
        } catch (SQLException e) {
            throw new InvalidTimesheetException("Failed to update timesheet.", e);
        }
    }

    @Override
    public boolean deleteTimesheet(int timesheetId) {
        ValidationUtil.requirePositiveId(timesheetId, "Timesheet ID");
        String sql = "DELETE FROM Timesheet WHERE TimesheetID = ?";
        try {
            return dbContext.executeUpdate(sql, timesheetId) > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete timesheet ID " + timesheetId, e);
        }
    }

    @Override
    public PayrollRecord calculatePayroll(Employee employee, List<Timesheet> employeeTimesheets) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null.");
        }
        double monthlyBase = employee.getSalary() / 12.0;
        double totalOvertime = 0.0;
        if (employeeTimesheets != null) {
            totalOvertime = employeeTimesheets.stream()
                    .filter(t -> t != null && t.getEmployeeId() == employee.getEmployeeId())
                    .mapToDouble(Timesheet::getOvertimeHours)
                    .sum();
        }
        double hourlyRate = monthlyBase / 160.0;
        double grossPay = monthlyBase + (totalOvertime * hourlyRate * 1.5);
        double deductions = grossPay * 0.12;
        return new PayrollRecord(employee.getEmployeeId(), employee, grossPay, deductions);
    }
}
