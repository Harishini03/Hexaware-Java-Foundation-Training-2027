# Day 18 – Test Evidence

## Defect reproduction
Business rule selected for this exercise: apply the coupon first, then apply the loyalty percentage to the remaining balance.

For amount 1000, coupon 20% and loyalty 10%:
- Expected: 1000 × 0.80 × 0.90 = 720.00.
- Buggy code: subtracts 20% and then subtracts 10% of the original amount, returning 700.00.
- Regression test expects 720.00, so it fails against BuggyDiscountCalculator for the correct reason.

## Fixed behavior
DiscountCalculator calculates the sequential effective rate and applies the configured maximum cap once. For the same input it returns 720.00. A 35% coupon followed by a 25% loyalty reward would exceed the 40% cap, so the payable amount is 600.00.

## Run
```powershell
mvn test
mvn verify
```
JaCoCo HTML report: target/site/jacoco/index.html.

No test run or coverage percentage is claimed in this repository until Maven is executed locally.
