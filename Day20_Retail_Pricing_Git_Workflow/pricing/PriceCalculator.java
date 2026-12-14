package pricing;

public class PriceCalculator {
    public double festivePrice(double originalPrice, double discountPercent) {
        if (!Double.isFinite(originalPrice) || originalPrice < 0) {
            throw new IllegalArgumentException("Price must be finite and non-negative");
        }
        if (!Double.isFinite(discountPercent) || discountPercent < 0 || discountPercent > 100) {
            throw new IllegalArgumentException("Discount must be between 0 and 100");
        }
        return Math.round(originalPrice * (1 - discountPercent / 100.0) * 100.0) / 100.0;
    }
}
