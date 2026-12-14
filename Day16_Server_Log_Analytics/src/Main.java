import java.nio.file.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.*;

public class Main {
    record LogEntry(LocalDateTime time, String level, String service, long responseMs, String message) { }
    record ParseResult(LogEntry entry, String error) {
        boolean valid() { return entry != null; }
    }
    static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    static ParseResult parse(String line) {
        try {
            String[] p = line.split("\\|", 5);
            if (p.length != 5) throw new IllegalArgumentException("Expected 5 fields");
            LogEntry e = new LogEntry(LocalDateTime.parse(p[0], FORMAT), p[1],
                    p[2], Long.parseLong(p[3]), p[4]);
            if (e.responseMs() < 0) throw new IllegalArgumentException("Negative response time");
            return new ParseResult(e, null);
        } catch (RuntimeException ex) {
            return new ParseResult(null, ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    public static void main(String[] args) throws IOException {
        Path path = args.length > 0 ? Path.of(args[0]) : Path.of("data/application.log");
        List<ParseResult> parsed;
        try (Stream<String> lines = Files.lines(path)) {
            parsed = lines.map(Main::parse).toList();
        }
        List<LogEntry> logs = parsed.stream().filter(ParseResult::valid).map(ParseResult::entry).toList();
        long malformed = parsed.stream().filter(p -> !p.valid()).count();
        System.out.println("VALID LOGS: " + logs.size());
        System.out.println("MALFORMED LOGS: " + malformed);

        System.out.println("\nFIRST 10 DISTINCT ERROR MESSAGES");
        logs.stream().filter(e -> e.level().equalsIgnoreCase("ERROR"))
            .flatMap(e -> Stream.of(e.message())).distinct().sorted().limit(10).forEach(System.out::println);

        System.out.println("\nERROR COUNT PER HOUR");
        Map<String, Long> perHour = logs.stream().filter(e -> e.level().equalsIgnoreCase("ERROR"))
            .collect(Collectors.groupingBy(e -> e.time().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:00")),
                    TreeMap::new, Collectors.counting()));
        perHour.forEach((hour, count) -> System.out.println(hour + " -> " + count));

        System.out.println("\nAVERAGE RESPONSE TIME BY SERVICE");
        Map<String, Double> averages = logs.stream().collect(Collectors.groupingBy(LogEntry::service,
                TreeMap::new, Collectors.averagingLong(LogEntry::responseMs)));
        averages.forEach((service, avg) -> System.out.printf("%s -> %.2f ms%n", service, avg));

        long maxReduce = logs.stream().map(LogEntry::responseMs).reduce(0L, Math::max);
        long maxOperation = logs.stream().mapToLong(LogEntry::responseMs).max().orElse(0);
        System.out.println("\nMAX RESPONSE (reduce): " + maxReduce);
        System.out.println("MAX RESPONSE (max): " + maxOperation);
        System.out.println("SERVICES: " + logs.stream().map(LogEntry::service).distinct().sorted()
                .collect(Collectors.joining(", ")));

        System.out.println("\nMALFORMED ROW DETAILS");
        parsed.stream().filter(p -> !p.valid()).forEach(p -> System.out.println(p.error()));

        long loopStart = System.nanoTime();
        long loopErrors = 0;
        for (LogEntry e : logs) if (e.level().equalsIgnoreCase("ERROR")) loopErrors++;
        long loopTime = System.nanoTime() - loopStart;
        long streamStart = System.nanoTime();
        long streamErrors = logs.stream().filter(e -> e.level().equalsIgnoreCase("ERROR")).count();
        long streamTime = System.nanoTime() - streamStart;
        long parallelStart = System.nanoTime();
        long parallelErrors = logs.parallelStream().filter(e -> e.level().equalsIgnoreCase("ERROR")).count();
        long parallelTime = System.nanoTime() - parallelStart;
        System.out.println("\nERROR COUNT CHECK: loop=" + loopErrors + ", stream=" + streamErrors
                + ", parallel=" + parallelErrors);
        System.out.println("NANOSECONDS (one run; not a benchmark): loop=" + loopTime
                + ", stream=" + streamTime + ", parallel=" + parallelTime);
    }
}
