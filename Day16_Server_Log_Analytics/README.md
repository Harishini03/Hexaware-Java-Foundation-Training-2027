# Day 16 – Server Log Analytics (Set 2)

## Objective
Analyse application logs without allowing malformed lines to terminate the pipeline.

## Requirements covered
- Files.lines with try-with-resources and a LogEntry record.
- Parse failures captured per line; processing continues.
- filter, map, flatMap, sorted, distinct and limit for top distinct error messages.
- groupingBy/counting for errors per hour; averagingDouble for response time by service.
- reduce versus max, joining, and loop/stream/parallel-stream discussion for larger files.

## Files
- `src/Main.java` – Java 17 program.
- `data/application.log` – sample log data including malformed rows.
- `output.txt` – representative report.
- `analysis-notes.md` – performance and API comparison.

## Run
```powershell
javac -d out src/Main.java
java -cp out Main data/application.log
```
