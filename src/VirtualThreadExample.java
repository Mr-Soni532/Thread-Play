/*  📘 NOTES
 * ==========================================================================
 *  21 · VIRTUAL THREADS  (Java 21+)
 *  Index → INDEX.md   |   Prev → ConditionExample.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • Platform thread → normal Java thread = 1 OS thread. Heavy (~1MB stack),
 *                      you can have only thousands.
 *  • Virtual thread  → lightweight thread managed by the JVM, not the OS.
 *                      You can have MILLIONS.
 *  • Carrier thread  → the platform thread a virtual thread runs on.
 *  • Mounting / Unmounting → when a virtual thread BLOCKS (IO, sleep),
 *                      JVM unmounts it, freeing the carrier for another one.
 *  • Pinning         → virtual thread can't unmount → blocks its carrier.
 *
 *  ── HOW TO CREATE (Java 21) ─────────────────────────────────
 *  • Thread.startVirtualThread(runnable)
 *  • Thread.ofVirtual().name("v1").start(runnable)
 *  • Executors.newVirtualThreadPerTaskExecutor()   ← most common
 *
 *  ── KEY POINTS ──────────────────────────────────────────────
 *  • Your project is JDK 17 → main() shows the PROBLEM:
 *    1000 blocking tasks / 100 threads ≈ 10s.
 *  • With virtual threads (commented code) 10,000 tasks ≈ 1s.
 *  • Best for IO-bound work (HTTP calls, DB, files) — "thread per request".
 *  • Write simple blocking code; get async-level scalability.
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ NO speed-up for CPU-bound work — cores are still the limit.
 *  ⚠ Don't POOL virtual threads → they're cheap; create one per task.
 *  ⚠ Pinning: blocking inside synchronized (before Java 24) or native
 *    code pins the carrier → use ReentrantLock in hot paths.
 *  ⚠ ThreadLocal works but millions of copies = memory; prefer ScopedValue.
 *  ⚠ Virtual threads are always DAEMON → JVM won't wait for them.
 *  ⚠ setPriority() / setDaemon(false) have no effect on them.
 *  ⚠ Limit access to scarce resources (DB) with a Semaphore,
 *    not by limiting thread count.
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. Virtual vs platform thread?
 *      → JVM-managed & cheap vs OS-managed & heavy.
 *  Q2. When should you NOT use virtual threads?
 *      → CPU-heavy tasks; code with long synchronized blocking (pinning).
 *  Q3. What is a carrier thread? What is pinning?  → see definitions.
 *  Q4. Should virtual threads be pooled?  → No.
 *  Q5. Virtual threads vs CompletableFuture/reactive?
 *      → Same scalability for IO, but plain readable blocking code.
 * ==========================================================================
 */
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class VirtualThreadExample {
    // Runs on JDK 17: shows the PROBLEM virtual threads solve.
    // 1000 tasks that each "wait on IO" for 1s, with only 100 platform threads
    // → ~10 seconds, because threads sit idle while blocked.
    public static void main(String[] args) throws InterruptedException {
        long start = System.currentTimeMillis();

        ExecutorService pool = Executors.newFixedThreadPool(100);
        for (int i = 0; i < 1000; i++) {
            pool.submit(() -> {
                try { Thread.sleep(1000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            });
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);

        System.out.println("Platform threads (100): " + (System.currentTimeMillis() - start) + "ms"); // ~10000ms
    }

    /* ---- JAVA 21+ ONLY (project is on JDK 17) — switch SDK to 21, then uncomment ----

    static void virtualDemo() throws InterruptedException {
        long start = System.currentTimeMillis();

        try (ExecutorService vexec = Executors.newVirtualThreadPerTaskExecutor()) { // auto close = wait
            for (int i = 0; i < 10_000; i++) {
                vexec.submit(() -> {
                    try { Thread.sleep(1000); } catch (InterruptedException e) {}
                });
            }
        }
        System.out.println("Virtual threads (10,000 tasks): "
                + (System.currentTimeMillis() - start) + "ms");          // ~1000ms

        // Other ways to create one:
        Thread v1 = Thread.ofVirtual().name("v1").start(() -> System.out.println("Hi from " + Thread.currentThread()));
        Thread v2 = Thread.startVirtualThread(() -> System.out.println("isVirtual = " + Thread.currentThread().isVirtual()));
        v1.join(); v2.join();
    }
    ----------------------------------------------------------------------------- */
}
