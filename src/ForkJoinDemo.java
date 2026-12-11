/*  📘 NOTES
 * ==========================================================================
 *  15 · FORK / JOIN FRAMEWORK
 *  Index → INDEX.md   |   Prev → ThreadLocalDemo.java   |   Next → CompletableFutureExample.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • Fork/Join   → divide-and-conquer: SPLIT big task → solve parts in
 *                  parallel → COMBINE results.
 *  • fork()      → push subtask to the pool (async).
 *  • join()      → wait for that subtask's result.
 *  • compute()   → the logic; split or solve directly.
 *  • RecursiveTask<V> → returns a value.  RecursiveAction → returns nothing.
 *  • THRESHOLD   → size below which we stop splitting and just loop.
 *  • Work-stealing → each worker has its own deque; idle workers STEAL
 *                    tasks from busy ones → CPUs stay busy.
 *  • ForkJoinPool.commonPool() → shared JVM-wide pool used by parallel
 *                                streams & CompletableFuture by default.
 *
 *  ── KEY POINTS ──────────────────────────────────────────────
 *  • Best pattern:  left.fork();  right.compute();  left.join();
 *    → current thread does useful work instead of just waiting.
 *  • invoke(task) → submit + wait for result.
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ left.fork(); left.join(); right.fork(); right.join();
 *    → runs one after another = NO parallelism.
 *  ⚠ Threshold too small → task overhead > work. Too big → little parallelism.
 *  ⚠ 100 numbers is tiny → a plain loop is faster. Demo only.
 *  ⚠ Don't do blocking IO / sleep in ForkJoin tasks (esp. commonPool)
 *    → starves parallel streams & CompletableFutures app-wide.
 *  ⚠ Exception inside compute() is re-thrown at join()/invoke().
 *  ⚠ ForkJoinPool threads are DAEMON → if main exits early, work is lost.
 *  ⚠ commonPool size = CPU cores − 1.
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. What is work-stealing?
 *      → Idle threads take tasks from other threads' queues.
 *  Q2. RecursiveTask vs RecursiveAction?  → returns value vs not.
 *  Q3. ForkJoinPool vs ThreadPoolExecutor?
 *      → FJ: recursive split tasks, work-stealing, CPU-bound.
 *        TPE: independent tasks, single shared queue, IO/general work.
 *  Q4. Why compute() one half on the current thread?
 *      → Avoids an idle thread just waiting on join().
 *  Q5. Which pool do parallel streams use?  → ForkJoinPool.commonPool().
 * ==========================================================================
 */
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

public class ForkJoinDemo {

    static class SumTask extends RecursiveTask<Long> {
        private final int[] array;
        private final int start, end;
        private static final int THRESHOLD = 50; // split if bigger than this

        SumTask(int[] array, int start, int end) {
            this.array = array;
            this.start = start;
            this.end = end;
        }

        @Override
        protected Long compute() {
            int length = end - start;

            if (length <= THRESHOLD) {
                // small enough — compute directly
                System.out.println("Computing chunk [" + start + " to " + end + "] on thread: " + Thread.currentThread().getName());
                long sum = 0;
                for (int i = start; i < end; i++) sum += array[i];
                return sum;
            }

            // too big — split into two halves
            int mid = (start + end) / 2;
            System.out.println("Splitting [" + start + " to " + end + "] into two halves");

            SumTask leftTask  = new SumTask(array, start, mid);
            SumTask rightTask = new SumTask(array, mid, end);

            leftTask.fork();                  // submit left to pool asynchronously
            long rightResult = rightTask.compute(); // compute right on current thread
            long leftResult  = leftTask.join();     // wait for left to finish

            return leftResult + rightResult;
        }
    }

    public static void main(String[] args) throws Exception {
        int[] array = new int[100];
        for (int i = 0; i < array.length; i++) array[i] = i + 1;

        ForkJoinPool pool = new ForkJoinPool(4); // 4 worker threads

        long start = System.currentTimeMillis();
        Long sum = pool.invoke(new SumTask(array, 0, array.length));
        long time = System.currentTimeMillis() - start;

        System.out.println("\nSum: " + sum);
        System.out.println("Time: " + time + "ms");
    }
}