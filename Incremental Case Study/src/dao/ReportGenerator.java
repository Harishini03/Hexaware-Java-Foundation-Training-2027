package dao;

import entity.Employee;
import entity.LeaveRequest;
import entity.PayrollRecord;
import entity.PerformanceReview;
import entity.Timesheet;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.DoubleSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class ReportGenerator {

    public Map<Integer, Long> getDepartmentsByHeadcount(List<Employee> employees) {
        if (employees == null || employees.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Integer, Long> grouped = employees.stream()
                .filter(e -> e != null)
                .collect(Collectors.groupingBy(Employee::getDepartmentId, Collectors.counting()));

        return grouped.entrySet().stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new));
    }

    public List<LeaveRequest> getEmployeesOnLeaveToday(List<LeaveRequest> requests) {
        return getEmployeesOnLeaveOnDate(requests, LocalDate.now());
    }

    public List<LeaveRequest> getEmployeesOnLeaveOnDate(List<LeaveRequest> requests, LocalDate targetDate) {
        if (requests == null || requests.isEmpty() || targetDate == null) {
            return Collections.emptyList();
        }
        return requests.stream()
                .filter(r -> r != null
                        && "Approved".equalsIgnoreCase(r.getStatus())
                        && r.getStartDate() != null
                        && r.getEndDate() != null
                        && !targetDate.isBefore(r.getStartDate())
                        && !targetDate.isAfter(r.getEndDate()))
                .collect(Collectors.toList());
    }

    public <K> Map<K, Double> getAverageOvertimeByDepartment(List<Timesheet> timesheets, Map<Integer, K> deptLookup) {
        if (timesheets == null || timesheets.isEmpty() || deptLookup == null || deptLookup.isEmpty()) {
            return Collections.emptyMap();
        }
        return timesheets.stream()
                .filter(t -> t != null && deptLookup.containsKey(t.getEmployeeId()))
                .collect(Collectors.groupingBy(
                        t -> deptLookup.get(t.getEmployeeId()),
                        LinkedHashMap::new,
                        Collectors.averagingDouble(Timesheet::getOvertimeHours)));
    }

    public List<Map.Entry<Integer, Double>> getTopRatedEmployees(List<PerformanceReview> reviews, int topN) {
        if (reviews == null || reviews.isEmpty() || topN <= 0) {
            return Collections.emptyList();
        }
        Map<Integer, Double> avgByEmployee = reviews.stream()
                .filter(r -> r != null)
                .collect(Collectors.groupingBy(
                        PerformanceReview::getEmployeeId,
                        Collectors.averagingInt(PerformanceReview::getRating)));

        return avgByEmployee.entrySet().stream()
                .sorted(Map.Entry.<Integer, Double>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(topN)
                .collect(Collectors.toList());
    }

    public List<LeaveRequest> getPendingLeaveApprovals(List<LeaveRequest> requests, Employee manager) {
        if (requests == null || requests.isEmpty() || manager == null) {
            return Collections.emptyList();
        }
        Set<Integer> directReportIds = manager.getDirectReports().stream()
                .map(Employee::getEmployeeId)
                .collect(Collectors.toSet());

        return requests.stream()
                .filter(r -> r != null && "Pending".equalsIgnoreCase(r.getStatus()))
                .filter(r -> {
                    if (directReportIds.contains(r.getEmployeeId())) {
                        return true;
                    }
                    Employee reqEmp = r.getEmployee();
                    if (reqEmp == null) {
                        return false;
                    }
                    if (reqEmp.getManager() != null && reqEmp.getManager().getEmployeeId() == manager.getEmployeeId()) {
                        return true;
                    }
                    return reqEmp.getManagerId() != null && reqEmp.getManagerId() == manager.getEmployeeId();
                })
                .collect(Collectors.toList());
    }

    public Map<Integer, DoubleSummaryStatistics> getSalaryDistributionByDepartment(List<Employee> employees) {
        if (employees == null || employees.isEmpty()) {
            return Collections.emptyMap();
        }
        return employees.stream()
                .filter(e -> e != null)
                .collect(Collectors.groupingBy(
                        Employee::getDepartmentId,
                        LinkedHashMap::new,
                        Collectors.summarizingDouble(Employee::getSalary)));
    }

    public List<PayrollRecord> runParallelMonthlyPayroll(List<Employee> employees, List<Timesheet> timesheets) {
        if (employees == null || employees.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Integer, Double> overtimeByEmp = (timesheets == null ? Collections.<Timesheet>emptyList() : timesheets)
                .stream()
                .collect(Collectors.groupingBy(
                        Timesheet::getEmployeeId,
                        Collectors.summingDouble(Timesheet::getOvertimeHours)));

        int poolSize = Math.min(Math.max(employees.size(), 1), Runtime.getRuntime().availableProcessors() * 2);
        ExecutorService executor = Executors.newFixedThreadPool(poolSize);
        List<PayrollRecord> results = new ArrayList<>();
        try {
            List<Callable<PayrollRecord>> tasks = new ArrayList<>();
            int idx = 1;
            for (Employee emp : employees) {
                final int payrollId = idx++;
                tasks.add(() -> {
                    double monthlyBase = emp.getSalary() / 12.0;
                    double otHours = overtimeByEmp.getOrDefault(emp.getEmployeeId(), 0.0);
                    double hourlyRate = (emp.getSalary() / 12.0) / 160.0;
                    double grossPay = monthlyBase + (otHours * hourlyRate * 1.5);
                    double deductions = grossPay * 0.12;
                    return new PayrollRecord(payrollId, emp, grossPay, deductions);
                });
            }
            List<Future<PayrollRecord>> futures = executor.invokeAll(tasks);
            for (Future<PayrollRecord> future : futures) {
                results.add(future.get());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Parallel payroll run interrupted.", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Parallel payroll run failed.", e.getCause());
        } finally {
            executor.shutdown();
        }
        return results;
    }

    public Map<Integer, Integer> recalculateLeaveBalancesConcurrently(
            List<Employee> departmentEmployees, List<LeaveRequest> requests) {
        if (departmentEmployees == null || departmentEmployees.isEmpty()) {
            return Collections.emptyMap();
        }
        List<LeaveRequest> safeRequests = requests != null ? requests : Collections.emptyList();
        ExecutorService executor = Executors.newFixedThreadPool(
                Math.min(departmentEmployees.size(), 8));
        try {
            List<CompletableFuture<Map.Entry<Integer, Integer>>> futures = departmentEmployees.stream()
                    .map(emp -> CompletableFuture.supplyAsync(() -> {
                        int usedAnnual = safeRequests.stream()
                                .filter(r -> r.getEmployeeId() == emp.getEmployeeId()
                                        && "Approved".equalsIgnoreCase(r.getStatus())
                                        && "Annual".equalsIgnoreCase(r.getLeaveType()))
                                .mapToInt(r -> {
                                    try {
                                        return (int) r.calculateDays();
                                    } catch (Exception ex) {
                                        return 0;
                                    }
                                })
                                .sum();
                        int remaining = Math.max(0, Employee.DEFAULT_ANNUAL_LEAVE - usedAnnual);
                        emp.setLeaveBalance("Annual", remaining);
                        return Map.entry(emp.getEmployeeId(), remaining);
                    }, executor))
                    .toList();

            Map<Integer, Integer> updated = new LinkedHashMap<>();
            for (CompletableFuture<Map.Entry<Integer, Integer>> f : futures) {
                Map.Entry<Integer, Integer> entry = f.join();
                updated.put(entry.getKey(), entry.getValue());
            }
            return updated;
        } finally {
            executor.shutdown();
        }
    }

    public List<String> runReviewCycleReminderSweep(
            List<Employee> employees, List<PerformanceReview> reviews, int cycleYear) {
        if (employees == null || employees.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Integer> reviewedEmployeeIds = (reviews == null ? Collections.<PerformanceReview>emptyList() : reviews)
                .stream()
                .filter(r -> r.getReviewDate() != null && r.getReviewDate().getYear() == cycleYear)
                .map(PerformanceReview::getEmployeeId)
                .collect(Collectors.toSet());

        ExecutorService executor = Executors.newFixedThreadPool(Math.min(employees.size(), 8));
        try {
            List<CompletableFuture<String>> futures = employees.stream()
                    .map(emp -> CompletableFuture.supplyAsync(() -> {
                        if (reviewedEmployeeIds.contains(emp.getEmployeeId())) {
                            return null;
                        }
                        String managerRef = emp.getManagerId() != null
                                ? "Manager ID " + emp.getManagerId()
                                : "HR Admin";
                        return "Reminder queued to " + managerRef + " for Employee "
                                + emp.getEmployeeId() + " (" + emp.getFullName().trim() + ") - cycle " + cycleYear;
                    }, executor))
                    .toList();

            return futures.stream()
                    .map(CompletableFuture::join)
                    .filter(msg -> msg != null)
                    .collect(Collectors.toList());
        } finally {
            executor.shutdown();
        }
    }

    public Map<String, Object> loadHrDashboardConcurrently(
            List<Employee> employees,
            List<LeaveRequest> requests,
            List<PerformanceReview> reviews,
            List<Timesheet> timesheets) {
        Instant start = Instant.now();
        ExecutorService executor = Executors.newFixedThreadPool(4);
        try {
            CompletableFuture<Integer> headcountFuture = CompletableFuture.supplyAsync(
                    () -> employees != null ? employees.size() : 0, executor);

            CompletableFuture<Long> pendingLeaveFuture = CompletableFuture.supplyAsync(
                    () -> requests == null ? 0L : requests.stream()
                            .filter(r -> "Pending".equalsIgnoreCase(r.getStatus())).count(), executor);

            CompletableFuture<Double> reviewRateFuture = CompletableFuture.supplyAsync(() -> {
                if (employees == null || employees.isEmpty() || reviews == null) {
                    return 0.0;
                }
                long reviewed = reviews.stream().map(PerformanceReview::getEmployeeId).distinct().count();
                return (reviewed * 100.0) / employees.size();
            }, executor);

            CompletableFuture<Double> totalPayrollFuture = CompletableFuture.supplyAsync(
                    () -> runParallelMonthlyPayroll(employees, timesheets).stream()
                            .mapToDouble(PayrollRecord::getNetPay).sum(), executor);

            CompletableFuture.allOf(headcountFuture, pendingLeaveFuture, reviewRateFuture, totalPayrollFuture).join();
            Instant end = Instant.now();

            Map<String, Object> dashboard = new LinkedHashMap<>();
            dashboard.put("startTimestamp", start.toString());
            dashboard.put("endTimestamp", end.toString());
            dashboard.put("elapsedMillis", Duration.between(start, end).toMillis());
            dashboard.put("totalHeadcount", headcountFuture.join());
            dashboard.put("pendingLeaveRequests", pendingLeaveFuture.join());
            dashboard.put("reviewCompletionPercent", Math.round(reviewRateFuture.join() * 100.0) / 100.0);
            dashboard.put("totalMonthlyNetPayroll", Math.round(totalPayrollFuture.join() * 100.0) / 100.0);
            return dashboard;
        } finally {
            executor.shutdown();
        }
    }
}
