/*  📘 NOTES
 * ==========================================================================
 *  13 · Semaphore
 *  Index → INDEX.md   |   Prev → CyclicBarrierExample.java   |   Next → ThreadLocalDemo.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • Semaphore(N) → holds N PERMITS.
 *      acquire() → take 1 permit (block if 0 left)
 *      release() → give 1 permit back
 *  • Use → LIMIT how many threads access something at once
 *          (DB connections, API calls, downloads).
 *  • Binary semaphore → Semaphore(1) ≈ a lock (but no owner).
 *  • tryAcquire()          → take permit if available, else false immediately.
 *  • tryAcquire(t, unit)   → wait up to t, then give up.
 *  • Fair → new Semaphore(n, true): FIFO order.
 *
 *  ── KEY POINTS ──────────────────────────────────────────────
 *  • WithSemaphore  → 10 threads, only 3 inside at a time.
 *  • TryAcquireDemo → 5 threads, 2 permits → 3 threads SKIP the work.
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ BUG in WithSemaphore: release() is in finally even when acquire()
 *    was interrupted → releases a permit never taken → permits grow above 3.
 *    FIX: call acquire() BEFORE the try, then try { work } finally { release(); }
 *    (TryAcquireDemo does this correctly.)
 *  ⚠ No ownership → ANY thread can release; release() without acquire()
 *    just adds a permit.
 *  ⚠ Forgetting release() → permits leak → eventually everyone blocks.
 *  ⚠ availablePermits() is a snapshot — can change immediately.
 *  ⚠ new Semaphore(0) is valid → used as a "signal" (await an event).
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. What is a semaphore? Use case?
 *      → Permit counter to limit concurrent access (connection pool).
 *  Q2. Semaphore vs Lock / mutex?
 *      → Lock: 1 thread, owner must unlock.
 *        Semaphore: N threads, any thread can release.
 *  Q3. What is a binary semaphore?  → Semaphore with 1 permit.
 *  Q4. acquire() vs tryAcquire()?  → blocking vs non-blocking.
 *  Q5. Can one thread release a permit acquired by another?  → Yes.
 * ==========================================================================
 */
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class SemaphoreExample {
}


class WithSemaphore { // maximum 3 threads in this section at any time, rest wait outside.
    public static void main(String[] args) {
        Semaphore semaphore = new Semaphore(3); // only 3 permits available

        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                10, 10, 0L, TimeUnit.SECONDS, new LinkedBlockingQueue<>()
        );

        for (int i = 1; i <= 10; i++) {
            int threadId = i;
            pool.execute(() -> {
                try {
                    System.out.println("Thread " + threadId + " waiting for permit...");
                    semaphore.acquire(); // blocks if no permit available
                    System.out.println("Thread " + threadId + " GOT permit — connecting to DB | permits left: " + semaphore.availablePermits());

                    Thread.sleep(2000); // simulating DB work

                    System.out.println("Thread " + threadId + " releasing permit");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    semaphore.release(); // ALWAYS in finally — ⚠ but only if acquire() succeeded (see EDGE CASES)
                }
            });
        }

        pool.shutdown();
    }
}

class TryAcquireDemo {
    public static void main(String[] args) {
        Semaphore semaphore = new Semaphore(2);

        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                5, 5, 0L, TimeUnit.SECONDS, new LinkedBlockingQueue<>()
        );

        for (int i = 1; i <= 5; i++) {
            int threadId = i;
            pool.execute(() -> {
                boolean gotPermit = semaphore.tryAcquire(); // returns immediately - semaphore.tryAcquire(1, TimeUnit.SECONDS) for wait then quit
                if (gotPermit) {
                    try {
                        System.out.println("Thread " + threadId + " got permit, doing work");
                        Thread.sleep(2000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        semaphore.release();
                    }
                } else {
                    System.out.println("Thread " + threadId + " no permit available, skipping");
                }
            });
        }

        pool.shutdown();
    }
}