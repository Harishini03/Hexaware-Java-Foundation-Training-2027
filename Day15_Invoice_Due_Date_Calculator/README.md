# Day 15 – Invoice Due-Date Calculator (Set 3)

## Objective
Calculate invoice due dates, overdue days, working days and time-zone conversions with the Java 8 date-time API.

## Requirements covered
- LocalDate, Period and ChronoUnit for due dates and overdue days.
- Instant and ZonedDateTime conversions for UTC, Asia/Kolkata and America/New_York.
- Next working day while skipping weekends and supplied holidays.
- DateTimeFormatter formatting/parsing and DateTimeParseException handling.
- Supplier, Consumer, BiPredicate and Comparator lambdas.

## Files
- `src/Main.java` – runnable Java 17 source.
- `output.txt` – representative output.
- `test-cases.md` – five boundary/time-zone cases and expected behavior.

## Run (Windows PowerShell)
```powershell
javac -d out src/Main.java
java -cp out Main
```
No external libraries or database are required.
