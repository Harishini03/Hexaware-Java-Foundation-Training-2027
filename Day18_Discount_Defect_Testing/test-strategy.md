# Day 18 – Test Strategy

## Lifecycle
@BeforeAll and @AfterAll run once per test class and are suitable for an expensive shared resource. @BeforeEach and @AfterEach run around every test and are appropriate for fresh calculator/test data. A shared mutable resource must be reset carefully to prevent tests influencing each other.

## Manual versus automated testing
Manual testing is useful for exploratory behavior, usability and scenarios that are difficult to automate. Automated unit/regression tests are repeatable and fast, and protect known business rules after code changes. Both approaches complement each other.

## Performance testing
Performance testing belongs at service/system level with realistic load, data volumes and environment configuration. It measures throughput, latency and resource use; it is not proven by unit-test coverage.

## Coverage limitation
Line/branch coverage indicates which code paths ran. It does not prove assertions are meaningful, requirements are complete, concurrency is correct or the application behaves correctly in production.
