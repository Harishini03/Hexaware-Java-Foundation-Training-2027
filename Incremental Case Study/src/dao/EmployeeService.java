package dao;

import entity.Employee;
import exception.CircularReportingException;
import exception.EmployeeNotFoundException;
import util.DBConnection;
import util.ValidationUtil;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class EmployeeService implements IEmployeeService {
    private static Connection connection;
    private final DatabaseContext dbContext;

    public EmployeeService() {
        try {
            connection = DBConnection.getConnection();
            this.dbContext = new DatabaseContext(connection);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to establish database connection in EmployeeService.", e);
        }
    }

    public EmployeeService(Connection conn) {
        connection = conn;
        this.dbContext = new DatabaseContext(conn);
    }

    public EmployeeService(DatabaseContext dbContext) {
        this.dbContext = dbContext;
    }

    private Employee mapRow(ResultSet rs) throws SQLException {
        int empId = rs.getInt("EmployeeID");
        String firstName = rs.getString("FirstName");
        String lastName = rs.getString("LastName");
        String email = rs.getString("Email");
        int deptId = rs.getInt("DepartmentID");
        int mgrVal = rs.getInt("ManagerID");
        Integer managerId = rs.wasNull() ? null : mgrVal;
        Date sqlDate = rs.getDate("HireDate");
        LocalDate hireDate = sqlDate != null ? sqlDate.toLocalDate() : null;
        double salary = rs.getDouble("Salary");
        return new Employee(empId, firstName, lastName, email, deptId, managerId, hireDate, salary);
    }

    @Override
    public Employee getEmployeeById(int employeeId) throws EmployeeNotFoundException {
        ValidationUtil.requirePositiveId(employeeId, "Employee ID");
        String sql = "SELECT EmployeeID, FirstName, LastName, Email, DepartmentID, ManagerID, HireDate, Salary "
                + "FROM Employee WHERE EmployeeID = ?";
        try {
            Employee employee = dbContext.executeQuerySingle(sql, this::mapRow, employeeId);
            if (employee == null) {
                throw new EmployeeNotFoundException("Employee not found with ID: " + employeeId);
            }
            return employee;
        } catch (SQLException e) {
            throw new EmployeeNotFoundException("Error retrieving employee with ID: " + employeeId, e);
        }
    }

    @Override
    public List<Employee> getAllEmployees() {
        String sql = "SELECT EmployeeID, FirstName, LastName, Email, DepartmentID, ManagerID, HireDate, Salary "
                + "FROM Employee ORDER BY EmployeeID";
        try {
            return dbContext.executeQuery(sql, this::mapRow);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to fetch all employees.", e);
        }
    }

    @Override
    public boolean addEmployee(Employee employee) throws CircularReportingException {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null.");
        }
        ValidationUtil.requireNonBlank(employee.getFirstName(), "First name");
        ValidationUtil.requireNonBlank(employee.getLastName(), "Last name");
        ValidationUtil.requireValidEmail(employee.getEmail());
        ValidationUtil.requireNonNegative(employee.getSalary(), "Salary");
        if (employee.getManagerId() != null && employee.getEmployeeId() > 0
                && employee.getManagerId().equals(employee.getEmployeeId())) {
            throw new CircularReportingException("An employee cannot be their own manager.");
        }

        String sql = "INSERT INTO Employee (FirstName, LastName, Email, DepartmentID, ManagerID, HireDate, Salary) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try {
            int generatedId = dbContext.executeInsertAndReturnKey(
                    sql,
                    employee.getFirstName().trim(),
                    employee.getLastName().trim(),
                    employee.getEmail().trim(),
                    employee.getDepartmentId(),
                    employee.getManagerId(),
                    employee.getHireDate() != null ? employee.getHireDate() : LocalDate.now(),
                    employee.getSalary());
            if (generatedId > 0) {
                employee.setEmployeeId(generatedId);
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to add employee: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updateEmployee(Employee employee) throws EmployeeNotFoundException, CircularReportingException {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null.");
        }
        ValidationUtil.requirePositiveId(employee.getEmployeeId(), "Employee ID");
        ValidationUtil.requireNonBlank(employee.getFirstName(), "First name");
        ValidationUtil.requireNonBlank(employee.getLastName(), "Last name");
        ValidationUtil.requireValidEmail(employee.getEmail());
        ValidationUtil.requireNonNegative(employee.getSalary(), "Salary");

        getEmployeeById(employee.getEmployeeId());
        if (employee.getManagerId() != null) {
            validateNoReportingCycle(employee.getEmployeeId(), employee.getManagerId());
        }

        String sql = "UPDATE Employee SET FirstName = ?, LastName = ?, Email = ?, DepartmentID = ?, "
                + "ManagerID = ?, HireDate = ?, Salary = ? WHERE EmployeeID = ?";
        try {
            return dbContext.executeUpdate(
                    sql,
                    employee.getFirstName().trim(),
                    employee.getLastName().trim(),
                    employee.getEmail().trim(),
                    employee.getDepartmentId(),
                    employee.getManagerId(),
                    employee.getHireDate() != null ? employee.getHireDate() : LocalDate.now(),
                    employee.getSalary(),
                    employee.getEmployeeId()) > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to update employee: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteEmployee(int employeeId) throws EmployeeNotFoundException {
        ValidationUtil.requirePositiveId(employeeId, "Employee ID");
        getEmployeeById(employeeId);
        String sql = "DELETE FROM Employee WHERE EmployeeID = ?";
        try {
            return dbContext.executeUpdate(sql, employeeId) > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete employee ID " + employeeId + ": " + e.getMessage(), e);
        }
    }

    @Override
    public boolean assignManager(int employeeId, int managerId)
            throws EmployeeNotFoundException, CircularReportingException {
        ValidationUtil.requirePositiveId(employeeId, "Employee ID");
        ValidationUtil.requirePositiveId(managerId, "Manager ID");

        if (employeeId == managerId) {
            throw new CircularReportingException(
                    "An employee cannot be their own manager (Employee ID: " + employeeId + ").");
        }

        getEmployeeById(employeeId);
        getEmployeeById(managerId);
        validateNoReportingCycle(employeeId, managerId);

        String sql = "UPDATE Employee SET ManagerID = ? WHERE EmployeeID = ?";
        try {
            return Boolean.TRUE.equals(dbContext.executeInTransaction(
                    ctx -> ctx.executeUpdate(sql, managerId, employeeId) > 0));
        } catch (CircularReportingException | EmployeeNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to assign manager.", e);
        }
    }

    private void validateNoReportingCycle(int employeeId, int proposedManagerId)
            throws CircularReportingException {
        if (employeeId == proposedManagerId) {
            throw new CircularReportingException(
                    "An employee cannot be their own manager (Employee ID: " + employeeId + ").");
        }
        List<Employee> allEmployees = getAllEmployees();
        Map<Integer, Integer> managerByEmployee = allEmployees.stream()
                .filter(e -> e.getManagerId() != null)
                .collect(Collectors.toMap(Employee::getEmployeeId, Employee::getManagerId, (a, b) -> b));

        Set<Integer> visited = new HashSet<>();
        Integer current = proposedManagerId;
        while (current != null) {
            if (current == employeeId) {
                throw new CircularReportingException(
                        "Circular reporting hierarchy detected: assigning manager " + proposedManagerId
                                + " to employee " + employeeId + " creates a cycle.");
            }
            if (!visited.add(current)) {
                break;
            }
            current = managerByEmployee.get(current);
        }
    }

    @Override
    public List<Employee> getDirectReports(int managerId) throws EmployeeNotFoundException {
        ValidationUtil.requirePositiveId(managerId, "Manager ID");
        getEmployeeById(managerId);
        String sql = "SELECT EmployeeID, FirstName, LastName, Email, DepartmentID, ManagerID, HireDate, Salary "
                + "FROM Employee WHERE ManagerID = ? ORDER BY EmployeeID";
        try {
            return dbContext.executeQuery(sql, this::mapRow, managerId);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to fetch direct reports for manager ID " + managerId, e);
        }
    }
}
