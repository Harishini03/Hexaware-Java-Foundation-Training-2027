import java.time.*;
import java.time.format.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.*;

public class Main {
    record Invoice(String id, LocalDate invoiceDate, double amount, String zone) {
        LocalDate dueDate() { return invoiceDate.plusDays(30); }
        long overdueDays(LocalDate today) {
            return today.isAfter(dueDate()) ? ChronoUnit.DAYS.between(dueDate(), today) : 0;
        }
    }

    static LocalDate nextWorkingDay(LocalDate date, Set<LocalDate> holidays) {
        LocalDate candidate = date.plusDays(1);
        while (candidate.getDayOfWeek() == DayOfWeek.SATURDAY
                || candidate.getDayOfWeek() == DayOfWeek.SUNDAY
                || holidays.contains(candidate)) {
            candidate = candidate.plusDays(1);
        }
        return candidate;
    }

    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 12, 14);
        List<Invoice> invoices = List.of(
            new Invoice("INV-101", LocalDate.of(2026, 10, 1), 12000, "Asia/Kolkata"),
            new Invoice("INV-102", LocalDate.of(2026, 11, 1), 8500, "UTC"),
            new Invoice("INV-103", LocalDate.of(2026, 12, 1), 15000, "America/New_York"),
            new Invoice("INV-104", LocalDate.of(2026, 12, 14), 4200, "Asia/Kolkata"),
            new Invoice("INV-105", LocalDate.of(2026, 11, 14), 9900, "UTC")
        );

        System.out.println("INVOICE DUE-DATE REPORT (as of " + today + ")");
        invoices.stream().sorted(Comparator.comparingLong(i -> -i.overdueDays(today)))
            .forEach(i -> System.out.printf("%s | invoice=%s | due=%s | overdue=%d days%n",
                i.id(), i.invoiceDate(), i.dueDate(), i.overdueDays(today)));

        Set<LocalDate> holidays = Set.of(LocalDate.of(2026, 12, 25), LocalDate.of(2026, 12, 28));
        LocalDate friday = LocalDate.of(2026, 12, 24);
        System.out.println("\nNEXT WORKING DAY after " + friday + " = " + nextWorkingDay(friday, holidays));

        Instant moment = Instant.parse("2026-12-14T06:00:00Z");
        System.out.println("\nTIME-ZONE CONVERSION");
        for (String zone : List.of("UTC", "Asia/Kolkata", "America/New_York")) {
            System.out.println(zone + " = " + moment.atZone(ZoneId.of(zone)));
        }
        System.out.println("Instant represents a point on the UTC timeline; LocalDateTime has no zone/offset.");

        DateTimeFormatter input = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        DateTimeFormatter output = DateTimeFormatter.ofPattern("dd MMM uuuu");
        try {
            LocalDate parsed = LocalDate.parse("14-12-2026", input);
            System.out.println("\nFORMATTED DATE: " + parsed.format(output));
            LocalDate.parse("31-02-2026", input);
        } catch (DateTimeParseException ex) {
            System.out.println("Invalid date handled: " + ex.getParsedString());
        }

        Supplier<LocalDate> todaySupplier = () -> today;
        Consumer<Invoice> printer = i -> System.out.println("Reminder: " + i.id() + " due " + i.dueDate());
        BiPredicate<Invoice, LocalDate> isOverdue = (i, d) -> d.isAfter(i.dueDate());
        System.out.println("\nFUNCTIONAL INTERFACES");
        System.out.println("Supplier date: " + todaySupplier.get());
        invoices.stream().filter(i -> isOverdue.test(i, today)).forEach(printer);
    }
}
