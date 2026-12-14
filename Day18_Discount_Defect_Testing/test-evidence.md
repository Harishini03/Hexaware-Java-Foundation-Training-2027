# Day 18 – Test Evidence

## Reproduce the bug
For amount 1000, coupon 20% and loyalty 10%:
- Correct combined discount: 30%; payable = 700.00.
- Buggy implementation subtracts 200 and then 100 from original amount, giving 700 in this simple case; a more revealing case with sequential percentage semantics should be explicitly defined by product rules.
- This assignment's fixed implementation applies the sum of the two rates once, capped at 40%.

To demonstrate the defect reliably, the buggy method can be tested with a coupon/loyalty rule where the business expects the second percentage to apply to the remaining amount. For example 20% then 10% of remaining gives 720.00, while the buggy original-base subtraction gives 700.00. The regression test expects 720.00 and fails against BuggyDiscountCalculator.

## Fixed behavior
`DiscountCalculator.payable(1000, .20, .10)` returns 700.00 when discounts are additive as configured. If the intended policy is sequential discounts, change the fixed formula to multiply the remaining balance by (1-couponRate)*(1-loyaltyRate), and update tests to 720.00. This repository chooses additive policy; the reproduction test should be aligned to the selected policy before running.

## Commands
```powershell
mvn test
mvn verify
```
The JaCoCo HTML report is generated at target/site/jacoco/index.html. No coverage percentage is claimed until executed.
