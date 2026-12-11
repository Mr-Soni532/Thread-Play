/*  📘 NOTES
 * ==========================================================================
 *  11 · CountDownLatch
 *  Index → INDEX.md   |   Prev → ThreadPoolExample.java   |   Next → CyclicBarrierExample.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • CountDownLatch → a counter that starts at N.
 *      countDown() → N - 1
 *      await()     → block until N == 0
 *  • ONE-TIME use → once it hits 0 it can't be reset.
 *
 *  ── KEY POINTS (2 patterns in this file) ────────────────────
 *  1. CountDownLatchExample → MAIN waits for N WORKERS   (latch = N)
 *  2. StartingGun           → N WORKERS wait for MAIN    (latch = 1)
 *  • Real use: app startup waits until DB, cache, config are ready.
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ Put countDown() in finally → if a worker throws, count still drops.
 *    Otherwise await() hangs forever.
 *  ⚠ Prefer await(timeout, unit) → returns false if time runs out.
 *  ⚠ Extra countDown() calls after 0 → no error, stays 0.
 *  ⚠ Can't reuse / reset → use CyclicBarrier or Phaser.
 *  ⚠ Pool deadlock: if tasks calling await() fill ALL pool threads, the
 *    tasks that would call countDown() never get a thread → hang.
 *  ⚠ getCount() is just a snapshot; can change right after reading.
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. What is CountDownLatch? Use case?
 *      → Make thread(s) wait until N events happen. e.g. service startup.
 *  Q2. CountDownLatch vs join()?
 *      → join needs Thread references & waits for thread END.
 *        Latch waits for an EVENT, works with thread pools.
 *  Q3. CountDownLatch vs CyclicBarrier?
 *      → Latch: one-time, others count down, waiter is separate.
 *        Barrier: reusable, the threads wait for EACH OTHER.
 *  Q4. Can a latch be reused?  → No.
 * ==========================================================================
 */
import java.util.concurrent.*;

public class CountDownLatchExample { // main waiting for worker to finish
        public static void main(String[] args) throws InterruptedException {
        int workerCount = 3;
        CountDownLatch latch = new CountDownLatch(workerCount); // counter = 3
        ExecutorService pool = Executors.newFixedThreadPool(3);

        for (int i = 1; i <= workerCount; i++) {
            int workerId = i;
            pool.execute(() -> {
                try {
                    Thread.sleep(1000L * workerId);
                    System.out.println("Worker " + workerId + " finished");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    latch.countDown(); // decrement counter by 1
                    System.out.println("Latch count now: " + latch.getCount());
                }
            });
        }

        System.out.println("Main thread waiting for workers...");
        latch.await(); // blocks here until counter hits 0
        System.out.println("All workers done! Proceeding...");

        pool.shutdown();
    }
}

class StartingGun { // worker waiting for main to finish
    public static void main(String[] args) throws InterruptedException {
        CountDownLatch startSignal = new CountDownLatch(1); // counter = 1
        ExecutorService pool = Executors.newFixedThreadPool(4);

        for (int i = 1; i <= 4; i++) {
            int runnerId = i;
            pool.execute(() -> {
                try {
                    System.out.println("Runner " + runnerId + " is ready...");
                    startSignal.await(); // all runners wait here
                    System.out.println("Runner " + runnerId + " STARTED!");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        Thread.sleep(1000); // give all runners time to reach the line
        System.out.println("\nReady... Set... GO!\n");
        startSignal.countDown(); // fires all runners at once

        pool.shutdown();
    }
}
