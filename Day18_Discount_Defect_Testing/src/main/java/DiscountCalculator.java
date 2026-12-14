public class DiscountCalculator {
    private final double maxDiscountRate;
    public DiscountCalculator(double maxDiscountRate) {
        if (!Double.isFinite(maxDiscountRate) || maxDiscountRate < 0 || maxDiscountRate > 1)
            throw new IllegalArgumentException("Cap must be between 0 and 1");
        this.maxDiscountRate = maxDiscountRate;
    }
    public double payable(double amount, double couponRate, double loyaltyRate) {
        if (!Double.isFinite(amount) || amount < 0)
            throw new IllegalArgumentException("Amount must be finite and non-negative");
        if (!Double.isFinite(couponRate) || !Double.isFinite(loyaltyRate)
                || couponRate < 0 || couponRate > 1 || loyaltyRate < 0 || loyaltyRate > 1)
            throw new IllegalArgumentException("Discount rates must be between 0 and 1");
        // Sequential discounts: loyalty is applied to the amount remaining after coupon.
        double effectiveRate = 1.0 - ((1.0 - couponRate) * (1.0 - loyaltyRate));
        double appliedRate = Math.min(effectiveRate, maxDiscountRate);
        return Math.round(amount * (1.0 - appliedRate) * 100.0) / 100.0;
    }
}
