public class DiscountCalculator {
    private final double maxDiscountRate;
    public DiscountCalculator(double maxDiscountRate) {
        if (maxDiscountRate < 0 || maxDiscountRate > 1) throw new IllegalArgumentException("Cap must be 0..1");
        this.maxDiscountRate = maxDiscountRate;
    }
    public double payable(double amount, double couponRate, double loyaltyRate) {
        if (!Double.isFinite(amount) || amount < 0) throw new IllegalArgumentException("Amount must be finite and non-negative");
        if (!Double.isFinite(couponRate) || !Double.isFinite(loyaltyRate)
                || couponRate < 0 || loyaltyRate < 0) {
            throw new IllegalArgumentException("Discount rates must be finite and non-negative");
        }
        double combinedRate = Math.min(couponRate + loyaltyRate, maxDiscountRate);
        return round(amount * (1.0 - combinedRate));
    }
    private double round(double value) { return Math.round(value * 100.0) / 100.0; }
}
