# Day 17 – Design Notes

## Race condition
Two threads can read the same balance, add one and write the same result. One update is lost. synchronized protects the critical section with an object monitor; AtomicLong uses atomic CPU/JVM operations for a single numeric value.

## Platform versus virtual threads
Platform threads are scheduled by the operating system and are relatively heavyweight. Virtual threads are lightweight JVM-managed threads, useful for large numbers of mostly-blocking tasks. They do not make CPU-bound work faster by themselves. The source detects virtual-thread support at runtime; use JDK 21+ to run that comparison.

## JDBC transaction
A transfer is one unit of work: disable auto-commit, debit, credit, commit. If either update fails, rollback restores the prior state. Both updates must use the same connection and an InnoDB transactional table.

## Concurrent lookup cache
HashMap is not designed for concurrent mutation by multiple threads. ConcurrentHashMap supports concurrent access. A cache still needs expiry/eviction and must avoid treating stale account data as authoritative for money movement.

## Connection ownership
Each concurrent JDBC task should obtain and close its own connection (preferably from a connection pool). Do not share one Connection concurrently between tasks.
