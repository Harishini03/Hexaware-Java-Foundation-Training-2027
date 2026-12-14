# Day 18 – Defect Reproduction and Fix (Set 3)

## Objective
Reproduce a defect where coupon and loyalty discounts are applied twice, fix the calculation, and protect it with JUnit 5 tests.

## Requirements covered
- A deliberately buggy implementation and a failing regression test.
- Fixed implementation with one discount application and a maximum discount cap.
- Boundary and invalid-input tests using assertThrows.
- JUnit 5 lifecycle with BeforeAll/AfterAll and BeforeEach.
- Maven Surefire and JaCoCo coverage configuration.
- Manual versus automated and performance testing strategy.

## Files
- `pom.xml` – JUnit 5, Surefire and JaCoCo.
- `src/main/java/DiscountCalculator.java` – fixed business logic.
- `src/test/java/DiscountCalculatorTest.java` – regression and boundary tests.
- `src/test/java/BeforeFixReproductionTest.java.disabled` – preserved failing test example as a note; rename to .java and run against BuggyDiscountCalculator to reproduce.
- `src/main/java/BuggyDiscountCalculator.java` – intentional defect.
- `test-evidence.md` – expected before/after behavior and commands.
- `test-strategy.md` – testing strategy.

## Run (JDK 17+ and Maven)
```powershell
mvn test
mvn verify
```
JaCoCo HTML report: `target/site/jacoco/index.html`.

The repository does not claim a measured coverage percentage until the tests are executed locally.
