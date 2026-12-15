package entity;

import exception.InvalidTimesheetException;
import java.time.LocalDate;
import java.util.Objects;

public class Timesheet {
    private int timesheetId;
    private int employeeId;
    private Employee employee;
    private LocalDate workDate;
    private double hoursWorked;
    private double overtimeHours;

    public Timesheet() {
    }

    public Timesheet(int timesheetId, int employeeId, LocalDate workDate,
                     double hoursWorked, double overtimeHours) {
        this.timesheetId = timesheetId;
        this.employeeId = employeeId;
        this.workDate = workDate;
        this.hoursWorked = hoursWorked;
        this.overtimeHours = overtimeHours;
    }

    public Timesheet(int timesheetId, Employee employee, LocalDate workDate,
                     double hoursWorked, double overtimeHours) {
        this(timesheetId, employee != null ? employee.getEmployeeId() : 0, workDate, hoursWorked, overtimeHours);
        this.employee = employee;
    }

    public int getTimesheetId() {
        return timesheetId;
    }

    public void setTimesheetId(int timesheetId) {
        this.timesheetId = timesheetId;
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

    public LocalDate getWorkDate() {
        return workDate;
    }

    public void setWorkDate(LocalDate workDate) {
        this.workDate = workDate;
    }

    public double getHoursWorked() {
        return hoursWorked;
    }

    public void setHoursWorked(double hoursWorked) {
        this.hoursWorked = hoursWorked;
    }

    public double getOvertimeHours() {
        return overtimeHours;
    }

    public void setOvertimeHours(double overtimeHours) {
        this.overtimeHours = overtimeHours;
    }

    public void validateHours() throws InvalidTimesheetException {
        if (hoursWorked < 0 || hoursWorked > 24) {
            throw new InvalidTimesheetException(
                    "Hours worked (" + hoursWorked + ") must be between 0 and 24 for a single day.");
        }
        if (overtimeHours < 0 || overtimeHours > 24) {
            throw new InvalidTimesheetException(
                    "Overtime hours (" + overtimeHours + ") must be between 0 and 24.");
        }
    }

    @Override
    public String toString() {
        return "Timesheet{timesheetId=" + timesheetId
                + ", employeeId=" + employeeId
                + ", workDate=" + workDate
                + ", hoursWorked=" + hoursWorked
                + ", overtimeHours=" + overtimeHours + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Timesheet other)) return false;
        return timesheetId == other.timesheetId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(timesheetId);
    }
}
