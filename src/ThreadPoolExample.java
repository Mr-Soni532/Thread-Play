/*  📘 NOTES
 * ==========================================================================
 *  10 · THREAD POOLS · ExecutorService · Future
 *  Index → INDEX.md   |   Prev → ReadWriteLockExample.java   |   Next → CountDownLatchExample.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • Thread pool     → set of REUSABLE worker threads + a task queue.
 *                      Saves cost of creating a new thread per task.
 *  • ExecutorService → interface to submit tasks & manage the pool.
 *  • Callable<V>     → task that RETURNS a value, may throw exceptions.
 *  • Future<V>       → handle to a result that comes later. get() BLOCKS.
 *  • ThreadPoolExecutor(core, max, keepAlive, unit, queue [, factory, handler])
 *      core      → threads kept alive always
 *      max       → upper limit of threads
 *      keepAlive → idle time before EXTRA (above core) threads die
 *      queue     → where waiting tasks sit
 *
 *  ── HOW A NEW TASK IS HANDLED (order matters!) ──────────────
 *  1. running threads < core      → create new thread
 *  2. else                         → put in QUEUE
 *  3. queue FULL & threads < max   → create extra thread
 *  4. queue FULL & threads == max  → REJECT
 *  • RejectionDemo: core 1, max 2, queue 2 → 2 running + 2 queued = 4 accepted,
 *    tasks 5 & 6 REJECTED.
 *
 *  ── FACTORY METHODS (Executors.*) ───────────────────────────
 *  • newFixedThreadPool(n)   → n threads, UNBOUNDED queue
 *  • newCachedThreadPool()   → 0 core, unlimited threads, no queue
 *                              (SynchronousQueue), idle threads die after 60s
 *  • newSingleThreadExecutor() → 1 thread, tasks run in order
 *  • newScheduledThreadPool(n) → delayed / repeating tasks
 *  • newVirtualThreadPerTaskExecutor() (Java 21) → 1 virtual thread per task
 *
 *  ── REJECTION POLICIES ──────────────────────────────────────
 *  • AbortPolicy (default) → throws RejectedExecutionException
 *  • CallerRunsPolicy      → submitting thread runs it itself (slows producer)
 *  • DiscardPolicy         → silently drops task
 *  • DiscardOldestPolicy   → drops oldest queued task, retries
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ Forgetting shutdown() → worker threads stay alive → JVM never exits.
 *  ⚠ shutdown()    → no new tasks, finishes queued ones.
 *    shutdownNow() → interrupts running, returns queued tasks.
 *    awaitTermination() → wait for finish.
 *  ⚠ Fixed pool's unbounded queue → OutOfMemoryError under heavy load.
 *    Cached pool → can create thousands of threads.
 *    In production → new ThreadPoolExecutor with a BOUNDED queue.
 *  ⚠ Extra threads (above core) are created ONLY when queue is full.
 *    Unbounded queue → max is never used.
 *  ⚠ execute(): exception kills the worker, gets printed.
 *    submit(): exception hidden inside Future until get() → ExecutionException.
 *  ⚠ future.get() can block forever → use get(timeout, unit).
 *  ⚠ Task submitted after shutdown() → rejected.
 *  ⚠ Pool sizing rule of thumb:
 *      CPU-bound → ≈ number of cores
 *      IO-bound  → cores × (1 + waitTime / computeTime)
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. Why use a thread pool?
 *      → Reuse threads, limit thread count, queue tasks, better performance.
 *  Q2. execute() vs submit()?
 *      → execute: Runnable, no result. submit: returns Future, exceptions
 *        captured inside it.
 *  Q3. Explain ThreadPoolExecutor params & task flow.  → see above.
 *  Q4. shutdown() vs shutdownNow()?
 *  Q5. Why is Executors.newFixedThreadPool risky in production?
 *      → Unbounded queue → memory blow-up.
 *  Q6. Name rejection policies.
 *  Q7. What does future.cancel(true) do?
 *      → Tries to interrupt the running task.
 *  Q8. How do you size a pool?  → CPU-bound vs IO-bound formula.
 * ==========================================================================
 */
import java.util.concurrent.*;

public class ThreadPoolExample {
    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);

        System.out.println("Submitting task...");

        Future<String> future = pool.submit(() -> {
            Thread.sleep(2000); // simulating slow DB call
            return "Data from database";
        });

        System.out.println("Task submitted. Doing other work...");
        Thread.sleep(500);
        System.out.println("Still doing other work...");

        String result = future.get(); // blocks here until result is ready
        System.out.println("Got result: " + result);

        pool.shutdown();
    }
}

class RejectionDemo {
    public static void main(String[] args) {
        // max 2 threads, queue holds only 2 tasks
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                1, 2,
                60L, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(2)
        );

        for (int i = 1; i <= 6; i++) {
            int taskId = i;
            try {
                pool.execute(() -> {
                    try { Thread.sleep(2000); } catch (InterruptedException e) {}
                    System.out.println("Task " + taskId + " done");
                });
                System.out.println("Task " + taskId + " accepted");
            } catch (RejectedExecutionException e) {
                System.out.println("Task " + taskId + " REJECTED — pool is full!");
            }
        }

        pool.shutdown();
    }
}


class CachedThreadPoolDemo {
    public static void main(String[] args) throws InterruptedException {
        ExecutorService pool = Executors.newCachedThreadPool();

        System.out.println("Submitting 5 tasks simultaneously...\n");

        for (int i = 1; i <= 5; i++) {
            int taskId = i;
            pool.execute(() -> {
                System.out.println("Task " + taskId + " START  — thread: " + Thread.currentThread().getName());
                try { Thread.sleep(2000); } catch (InterruptedException e) {}
                System.out.println("Task " + taskId + " DONE   — thread: " + Thread.currentThread().getName());
            });
        }

        Thread.sleep(3000); // wait for all tasks to finish

        System.out.println("\nSubmitting 3 more tasks (threads should be reused)...\n");

        for (int i = 6; i <= 8; i++) {
            int taskId = i;
            pool.execute(() -> {
                System.out.println("Task " + taskId + " START  — thread: " + Thread.currentThread().getName());
                try { Thread.sleep(500); } catch (InterruptedException e) {}
                System.out.println("Task " + taskId + " DONE   — thread: " + Thread.currentThread().getName());
            });
        }

        pool.shutdown();
    }
}