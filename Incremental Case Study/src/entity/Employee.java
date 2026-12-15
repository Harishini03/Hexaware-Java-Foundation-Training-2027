package entity;

import exception.CircularReportingException;
import exception.InvalidLeaveRequestException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Employee {
    public static final int DEFAULT_ANNUAL_LEAVE = 20;
    public static final int DEFAULT_SICK_LEAVE = 10;
    public static final int DEFAULT_CASUAL_LEAVE = 5;

    private int employeeId;
    private String firstName;
    private String lastName;
    private String email;
    private int departmentId;
    private Department department;
    private Integer managerId;
    private Employee manager;
    private LocalDate hireDate;
    private double salary;
    private List<Employee> directReports = new ArrayList<>();
    private Map<String, Integer> leaveBalances = defaultLeaveBalances();

    public Employee() {
    }

    public Employee(int employeeId, String firstName, String lastName, String email,
                    int departmentId, Integer managerId, LocalDate hireDate, double salary) {
        this.employeeId = employeeId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.departmentId = departmentId;
        this.managerId = (managerId != null && managerId > 0) ? managerId : null;
        this.hireDate = hireDate;
        setSalary(salary);
    }

    public Employee(int employeeId, String firstName, String lastName, String email,
                    Employee manager, double salary) throws CircularReportingException {
        this.employeeId = employeeId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.hireDate = LocalDate.now();
        setManager(manager);
        setSalary(salary);
    }

    private static Map<String, Integer> defaultLeaveBalances() {
        Map<String, Integer> map = new HashMap<>();
        map.put("Annual", DEFAULT_ANNUAL_LEAVE);
        map.put("Sick", DEFAULT_SICK_LEAVE);
        map.put("Casual", DEFAULT_CASUAL_LEAVE);
        return map;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFullName() {
        return (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(int departmentId) {
        this.departmentId = departmentId;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
        if (department != null) {
            this.departmentId = department.getDepartmentId();
        }
    }

    public Integer getManagerId() {
        return managerId;
    }

    public void setManagerId(Integer managerId) throws CircularReportingException {
        if (managerId != null && this.employeeId > 0 && managerId == this.employeeId) {
            throw new CircularReportingException("An employee cannot be their own manager (Employee ID: " + employeeId + ").");
        }
        this.managerId = (managerId != null && managerId > 0) ? managerId : null;
    }

    public Employee getManager() {
        return manager;
    }

    public void setManager(Employee manager) throws CircularReportingException {
        if (manager != null) {
            if (manager == this || (this.employeeId > 0 && manager.getEmployeeId() == this.employeeId)) {
                throw new CircularReportingException("An employee cannot be their own manager.");
            }
            Employee cursor = manager.getManager();
            while (cursor != null) {
                if (cursor == this || (this.employeeId > 0 && cursor.getEmployeeId() == this.employeeId)) {
                    throw new CircularReportingException("Assigning this manager creates a circular reporting hierarchy.");
                }
                cursor = cursor.getManager();
            }
            this.managerId = manager.getEmployeeId() > 0 ? manager.getEmployeeId() : this.managerId;
            if (!manager.directReports.contains(this)) {
                manager.directReports.add(this);
            }
        } else {
            this.managerId = null;
        }
        this.manager = manager;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        if (salary < 0) {
            throw new IllegalArgumentException("Salary must be non-negative.");
        }
        this.salary = salary;
    }

    public List<Employee> getDirectReports() {
        return Collections.unmodifiableList(directReports);
    }

    public void addDirectReport(Employee report) throws CircularReportingException {
        if (report == null) {
            return;
        }
        report.setManager(this);
    }

    public Map<String, Integer> getLeaveBalances() {
        return leaveBalances;
    }

    public void setLeaveBalances(Map<String, Integer> leaveBalances) {
        this.leaveBalances = leaveBalances != null ? new HashMap<>(leaveBalances) : defaultLeaveBalances();
    }

    public int getLeaveBalance(String leaveType) {
        if (leaveType == null) {
            return 0;
        }
        for (Map.Entry<String, Integer> entry : leaveBalances.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(leaveType.trim())) {
                return entry.getValue();
            }
        }
        return DEFAULT_ANNUAL_LEAVE;
    }

    public void setLeaveBalance(String leaveType, int balance) {
        if (leaveType != null) {
            leaveBalances.put(leaveType, Math.max(0, balance));
        }
    }

    public LeaveRequest requestLeave(LeaveRequest leaveRequest) throws InvalidLeaveRequestException {
        if (leaveRequest == null) {
            throw new InvalidLeaveRequestException("Leave request cannot be null.");
        }
        leaveRequest.setEmployee(this);
        leaveRequest.validateDates();
        if (leaveRequest.getStatus() == null || leaveRequest.getStatus().isBlank()) {
            leaveRequest.setStatus("Pending");
        }
        return leaveRequest;
    }

    public double calculateAnnualBonus() {
        return salary * 0.10;
    }

    public String getRoleSummary() {
        return "Employee: " + getFullName().trim() + " (ID=" + employeeId + ", Bonus=" + String.format("%.2f", calculateAnnualBonus()) + ")";
    }

    @Override
    public String toString() {
        return "Employee{employeeId=" + employeeId
                + ", name='" + getFullName().trim() + '\''
                + ", email='" + email + '\''
                + ", departmentId=" + departmentId
                + ", managerId=" + managerId
                + ", hireDate=" + hireDate
                + ", salary=" + salary + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Employee other)) return false;
        return employeeId == other.employeeId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(employeeId);
    }
}
