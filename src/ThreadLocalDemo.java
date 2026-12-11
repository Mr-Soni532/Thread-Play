/*  📘 NOTES
 * ==========================================================================
 *  14 · ThreadLocal
 *  Index → INDEX.md   |   Prev → SemaphoreExample.java   |   Next → ForkJoinDemo.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • ThreadLocal<T> → variable where EACH THREAD has its OWN copy.
 *                     No sharing → no locking needed.
 *  • withInitial(supplier) → creates the value lazily, on first get() per thread.
 *  • Methods → get(), set(value), remove().
 *
 *  ── KEY POINTS ──────────────────────────────────────────────
 *  • SimpleDateFormat is NOT thread-safe. Options:
 *      new object each time → slow
 *      synchronized          → threads wait
 *      ThreadLocal           → one per thread ✅
 *      DateTimeFormatter     → immutable & thread-safe (best, Java 8+)
 *  • 6 tasks, 3 threads → "Creating new SDF" prints only 3 times.
 *  • Real uses: per-request user/tenant id, transaction context,
 *    Spring @Transactional, logging MDC.
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ Thread pools REUSE threads → value from task 1 leaks into task 2
 *    on same thread. Always: try { ... } finally { tl.remove(); }
 *  ⚠ Memory leak: value lives as long as the thread (pool threads live
 *    forever). Big objects / app-server classloader leaks.
 *  ⚠ Child threads DON'T see parent's value → InheritableThreadLocal
 *    (but doesn't work well with pools).
 *  ⚠ Virtual threads (Java 21): millions of threads → millions of copies.
 *    Newer alternative: ScopedValue.
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. What is ThreadLocal? Use case?
 *      → Per-thread variable. User context per request, date formatters.
 *  Q2. Why call remove()?
 *      → Avoid memory leaks & data leaking between tasks in pools.
 *  Q3. Does ThreadLocal replace synchronization?
 *      → It AVOIDS sharing instead of locking; only fits when each thread
 *        can have its own copy.
 *  Q4. What is InheritableThreadLocal?
 *      → Child thread gets a copy of parent's value at creation time.
 * ==========================================================================
 */
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class ThreadLocalDemo {
    // each thread gets its own SimpleDateFormat — no sharing
    static ThreadLocal<SimpleDateFormat> sdf = ThreadLocal.withInitial(
            () -> {
                System.out.println("Creating new SDF for: " + Thread.currentThread().getName());
                return new SimpleDateFormat("yyyy-MM-dd");
            }
    );

    public static void main(String[] args) throws InterruptedException {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                3, 3, 0L, TimeUnit.SECONDS, new LinkedBlockingQueue<>()
        );

        for (int i = 0; i < 6; i++) {
            pool.execute(() -> {
                // each thread gets its own copy, initializer runs once per thread
                String formatted = sdf.get().format(new Date());
                System.out.println(Thread.currentThread().getName() + " → " + formatted);
            });
        }

        pool.shutdown();
    }
}