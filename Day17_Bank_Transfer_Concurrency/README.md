# Day 17 – Bank Transfer Service with Concurrency (Set 2)

## Objective
Demonstrate race conditions and safe balance updates, compare platform and virtual threads, and implement a JDBC transfer transaction.

## Deliverables
- `src/Main.java`: runnable concurrency demo with unsafe, synchronized and AtomicLong counters; platform/virtual executor comparison (virtual threads require JDK 21+).
- `src/TransferDao.java`: JDBC transaction, CallableStatement stored-procedure call, custom business exception and ConcurrentHashMap account-name cache.
- `sql/bank.sql`: schema and stored procedure.
- `output.txt`: representative concurrency output.
- `design-notes.md`: cache safety, transaction and thread comparison.

## Run concurrency demo
JDK 17:
```powershell
javac -d out src/Main.java
java -cp out Main
```
Virtual-thread section is detected at runtime; use JDK 21+ for that part.

## JDBC setup
1. Run `sql/bank.sql` in MySQL Workbench.
2. Add MySQL Connector/J to the classpath.
3. Set environment variables `DB_URL`, `DB_USER`, `DB_PASSWORD`; never commit credentials.
4. Compile `TransferDao.java` with Connector/J on the classpath and call `transfer(...)` or `transferUsingProcedure(...)`.

The SQL procedure and Java DAO are local learning examples, not production banking software.
