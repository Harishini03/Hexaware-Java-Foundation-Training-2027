# Day 17 – Bank Transfer Service with Concurrency (Set 2)

## Objective
Demonstrate race conditions and safe balance updates, compare platform and virtual threads, and implement a JDBC transfer transaction.

## Deliverables
- `src/Main.java`: runnable concurrency demo with unsafe, synchronized and AtomicLong counters; platform/virtual executor comparison (virtual threads require JDK 21+).
- `src/TransferDao.java`: JDBC transaction example using debit, credit, commit and rollback.
- `sql/bank.sql`: schema and stored procedure.
- `output.txt`: representative concurrency output.
- `design-notes.md`: cache safety, transaction and thread comparison.

## Run concurrency demo
JDK 17:
```powershell
javac -d out src/Main.java
java -cp out Main
```
Virtual-thread section is compiled/run only with JDK 21+; source uses reflection so the JDK 17 demo remains compilable.

## JDBC setup
1. Run `sql/bank.sql` in MySQL Workbench.
2. Add MySQL Connector/J to your project classpath.
3. Set environment variables `DB_URL`, `DB_USER`, `DB_PASSWORD`; never commit credentials.
4. Compile TransferDao with Connector/J on the classpath and call `transfer(...)`.

The sample SQL procedure is intended for local practice only. Do not use it for real banking.
