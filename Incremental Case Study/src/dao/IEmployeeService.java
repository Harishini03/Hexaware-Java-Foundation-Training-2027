package dao;

import entity.Employee;
import exception.CircularReportingException;
import exception.EmployeeNotFoundException;
import java.util.List;

public interface IEmployeeService {
    Employee getEmployeeById(int employeeId) throws EmployeeNotFoundException;

    List<Employee> getAllEmployees();

    boolean addEmployee(Employee employee) throws CircularReportingException;

    boolean updateEmployee(Employee employee) throws EmployeeNotFoundException, CircularReportingException;

    boolean deleteEmployee(int employeeId) throws EmployeeNotFoundException;

    boolean assignManager(int employeeId, int managerId) throws EmployeeNotFoundException, CircularReportingException;

    List<Employee> getDirectReports(int managerId) throws EmployeeNotFoundException;
}
