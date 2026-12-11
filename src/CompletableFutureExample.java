/*  📘 NOTES
 * ==========================================================================
 *  16 · CompletableFuture  (async pipelines)
 *  Index → INDEX.md   |   Prev → ForkJoinDemo.java   |   Next → VolatileExample.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • Future            → result later, but only via BLOCKING get().
 *                        Can't chain, combine, or handle errors nicely.
 *  • CompletableFuture → Future + non-blocking chaining, combining,
 *                        error handling, manual complete().
 *  • supplyAsync(sup)  → run async, RETURNS a value.
 *  • runAsync(run)     → run async, no value.
 *  • thenApply(fn)     → TRANSFORM result (like map).          T → U
 *  • thenAccept(c)     → CONSUME result, returns nothing.      T → void
 *  • thenRun(r)        → run after, ignores result.
 *  • thenCompose(fn)   → chain DEPENDENT async call (flatMap). T → CF<U>
 *  • thenCombine(o,f)  → two INDEPENDENT futures → merge results.
 *  • allOf(...)        → wait for ALL (returns CF<Void>).
 *  • anyOf(...)        → completes when the FIRST one does.
 *  • exceptionally(f)  → on error, return a fallback value.
 *  • handle(f)         → gets (result, error) → always runs.
 *  • whenComplete(f)   → side effect (logging), doesn't change result.
 *  • ...Async variants (thenApplyAsync) → run callback on a pool thread.
 *
 *  ── KEY POINTS (timing in demos) ────────────────────────────
 *  • ThenComposeDemo → ~2s  (user THEN orders → sequential)
 *  • ThenCombineDemo → ~1s  (user & weather in parallel)
 *  • AllOfDemo       → ~2s  (time of the SLOWEST task)
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ Default pool = ForkJoinPool.commonPool() (shared, daemon, cores−1).
 *    Blocking IO there starves everything → pass your own Executor.
 *  ⚠ CompletableFutureExample.main never waits → "Done" may not print.
 *    Its custom pool is never shut down → JVM keeps running.
 *    Same for CompletableFutureBasic's pool → call shutdown().
 *  ⚠ get() → checked ExecutionException.  join() → unchecked CompletionException.
 *  ⚠ No exceptionally/handle and nobody calls get/join → error is SILENTLY lost.
 *  ⚠ In exceptionally, ex is often CompletionException → use ex.getCause().
 *  ⚠ thenApply with a function returning CF → CF<CF<T>>. Use thenCompose.
 *  ⚠ Non-async callbacks may run on the completing thread OR the caller
 *    thread (if already done) → don't assume which.
 *  ⚠ cancel(true) does NOT interrupt the running task.
 *  ⚠ Timeouts (Java 9+): orTimeout(), completeOnTimeout(value, ...).
 *  ⚠ AllOfDemo's HashMap/HashSet are unused — leftover scratch.
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. Future vs CompletableFuture?
 *      → CF supports chaining, combining, callbacks & error handling without blocking.
 *  Q2. thenApply vs thenCompose?
 *      → thenApply: sync transform (map). thenCompose: next async call (flatMap).
 *  Q3. thenCombine vs allOf?
 *      → thenCombine: exactly 2, merges results. allOf: many, returns Void.
 *  Q4. exceptionally vs handle vs whenComplete?
 *      → fallback on error / always runs & can change result / side-effect only.
 *  Q5. Which thread pool is used by default? Why pass a custom one?
 *      → commonPool; to isolate & size it for IO work.
 *  Q6. get() vs join()?  → checked vs unchecked exception.
 *  Q7. How to add a timeout?  → orTimeout() / completeOnTimeout().
 * ==========================================================================
 */
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.concurrent.*;

public class CompletableFutureExample {
    static String fetchUser(){ return "RESULT";}
    static String fetchOrders(String user){ return "user's Orders";}

    public static void main(String[] args) {
        // Without custom pool — uses ForkJoinPool.commonPool() (shared, uncontrolled)
        CompletableFuture.supplyAsync(() -> fetchUser());

        // With custom pool — you control threads, queue, rejection (production way)
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                4, 10, 60L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(100)
        );

        CompletableFuture.supplyAsync(() -> fetchUser(), pool)
                .thenCompose(user -> CompletableFuture.supplyAsync(() -> fetchOrders(user), pool))
                .thenAccept(orders -> System.out.println("Done: " + orders));
    }
}

class CompletableFutureBasic {
    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(3);
        System.out.println("Main thread: " + Thread.currentThread().getName());

        Future<String> future = pool.submit(() -> {
            System.out.println("Fetching user... thread: " + Thread.currentThread().getName());
            try { Thread.sleep(1000); } catch (InterruptedException e) {}
            return "UserData";
        });

        System.out.println("Main thread free, doing other work...");
        Thread.sleep(500);
        System.out.println("Still doing other work...");

        String result = future.get(); // only block when you actually need it
        System.out.println("Got: " + result);
    }
}

class ThenApplyDemo { // transform the result
    public static void main(String[] args) throws Exception {

        CompletableFuture<String> future = CompletableFuture
                .supplyAsync(() -> {
                    System.out.println("Step 1: Fetching raw data...");
                    try { Thread.sleep(1000); } catch (InterruptedException e) {}
                    return "raw_username";
                })
                .thenApply(raw -> {
                    System.out.println("Step 2: Transforming: " + raw);
                    return raw.toUpperCase();
                })
                .thenApply(upper -> {
                    System.out.println("Step 3: Formatting: " + upper);
                    return "Hello, " + upper + "!";
                });

        System.out.println("Pipeline built. Main thread free...");
        System.out.println("Final result: " + future.get());
    }
}

class ThenComposeDemo { // chaining two dependent async tasks
    static CompletableFuture<String> fetchUser(int id) {
        return CompletableFuture.supplyAsync(() -> {
            System.out.println("Fetching user " + id + "...");
            try { Thread.sleep(1000); } catch (InterruptedException e) {}
            return "Alice";
        });
    }

    static CompletableFuture<String> fetchOrders(String username) {
        return CompletableFuture.supplyAsync(() -> {
            System.out.println("Fetching orders for " + username + "...");
            try { Thread.sleep(1000); } catch (InterruptedException e) {}
            return "Order#101, Order#102";
        });
    }

    public static void main(String[] args) throws Exception {
        long start = System.currentTimeMillis();

        CompletableFuture<String> result = fetchUser(1)
                .thenCompose(user -> fetchOrders(user)); // user feeds into next async call

        System.out.println("Result: " + result.get());
        System.out.println("Time: " + (System.currentTimeMillis() - start) + "ms");
    }
}

class ThenCombineDemo {  //  two independent tasks in parallel then combine their result
    public static void main(String[] args) throws Exception {
        long start = System.currentTimeMillis();

        CompletableFuture<String> userFuture = CompletableFuture.supplyAsync(() -> {
            System.out.println("Fetching user...");
            try { Thread.sleep(1000); } catch (InterruptedException e) {}
            return "Alice";
        });

        CompletableFuture<String> weatherFuture = CompletableFuture.supplyAsync(() -> {
            System.out.println("Fetching weather...");
            try { Thread.sleep(1000); } catch (InterruptedException e) {}
            return "Sunny";
        });

        // both run in parallel, combine when both done
        CompletableFuture<String> combined = userFuture.thenCombine(weatherFuture,
                (user, weather) -> "Hello " + user + "! Weather today: " + weather);

        System.out.println(combined.get());
        System.out.println("Time: " + (System.currentTimeMillis() - start) + "ms");
    }
}

class AllOfDemo { // wait for many tasks in parallel
    public static void main(String[] args) throws Exception {
        long start = System.currentTimeMillis();
        HashMap<Integer, Integer> map = new HashMap<>();
        HashSet<Integer> map1= new HashSet<>();

        CompletableFuture<String> task1 = CompletableFuture.supplyAsync(() -> {
            try { Thread.sleep(1000); } catch (InterruptedException e) {}
            System.out.println("Task 1 done");
            return "Result1";
        });

        CompletableFuture<String> task2 = CompletableFuture.supplyAsync(() -> {
            try { Thread.sleep(2000); } catch (InterruptedException e) {}
            System.out.println("Task 2 done");
            return "Result2";
        });

        CompletableFuture<String> task3 = CompletableFuture.supplyAsync(() -> {
            try { Thread.sleep(1500); } catch (InterruptedException e) {}
            System.out.println("Task 3 done");
            return "Result3";
        });

        // allOf returns Void — so collect results manually after
        CompletableFuture.allOf(task1, task2, task3).join();

        System.out.println("All done! Collecting results...");
        System.out.println(task1.get() + ", " + task2.get() + ", " + task3.get());
        System.out.println("Time: " + (System.currentTimeMillis() - start) + "ms");
    }
}

class ExceptionDemo {
    public static void main(String[] args) throws Exception {

        CompletableFuture<String> future = CompletableFuture
                .supplyAsync(() -> {
                    System.out.println("Fetching data...");
                    if (true) throw new RuntimeException("DB connection failed!");
                    return "data";
                })
                .exceptionally(ex -> {
                    System.out.println("Error caught: " + ex.getMessage());
                    return "fallback data"; // return a default value
                })
                .thenApply(data -> {
                    System.out.println("Processing: " + data);
                    return data.toUpperCase();
                });

        System.out.println("Final: " + future.get());
    }
}

