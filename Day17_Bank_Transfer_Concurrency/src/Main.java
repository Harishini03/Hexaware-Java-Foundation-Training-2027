import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.lang.reflect.Method;

public class Main {
    static class UnsafeBalance {
        long value;
        void add(long amount) { value += amount; }
    }
    static class SafeBalance {
        long value;
        synchronized void add(long amount) { value += amount; }
    }

    static long runTasks(ExecutorService executor, Runnable task, int count) throws InterruptedException {
        long start = System.nanoTime();
        for (int i = 0; i < count; i++) executor.submit(task);
        executor.shutdown();
        if (!executor.awaitTermination(2, TimeUnit.MINUTES)) throw new IllegalStateException("Tasks timed out");
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
    }

    public static void main(String[] args) throws Exception {
        int workers = 8, increments = 100_000;
        UnsafeBalance unsafe = new UnsafeBalance();
        SafeBalance safe = new SafeBalance();
        AtomicLong atomic = new AtomicLong();
        ExecutorService pool = Executors.newFixedThreadPool(workers);
        for (int i = 0; i < increments; i++) {
            pool.submit(() -> { unsafe.add(1); safe.add(1); atomic.incrementAndGet(); });
        }
        pool.shutdown();
        if (!pool.awaitTermination(2, TimeUnit.MINUTES)) throw new IllegalStateException("Counter tasks timed out");

        System.out.println("CONCURRENT BALANCE DEMO");
        System.out.println("Expected balance : " + increments);
        System.out.println("Unsynchronised   : " + unsafe.value + " (may be lower due to lost updates)");
        System.out.println("Synchronized     : " + safe.value);
        System.out.println("AtomicLong       : " + atomic.get());

        int ioTasks = 10_000;
        long platformMs = runTasks(Executors.newFixedThreadPool(100), () -> {
            try { Thread.sleep(2); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }, ioTasks);
        System.out.println("\nPLATFORM THREAD POOL");
        System.out.println("Tasks=" + ioTasks + ", elapsed=" + platformMs + " ms");

        System.out.println("\nVIRTUAL THREAD CHECK");
        try {
            Method method = Executors.class.getMethod("newVirtualThreadPerTaskExecutor");
            ExecutorService virtual = (ExecutorService) method.invoke(null);
            long virtualMs = runTasks(virtual, () -> {
                try { Thread.sleep(2); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }, ioTasks);
            System.out.println("Tasks=" + ioTasks + ", elapsed=" + virtualMs + " ms");
        } catch (NoSuchMethodException ex) {
            System.out.println("Virtual threads require JDK 21+. Re-run with JDK 21 or later.");
        }
        System.out.println("Timing varies by CPU, JVM, memory and system load; this is a demonstration, not a benchmark.");
    }
}
