// Intentionally defective version for reproducing the reported issue.
public class BuggyDiscountCalculator {
    public double payable(double amount, double couponRate, double loyaltyRate) {
        double afterCoupon = amount * (1 - couponRate);
        // BUG: loyalty discount is applied to the original amount and subtracted again.
        return afterCoupon - (amount * loyaltyRate);
    }
}
