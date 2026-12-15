package main;

import dao.DepartmentService;
import dao.EmployeeService;
import dao.IDepartmentService;
import dao.IEmployeeService;
import dao.ILeaveRequestService;
import dao.IPerformanceReviewService;
import dao.IPlantService;
import dao.ITimesheetService;
import dao.LeaveRequestService;
import dao.PerformanceReviewService;
import dao.PlantService;
import dao.ReportGenerator;
import dao.TimesheetService;
import entity.Department;
import entity.Employee;
import entity.LeaveRequest;
import entity.Manager;
import entity.PayrollRecord;
import entity.PerformanceReview;
import entity.Plant;
import entity.Timesheet;
import exception.CircularReportingException;
import exception.DuplicateReviewException;
import exception.EmployeeNotFoundException;
import exception.InsufficientLeaveBalanceException;
import exception.InvalidLeaveRequestException;
import exception.InvalidTimesheetException;
import exception.UnauthorizedApprovalException;
import util.DBConnection;

import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class MainModule {

    private final Scanner scanner = new Scanner(System.in);
    private final ReportGenerator reportGenerator = new ReportGenerator();

    private IEmployeeService employeeService;
    private IDepartmentService departmentService;
    private IPlantService plantService;
    private ILeaveRequestService leaveRequestService;
    private ITimesheetService timesheetService;
    private IPerformanceReviewService reviewService;

    public static void main(String[] args) {
        new MainModule().run();
    }

    private boolean ensureServicesInitialized() {
        if (employeeService != null) {
            return true;
        }
        try {
            employeeService = new EmployeeService();
            departmentService = new DepartmentService();
            plantService = new PlantService();
            leaveRequestService = new LeaveRequestService();
            timesheetService = new TimesheetService();
            reviewService = new PerformanceReviewService();
            return true;
        } catch (RuntimeException e) {
            System.out.println("Database connection unavailable: " + e.getMessage());
            if (e.getCause() != null) {
                System.out.println("Cause: " + e.getCause().getMessage());
            }
            System.out.println("Check db.properties and ensure WorkHubDB is running in MySQL.");
            return false;
        }
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Select an option: ");
            switch (choice) {
                case 1 -> handleEmployeeMenu();
                case 2 -> handleDepartmentMenu();
                case 3 -> handlePlantMenu();
                case 4 -> handleLeaveRequestMenu();
                case 5 -> handleTimesheetMenu();
                case 6 -> handlePerformanceReviewMenu();
                case 7 -> runDomainOopDemo();
                case 8 -> handleReportsMenu();
                case 9 -> runConcurrencyDemo();
                case 0 -> {
                    running = false;
                    closeResources();
                    System.out.println("Exiting WorkHub. Goodbye!");
                }
                default -> System.out.println("Invalid option. Please choose 0-9.");
            }
        }
    }

    private void printMainMenu() {
        System.out.println("\n=== WorkHub - Employee and HR Management System ===");
        System.out.println("1. Employee Operations");
        System.out.println("2. Department Operations");
        System.out.println("3. Plant Operations");
        System.out.println("4. Leave Request Operations");
        System.out.println("5. Timesheet Operations");
        System.out.println("6. Performance Review Operations");
        System.out.println("7. Domain Model & OOP Polymorphism Demo");
        System.out.println("8. Reports (ReportGenerator)");
        System.out.println("9. Concurrency Demo");
        System.out.println("0. Exit");
    }

    private void handleEmployeeMenu() {
        if (!ensureServicesInitialized()) return;
        System.out.println("\n--- Employee Operations ---");
        System.out.println("1. Get Employee By ID");
        System.out.println("2. Get All Employees");
        System.out.println("3. Add Employee");
        System.out.println("4. Update Employee");
        System.out.println("5. Delete Employee");
        System.out.println("6. Assign Manager");
        System.out.println("7. Get Direct Reports");
        int choice = readInt("Choose: ");
        try {
            switch (choice) {
                case 1 -> {
                    int id = readInt("Employee ID: ");
                    System.out.println(employeeService.getEmployeeById(id));
                }
                case 2 -> employeeService.getAllEmployees().forEach(System.out::println);
                case 3 -> {
                    Employee emp = readEmployeeInput(false);
                    boolean added = employeeService.addEmployee(emp);
                    System.out.println(added ? "Added: " + emp : "Failed to add employee.");
                }
                case 4 -> {
                    Employee emp = readEmployeeInput(true);
                    boolean updated = employeeService.updateEmployee(emp);
                    System.out.println(updated ? "Employee updated." : "Update failed.");
                }
                case 5 -> {
                    int id = readInt("Employee ID to delete: ");
                    System.out.println(employeeService.deleteEmployee(id) ? "Employee deleted." : "Delete failed.");
                }
                case 6 -> {
                    int empId = readInt("Employee ID: ");
                    int mgrId = readInt("New Manager ID: ");
                    System.out.println(employeeService.assignManager(empId, mgrId)
                            ? "Manager assigned." : "Assignment failed.");
                }
                case 7 -> {
                    int mgrId = readInt("Manager ID: ");
                    List<Employee> reports = employeeService.getDirectReports(mgrId);
                    if (reports.isEmpty()) {
                        System.out.println("No direct reports found.");
                    } else {
                        reports.forEach(System.out::println);
                    }
                }
                default -> System.out.println("Invalid employee option.");
            }
        } catch (EmployeeNotFoundException | CircularReportingException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Operation failed: " + e.getMessage());
        }
    }

    private void handleDepartmentMenu() {
        if (!ensureServicesInitialized()) return;
        System.out.println("\n--- Department Operations ---");
        System.out.println("1. Get Department By ID");
        System.out.println("2. Get All Departments");
        System.out.println("3. Add Department");
        System.out.println("4. Update Department");
        System.out.println("5. Delete Department");
        System.out.println("6. Get Department Headcount");
        int choice = readInt("Choose: ");
        try {
            switch (choice) {
                case 1 -> {
                    int id = readInt("Department ID: ");
                    Department dept = departmentService.getDepartmentById(id);
                    System.out.println(dept != null ? dept : "Department not found.");
                }
                case 2 -> departmentService.getAllDepartments().forEach(System.out::println);
                case 3 -> {
                    String name = readLine("Department Name: ");
                    int plantId = readInt("Plant ID: ");
                    Department d = new Department(0, name, plantId);
                    System.out.println(departmentService.addDepartment(d) ? "Added: " + d : "Failed.");
                }
                case 4 -> {
                    int id = readInt("Department ID: ");
                    String name = readLine("Department Name: ");
                    int plantId = readInt("Plant ID: ");
                    Department d = new Department(id, name, plantId);
                    System.out.println(departmentService.updateDepartment(d) ? "Updated." : "Not found.");
                }
                case 5 -> {
                    int id = readInt("Department ID to delete: ");
                    System.out.println(departmentService.deleteDepartment(id) ? "Deleted." : "Not found.");
                }
                case 6 -> {
                    int id = readInt("Department ID: ");
                    System.out.println("Headcount: " + departmentService.getDepartmentHeadcount(id));
                }
                default -> System.out.println("Invalid department option.");
            }
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void handlePlantMenu() {
        if (!ensureServicesInitialized()) return;
        System.out.println("\n--- Plant Operations ---");
        System.out.println("1. Get Plant By ID");
        System.out.println("2. Get All Plants");
        System.out.println("3. Add Plant");
        System.out.println("4. Update Plant");
        System.out.println("5. Delete Plant");
        int choice = readInt("Choose: ");
        try {
            switch (choice) {
                case 1 -> {
                    int id = readInt("Plant ID: ");
                    Plant plant = plantService.getPlantById(id);
                    System.out.println(plant != null ? plant : "Plant not found.");
                }
                case 2 -> plantService.getAllPlants().forEach(System.out::println);
                case 3 -> {
                    String name = readLine("Plant Name: ");
                    String city = readLine("City: ");
                    Plant p = new Plant(name, city);
                    System.out.println(plantService.addPlant(p) ? "Added: " + p : "Failed.");
                }
                case 4 -> {
                    int id = readInt("Plant ID: ");
                    String name = readLine("Plant Name: ");
                    String city = readLine("City: ");
                    Plant p = new Plant(id, name, city);
                    System.out.println(plantService.updatePlant(p) ? "Updated." : "Not found.");
                }
                case 5 -> {
                    int id = readInt("Plant ID to delete: ");
                    System.out.println(plantService.deletePlant(id) ? "Deleted." : "Not found.");
                }
                default -> System.out.println("Invalid plant option.");
            }
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void handleLeaveRequestMenu() {
        if (!ensureServicesInitialized()) return;
        System.out.println("\n--- Leave Request Operations ---");
        System.out.println("1. Get Leave Request By ID");
        System.out.println("2. Get All Leave Requests");
        System.out.println("3. Add / Submit Leave Request");
        System.out.println("4. Update Leave Request");
        System.out.println("5. Delete Leave Request");
        System.out.println("6. Approve Leave Request");
        System.out.println("7. Reject Leave Request");
        System.out.println("8. Check Remaining Leave Balance");
        int choice = readInt("Choose: ");
        try {
            switch (choice) {
                case 1 -> {
                    int id = readInt("Leave ID: ");
                    LeaveRequest lr = leaveRequestService.getLeaveRequestById(id);
                    System.out.println(lr != null ? lr : "Leave request not found.");
                }
                case 2 -> leaveRequestService.getAllLeaveRequests().forEach(System.out::println);
                case 3 -> {
                    LeaveRequest lr = readLeaveRequestInput(false);
                    System.out.println(leaveRequestService.addLeaveRequest(lr) ? "Submitted: " + lr : "Failed.");
                }
                case 4 -> {
                    LeaveRequest lr = readLeaveRequestInput(true);
                    System.out.println(leaveRequestService.updateLeaveRequest(lr) ? "Updated." : "Not found.");
                }
                case 5 -> {
                    int id = readInt("Leave ID to delete: ");
                    System.out.println(leaveRequestService.deleteLeaveRequest(id) ? "Deleted." : "Not found.");
                }
                case 6 -> {
                    int leaveId = readInt("Leave ID: ");
                    int approverId = readInt("Approver (Manager) Employee ID: ");
                    System.out.println(leaveRequestService.approveLeave(leaveId, approverId)
                            ? "Leave approved." : "Approval failed.");
                }
                case 7 -> {
                    int leaveId = readInt("Leave ID: ");
                    int approverId = readInt("Approver (Manager) Employee ID: ");
                    System.out.println(leaveRequestService.rejectLeave(leaveId, approverId)
                            ? "Leave rejected." : "Rejection failed.");
                }
                case 8 -> {
                    int empId = readInt("Employee ID: ");
                    String type = readLine("Leave Type (Annual/Sick/Casual): ");
                    int bal = leaveRequestService.getRemainingLeaveBalance(empId, type);
                    System.out.println("Remaining " + type + " leave balance: " + bal + " day(s).");
                }
                default -> System.out.println("Invalid leave request option.");
            }
        } catch (InvalidLeaveRequestException | InsufficientLeaveBalanceException
                | UnauthorizedApprovalException | EmployeeNotFoundException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Operation failed: " + e.getMessage());
        }
    }

    private void handleTimesheetMenu() {
        if (!ensureServicesInitialized()) return;
        System.out.println("\n--- Timesheet Operations ---");
        System.out.println("1. Get Timesheet By ID");
        System.out.println("2. Get All Timesheets");
        System.out.println("3. Add / Submit Timesheet");
        System.out.println("4. Update Timesheet");
        System.out.println("5. Delete Timesheet");
        System.out.println("6. Calculate Employee Payroll");
        int choice = readInt("Choose: ");
        try {
            switch (choice) {
                case 1 -> {
                    int id = readInt("Timesheet ID: ");
                    Timesheet ts = timesheetService.getTimesheetById(id);
                    System.out.println(ts != null ? ts : "Timesheet not found.");
                }
                case 2 -> timesheetService.getAllTimesheets().forEach(System.out::println);
                case 3 -> {
                    Timesheet ts = readTimesheetInput(false);
                    System.out.println(timesheetService.addTimesheet(ts) ? "Submitted: " + ts : "Failed.");
                }
                case 4 -> {
                    Timesheet ts = readTimesheetInput(true);
                    System.out.println(timesheetService.updateTimesheet(ts) ? "Updated." : "Not found.");
                }
                case 5 -> {
                    int id = readInt("Timesheet ID to delete: ");
                    System.out.println(timesheetService.deleteTimesheet(id) ? "Deleted." : "Not found.");
                }
                case 6 -> {
                    int empId = readInt("Employee ID: ");
                    Employee emp = employeeService.getEmployeeById(empId);
                    List<Timesheet> allTs = timesheetService.getAllTimesheets();
                    PayrollRecord payroll = timesheetService.calculatePayroll(emp, allTs);
                    System.out.println(payroll);
                }
                default -> System.out.println("Invalid timesheet option.");
            }
        } catch (InvalidTimesheetException | EmployeeNotFoundException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Operation failed: " + e.getMessage());
        }
    }

    private void handlePerformanceReviewMenu() {
        if (!ensureServicesInitialized()) return;
        System.out.println("\n--- Performance Review Operations ---");
        System.out.println("1. Get Performance Review By ID");
        System.out.println("2. Get All Performance Reviews");
        System.out.println("3. Add / Submit Performance Review");
        System.out.println("4. Update Performance Review");
        System.out.println("5. Delete Performance Review");
        int choice = readInt("Choose: ");
        try {
            switch (choice) {
                case 1 -> {
                    int id = readInt("Review ID: ");
                    PerformanceReview pr = reviewService.getPerformanceReviewById(id);
                    System.out.println(pr != null ? pr : "Review not found.");
                }
                case 2 -> reviewService.getAllPerformanceReviews().forEach(System.out::println);
                case 3 -> {
                    PerformanceReview pr = readReviewInput(false);
                    System.out.println(reviewService.addPerformanceReview(pr) ? "Submitted: " + pr : "Failed.");
                }
                case 4 -> {
                    PerformanceReview pr = readReviewInput(true);
                    System.out.println(reviewService.updatePerformanceReview(pr) ? "Updated." : "Not found.");
                }
                case 5 -> {
                    int id = readInt("Review ID to delete: ");
                    System.out.println(reviewService.deletePerformanceReview(id) ? "Deleted." : "Not found.");
                }
                default -> System.out.println("Invalid performance review option.");
            }
        } catch (DuplicateReviewException | EmployeeNotFoundException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Operation failed: " + e.getMessage());
        }
    }

    private void runDomainOopDemo() {
        System.out.println("\n--- Domain Model & Runtime Polymorphism Demo ---");
        try {
            Plant plant = new Plant(1, "Ferrovia Plant A", "Chennai");
            Department dept = new Department(10, "Manufacturing", plant);

            Manager mgr = new Manager(101, "Ananya", "Rao", "ananya@ferrovia.com", 10, null,
                    LocalDate.of(2020, 4, 15), 1200000);
            Employee emp1 = new Employee(102, "Vikram", "Nair", "vikram@ferrovia.com", mgr, 650000);
            Employee emp2 = new Employee(103, "Meera", "Iyer", "meera@ferrovia.com", mgr, 720000);

            dept.addEmployee(mgr);
            dept.addEmployee(emp1);
            dept.addEmployee(emp2);
            System.out.println(dept + " at " + plant.getCity());

            // Runtime polymorphism: shared Employee list invoking overridden getRoleSummary()
            List<Employee> staff = List.of(mgr, emp1, emp2);
            System.out.println("\nPolymorphic Role & Bonus Summary:");
            for (Employee member : staff) {
                System.out.println("  " + member.getRoleSummary());
            }

            LeaveRequest lr = new LeaveRequest(1, emp1, "Annual", LocalDate.now(), LocalDate.now().plusDays(2), "Pending");
            emp1.requestLeave(lr);
            System.out.println("\nLeave Days Requested: " + lr.calculateDays());
            mgr.approveLeave(lr);
            System.out.println("After Manager Approval: " + lr.getStatus());

            Timesheet ts = new Timesheet(1, emp1, LocalDate.now(), 8.0, 2.5);
            ts.validateHours();
            System.out.println("Valid Timesheet: " + ts);

            PerformanceReview pr = mgr.conductReview(emp1, 5, "Outstanding line reliability.");
            System.out.println("Conducted Review: " + pr + " (Submitted=" + pr.isSubmitted() + ")");

            PayrollRecord payroll = new PayrollRecord(1, emp1, 58000, 6960);
            System.out.println("Payroll Record: " + payroll);
        } catch (CircularReportingException | InvalidLeaveRequestException
                | UnauthorizedApprovalException | InvalidTimesheetException e) {
            System.out.println("Domain rule violation: " + e.getMessage());
        }
    }

    private void handleReportsMenu() {
        if (!ensureServicesInitialized()) return;
        List<Employee> employees = employeeService.getAllEmployees();
        List<LeaveRequest> leaveRequests = leaveRequestService.getAllLeaveRequests();
        List<Timesheet> timesheets = timesheetService.getAllTimesheets();
        List<PerformanceReview> reviews = reviewService.getAllPerformanceReviews();

        System.out.println("\n--- WorkHub Analytics Reports ---");
        System.out.println("1. Departments by Headcount (Descending)");
        System.out.println("2. Employees on Leave Today");
        System.out.println("3. Average Overtime by Department");
        System.out.println("4. Top Rated Employees");
        System.out.println("5. Pending Leave Approvals for a Manager");
        System.out.println("6. Salary Distribution by Department");

        int choice = readInt("Choose: ");
        switch (choice) {
            case 1 -> reportGenerator.getDepartmentsByHeadcount(employees)
                    .forEach((deptId, count) -> System.out.println("Dept " + deptId + ": " + count + " employee(s)"));
            case 2 -> {
                List<LeaveRequest> today = reportGenerator.getEmployeesOnLeaveToday(leaveRequests);
                if (today.isEmpty()) System.out.println("No employees on approved leave today.");
                else today.forEach(System.out::println);
            }
            case 3 -> {
                Map<Integer, Integer> deptLookup = new HashMap<>();
                for (Employee e : employees) {
                    deptLookup.put(e.getEmployeeId(), e.getDepartmentId());
                }
                reportGenerator.getAverageOvertimeByDepartment(timesheets, deptLookup)
                        .forEach((deptId, avgOt) -> System.out.printf("Dept %d Avg Overtime: %.2f hrs%n", deptId, avgOt));
            }
            case 4 -> {
                int topN = readInt("Top N employees: ");
                reportGenerator.getTopRatedEmployees(reviews, topN)
                        .forEach(entry -> System.out.printf("Employee %d Avg Rating: %.2f%n", entry.getKey(), entry.getValue()));
            }
            case 5 -> {
                int mgrId = readInt("Manager Employee ID: ");
                try {
                    Employee mgr = employeeService.getEmployeeById(mgrId);
                    List<Employee> directReports = employeeService.getDirectReports(mgrId);
                    for (Employee dr : directReports) {
                        mgr.addDirectReport(dr);
                    }
                    List<LeaveRequest> pending = reportGenerator.getPendingLeaveApprovals(leaveRequests, mgr);
                    if (pending.isEmpty()) System.out.println("No pending leave approvals for Manager " + mgrId);
                    else pending.forEach(System.out::println);
                } catch (EmployeeNotFoundException | CircularReportingException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
            case 6 -> {
                Map<Integer, DoubleSummaryStatistics> statsMap =
                        reportGenerator.getSalaryDistributionByDepartment(employees);
                statsMap.forEach((deptId, stats) -> System.out.printf(
                        "Dept %d -> Min: %.2f, Max: %.2f, Avg: %.2f (Count: %d)%n",
                        deptId, stats.getMin(), stats.getMax(), stats.getAverage(), stats.getCount()));
            }
            default -> System.out.println("Invalid report option.");
        }
    }

    private void runConcurrencyDemo() {
        List<Employee> employees;
        List<LeaveRequest> requests;
        List<Timesheet> timesheets;
        List<PerformanceReview> reviews;

        if (ensureServicesInitialized()) {
            employees = employeeService.getAllEmployees();
            requests = leaveRequestService.getAllLeaveRequests();
            timesheets = timesheetService.getAllTimesheets();
            reviews = reviewService.getAllPerformanceReviews();
        } else {
            System.out.println("Running concurrency demo with sample in-memory data...");
            employees = buildSampleEmployees();
            requests = new ArrayList<>();
            timesheets = new ArrayList<>();
            reviews = new ArrayList<>();
        }

        System.out.println("\n--- Concurrency Scenarios Demo ---");

        Instant payrollBefore = Instant.now();
        System.out.println("[Scenario 1] Parallel Monthly Payroll - Start: " + payrollBefore);
        List<PayrollRecord> payrollRun = reportGenerator.runParallelMonthlyPayroll(employees, timesheets);
        Instant payrollAfter = Instant.now();
        System.out.println("[Scenario 1] Parallel Monthly Payroll - End:   " + payrollAfter
                + " (" + Duration.between(payrollBefore, payrollAfter).toMillis() + " ms, "
                + payrollRun.size() + " records)");

        Instant leaveBefore = Instant.now();
        Map<Integer, Integer> recalculated = reportGenerator.recalculateLeaveBalancesConcurrently(employees, requests);
        Instant leaveAfter = Instant.now();
        System.out.println("[Scenario 2] Bulk Leave Recalculation: " + recalculated.size()
                + " employees updated in " + Duration.between(leaveBefore, leaveAfter).toMillis() + " ms");

        Instant sweepBefore = Instant.now();
        List<String> reminders = reportGenerator.runReviewCycleReminderSweep(
                employees, reviews, LocalDate.now().getYear());
        Instant sweepAfter = Instant.now();
        System.out.println("[Scenario 3] Review Cycle Reminder Sweep: " + reminders.size()
                + " reminder(s) queued in " + Duration.between(sweepBefore, sweepAfter).toMillis() + " ms");
        reminders.stream().limit(5).forEach(r -> System.out.println("  -> " + r));

        Map<String, Object> dashboard = reportGenerator.loadHrDashboardConcurrently(
                employees, requests, reviews, timesheets);
        System.out.println("[Scenario 4] HR Dashboard Loaded Concurrently: " + dashboard);
    }

    private List<Employee> buildSampleEmployees() {
        List<Employee> sample = new ArrayList<>();
        sample.add(new Employee(1, "Aarav", "Sharma", "aarav@ferrovia.com", 1, null, LocalDate.of(2021, 1, 10), 900000));
        sample.add(new Employee(2, "Diya", "Patel", "diya@ferrovia.com", 1, 1, LocalDate.of(2022, 5, 12), 650000));
        sample.add(new Employee(3, "Rohan", "Verma", "rohan@ferrovia.com", 2, 1, LocalDate.of(2023, 3, 20), 720000));
        return sample;
    }

    private Employee readEmployeeInput(boolean includeId) {
        int id = includeId ? readInt("Employee ID: ") : 0;
        String first = readLine("First Name: ");
        String last = readLine("Last Name: ");
        String email = readLine("Email: ");
        int deptId = readInt("Department ID: ");
        String mgrInput = readLine("Manager ID (leave blank for none): ");
        Integer mgrId = mgrInput.isBlank() ? null : Integer.parseInt(mgrInput.trim());
        LocalDate hireDate = readDate("Hire Date (YYYY-MM-DD): ");
        double salary = readDouble("Salary: ");
        return new Employee(id, first, last, email, deptId, mgrId, hireDate, salary);
    }

    private LeaveRequest readLeaveRequestInput(boolean includeId) {
        int id = includeId ? readInt("Leave ID: ") : 0;
        int empId = readInt("Employee ID: ");
        String type = readLine("Leave Type (Annual/Sick/Casual): ");
        LocalDate start = readDate("Start Date (YYYY-MM-DD): ");
        LocalDate end = readDate("End Date (YYYY-MM-DD): ");
        String status = includeId ? readLine("Status (Pending/Approved/Rejected): ") : "Pending";
        return new LeaveRequest(id, empId, type, start, end, status);
    }

    private Timesheet readTimesheetInput(boolean includeId) {
        int id = includeId ? readInt("Timesheet ID: ") : 0;
        int empId = readInt("Employee ID: ");
        LocalDate workDate = readDate("Work Date (YYYY-MM-DD): ");
        double hours = readDouble("Hours Worked: ");
        double overtime = readDouble("Overtime Hours: ");
        return new Timesheet(id, empId, workDate, hours, overtime);
    }

    private PerformanceReview readReviewInput(boolean includeId) {
        int id = includeId ? readInt("Review ID: ") : 0;
        int empId = readInt("Employee ID: ");
        int reviewerId = readInt("Reviewer ID: ");
        LocalDate date = readDate("Review Date (YYYY-MM-DD): ");
        int rating = readInt("Rating (1-5): ");
        String comments = readLine("Comments: ");
        return new PerformanceReview(id, empId, reviewerId, date, rating, comments);
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Use YYYY-MM-DD.");
            }
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private void closeResources() {
        try {
            DBConnection.closeConnection();
        } catch (SQLException e) {
            System.out.println("Warning closing DB connection: " + e.getMessage());
        }
    }
}
