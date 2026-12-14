import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class DiscountCalculatorTest {
    private DiscountCalculator calculator;
    @BeforeAll static void startSuite() { System.out.println("Starting discount regression suite"); }
    @AfterAll static void finishSuite() { System.out.println("Finished discount regression suite"); }
    @BeforeEach void setUp() { calculator = new DiscountCalculator(0.40); }
    @AfterEach void tearDown() { calculator = null; }

    @Test @Tag("regression") @DisplayName("Coupon and loyalty are applied sequentially, not twice to original amount")
    void combinedDiscountRegression() {
        assertEquals(720.00, calculator.payable(1000, 0.20, 0.10), 0.001);
    }
    @Test @Tag("smoke") void capPreventsDiscountAboveFortyPercent() {
        assertEquals(600.00, calculator.payable(1000, 0.35, 0.25), 0.001);
    }
    @ParameterizedTest @Tag("regression")
    @CsvSource({"1000,0.10,0.10,810","500,0.20,0.00,400","200,0.00,0.25,150","0,0.10,0.10,0"})
    void calculatesValidCombinations(double amount, double coupon, double loyalty, double expected) {
        assertEquals(expected, calculator.payable(amount, coupon, loyalty), 0.001);
    }
    @ParameterizedTest
    @ValueSource(doubles = {0.0, 100.0, 999.99})
    void acceptsValidAmounts(double amount) {
        assertTrue(calculator.payable(amount, 0, 0) >= 0);
    }
    @Test void rejectsNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> calculator.payable(-1, 0.1, 0.1));
    }
    @Test void rejectsNanAmount() {
        assertThrows(IllegalArgumentException.class, () -> calculator.payable(Double.NaN, 0, 0));
    }
    @Test void rejectsNegativeDiscount() {
        assertThrows(IllegalArgumentException.class, () -> calculator.payable(100, -0.1, 0));
    }
    @Test void rejectsCapAboveOne() {
        assertThrows(IllegalArgumentException.class, () -> new DiscountCalculator(1.1));
    }
    @Test void zeroDiscountKeepsOriginalAmount() {
        assertEquals(123.45, calculator.payable(123.45, 0, 0), 0.001);
    }
    @Test void assertAllChecksOutputAndBoundaries() {
        assertAll(
            () -> assertEquals(900, calculator.payable(1000, .10, 0), .001),
            () -> assertEquals(600, calculator.payable(1000, .80, 0), .001),
            () -> assertEquals(0, calculator.payable(0, .10, .10), .001)
        );
    }
    @Test @Disabled("Demonstrates the old bug; enable only when running against BuggyDiscountCalculator")
    void oldImplementationMustNotBeUsed() {
        assertEquals(720.00, new BuggyDiscountCalculator().payable(1000, .20, .10), .001);
    }
}
