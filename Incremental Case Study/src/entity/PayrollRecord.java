package entity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class PayrollRecord {

    /**
     * Immutable Java record value type representing a monetary amount with currency.
     */
    public record Money(BigDecimal amount, String currency) {
        public Money {
            Objects.requireNonNull(amount, "Amount cannot be null");
            Objects.requireNonNull(currency, "Currency cannot be null");
            amount = amount.setScale(2, RoundingMode.HALF_UP);
        }

        public Money subtract(Money other) {
            if (!this.currency.equals(other.currency)) {
                throw new IllegalArgumentException("Currency mismatch: " + currency + " vs " + other.currency);
            }
            return new Money(this.amount.subtract(other.amount), this.currency);
        }
    }

    private int payrollId;
    private Employee employee;
    private double grossPay;
    private double deductions;
    private double netPay;

    public PayrollRecord() {
    }

    public PayrollRecord(int payrollId, Employee employee, double grossPay, double deductions) {
        this.payrollId = payrollId;
        this.employee = employee;
        setGrossPay(grossPay);
        setDeductions(deductions);
        calculateNetPay();
    }

    public int getPayrollId() {
        return payrollId;
    }

    public void setPayrollId(int payrollId) {
        this.payrollId = payrollId;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public double getGrossPay() {
        return grossPay;
    }

    public void setGrossPay(double grossPay) {
        if (grossPay < 0) {
            throw new IllegalArgumentException("Gross pay cannot be negative.");
        }
        this.grossPay = grossPay;
        calculateNetPay();
    }

    public double getDeductions() {
        return deductions;
    }

    public void setDeductions(double deductions) {
        if (deductions < 0) {
            throw new IllegalArgumentException("Deductions cannot be negative.");
        }
        this.deductions = deductions;
        calculateNetPay();
    }

    public double getNetPay() {
        return netPay;
    }

    public void setNetPay(double netPay) {
        if (Math.abs(netPay - (grossPay - deductions)) > 0.001) {
            throw new IllegalArgumentException("Net pay must equal gross pay minus deductions.");
        }
        this.netPay = netPay;
    }

    public double calculateNetPay() {
        Money gross = new Money(BigDecimal.valueOf(grossPay), "INR");
        Money ded = new Money(BigDecimal.valueOf(deductions), "INR");
        this.netPay = gross.subtract(ded).amount().doubleValue();
        return this.netPay;
    }

    @Override
    public String toString() {
        return "PayrollRecord{payrollId=" + payrollId
                + ", employeeId=" + (employee != null ? employee.getEmployeeId() : 0)
                + ", grossPay=" + grossPay
                + ", deductions=" + deductions
                + ", netPay=" + netPay + '}';
    }
}
