# Day 18 – Defect Reproduction and Fix (Set 3)

## Objective
Reproduce the defect where a coupon and loyalty reward are both calculated against the original amount, fix it using sequential discount semantics, and protect the rule with JUnit 5 tests.

## Requirements covered
- A deliberately buggy implementation and a failing regression-test example.
- Fixed implementation with sequential discounts and a maximum discount cap.
- Boundary and invalid-input tests using assertThrows.
- JUnit 5 lifecycle with BeforeAll/AfterAll and BeforeEach/AfterEach.
- Smoke/regression tags and one disabled test with a reason.
- Maven Surefire and JaCoCo coverage configuration.

## Files
- `pom.xml` – JUnit 5, Surefire and JaCoCo.
- `src/main/java/DiscountCalculator.java` – fixed business logic.
- `src/main/java/BuggyDiscountCalculator.java` – intentional defect.
- `src/test/java/DiscountCalculatorTest.java` – 15+ tests.
- `BeforeFixReproductionTest.java.example` – isolated failing regression example; copy into src/test/java and rename to .java to run against the buggy implementation.
- `test-evidence.md` and `test-strategy.md` – defect explanation and testing notes.

## Run (JDK 17+ and Maven)
```powershell
mvn test
mvn verify
```
JaCoCo HTML report: `target/site/jacoco/index.html`.

The repository does not claim a measured coverage percentage until tests are executed locally.
