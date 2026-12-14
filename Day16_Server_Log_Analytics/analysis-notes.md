# Day 16 – Analysis Notes

## Why parsing returns a result object
A malformed line is converted to ParseResult(entry=null, error=...). This keeps the pipeline alive and makes the failure count/report explicit. A production parser should also retain the original line number and raw line for support investigation.

## Stream operations used
- filter selects ERROR rows.
- map extracts a field such as message or response time.
- flatMap is useful when one log entry contains multiple tags/words and each must become a stream element.
- sorted orders messages or records.
- distinct removes duplicate messages.
- limit restricts output to the first requested number.
- groupingBy/counting aggregates counts; averagingLong computes service response averages.
- reduce(Math::max) and max() both find a maximum here; max() communicates the intent more clearly.

## Loop versus stream
A loop can be easier to step through and debug when logic has many branches or mutable state. Streams make transformations and aggregation concise. Parallel streams are not automatically faster: splitting, scheduling and merging have overhead, and blocking I/O or shared mutable state can hurt performance. Compare on representative 100,000-row data with repeated warm runs and a proper benchmark harness; the included nanosecond timings are only a demonstration.
