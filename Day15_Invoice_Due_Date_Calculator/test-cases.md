# Day 15 – Test Cases

| Case | Input | Expected behavior |
|---|---|---|
| 1 | Invoice 2026-10-01, today 2026-12-14 | Due 2026-10-31; 44 overdue days |
| 2 | Invoice 2026-11-14, today 2026-12-14 | Due today; 0 overdue days |
| 3 | Invoice 2026-12-14, today 2026-12-14 | Due 2027-01-13; 0 overdue days |
| 4 | Next working day after Friday 2026-12-24, with 25 and 28 Dec holidays | 2026-12-29 |
| 5 | Instant 2026-12-14T06:00:00Z | 06:00 UTC, 11:30 India, 01:00 New York |

## API notes
- Period represents date-based years/months/days; ChronoUnit counts units between temporal values.
- Instant is a timeline point; LocalDateTime is a wall-clock date/time without zone information.
- ZonedDateTime combines local date/time, a ZoneId and resolved offset.
- DateTimeFormatter is immutable and thread-safe.
