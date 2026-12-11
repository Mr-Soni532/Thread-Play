/*  📘 NOTES
 * ==========================================================================
 *  12 · CyclicBarrier
 *  Index → INDEX.md   |   Prev → CountDownLatchExample.java   |   Next → SemaphoreExample.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • CyclicBarrier(N, action) → N threads wait for EACH OTHER at a point;
 *    when the N-th arrives, all are released together.
 *  • Barrier action → optional Runnable, runs ONCE per trip, on the
 *    LAST thread that arrived (see thread name in output).
 *  • Cyclic → auto-resets after each trip → reusable for next phase.
 *  • BrokenBarrierException → barrier is "broken" (someone interrupted,
 *    timed out, or reset() was called).
 *
 *  ── KEY POINTS ──────────────────────────────────────────────
 *  • Here: 3 workers, 3 phases. Nobody starts phase 2 until all finish phase 1.
 *  • Use: multi-step simulations, parallel computation in rounds, games.
 *
 *    | CountDownLatch          | CyclicBarrier                 |
 *    |-------------------------|-------------------------------|
 *    | one-time                | reusable                      |
 *    | waits for EVENTS        | waits for THREADS             |
 *    | countDown() ≠ await()   | every thread calls await()    |
 *    | no action on release    | optional barrier action       |
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ Pool threads < parties → DEADLOCK: waiting threads hold all workers,
 *    the rest never start. Here pool 3 = parties 3 ✅.
 *  ⚠ One thread interrupted / times out → barrier BROKEN → all others
 *    get BrokenBarrierException.
 *  ⚠ Exception inside barrier action → barrier broken.
 *  ⚠ catch block here sets interrupt flag even for BrokenBarrierException
 *    → misleading; handle them separately.
 *  ⚠ await(timeout) → TimeoutException + breaks barrier for everyone.
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. CyclicBarrier vs CountDownLatch?  → see table.
 *  Q2. Which thread runs the barrier action?  → the last one to arrive.
 *  Q3. What if one thread fails while others wait?
 *      → BrokenBarrierException for all waiting threads.
 *  Q4. What is Phaser?
 *      → Flexible barrier: parties can register/deregister dynamically.
 * ==========================================================================
 */
import java.util.concurrent.*;

public class CyclicBarrierExample {
    public static void main(String[] args) throws InterruptedException {
        int workerCount = 3;

        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                3, 3,
                0L, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>()
        );

        CyclicBarrier barrier = new CyclicBarrier(workerCount, () -> {
            System.out.println("--- All workers synced on thread: "
                    + Thread.currentThread().getName() + " ---\n");
        });

        for (int i = 1; i <= workerCount; i++) {
            int workerId = i;
            pool.execute(() -> {
                try {
                    // Phase 1
                    Thread.sleep(workerId * 500);
                    System.out.println("Worker " + workerId + " done with phase 1"
                            + " | thread: " + Thread.currentThread().getName());
                    barrier.await();

                    // Phase 2
                    Thread.sleep(workerId * 300);
                    System.out.println("Worker " + workerId + " done with phase 2"
                            + " | thread: " + Thread.currentThread().getName());
                    barrier.await();

                    // Phase 3
                    System.out.println("Worker " + workerId + " done with phase 3"
                            + " | thread: " + Thread.currentThread().getName());

                } catch (InterruptedException | BrokenBarrierException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        pool.shutdown();
        pool.awaitTermination(30, TimeUnit.SECONDS);
        System.out.println("\nAll phases complete. Pool shut down.");
    }
}