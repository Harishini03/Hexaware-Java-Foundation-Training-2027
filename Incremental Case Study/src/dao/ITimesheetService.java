package dao;

import entity.Employee;
import entity.PayrollRecord;
import entity.Timesheet;
import exception.EmployeeNotFoundException;
import exception.InvalidTimesheetException;
import java.util.List;

public interface ITimesheetService {
    Timesheet getTimesheetById(int timesheetId);

    List<Timesheet> getAllTimesheets();

    boolean addTimesheet(Timesheet timesheet) throws InvalidTimesheetException, EmployeeNotFoundException;

    boolean updateTimesheet(Timesheet timesheet) throws InvalidTimesheetException;

    boolean deleteTimesheet(int timesheetId);

    Timesheet submitTimesheet(Timesheet timesheet) throws InvalidTimesheetException, EmployeeNotFoundException;

    PayrollRecord calculatePayroll(Employee employee, List<Timesheet> employeeTimesheets);
}
