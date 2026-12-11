/*  📘 NOTES
 * ==========================================================================
 *  18 · ATOMIC CLASSES & CAS
 *  Index → INDEX.md   |   Prev → VolatileExample.java   |   Next → ConcurrentCollectionsExample.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • Atomic classes → thread-safe single variables without locks.
 *    AtomicInteger, AtomicLong, AtomicBoolean, AtomicReference<T>.
 *  • CAS (Compare-And-Swap) → CPU instruction:
 *      "if value == EXPECTED, set NEW, return true; else return false".
 *  • Lock-free → no thread is blocked; a failed thread just retries.
 *  • LongAdder → counter split into many cells; threads update different
 *                cells → less fighting; sum() adds them up.
 *
 *  ── KEY METHODS ─────────────────────────────────────────────
 *  • get() / set(v)
 *  • incrementAndGet()  → ++x      getAndIncrement() → x++
 *  • addAndGet(n)
 *  • compareAndSet(expected, new)
 *  • updateAndGet(fn) / accumulateAndGet(x, fn) → CAS loop for you
 *
 *  ── KEY POINTS ──────────────────────────────────────────────
 *  • AtomicExample → same race as Synchronization.java, fixed with no lock.
 *  • CasDemo       → see CAS succeed then fail.
 *  • LongAdderDemo → best for hot counters (metrics, hit counts).
 *  • Atomic fields are volatile inside → visibility included.
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ Atomic for ONE variable only. Updating TWO atomics together is
 *    NOT atomic → use a lock.
 *  ⚠ if (a.get() == 0) a.set(1);  → race (check-then-act).
 *    Use a.compareAndSet(0, 1).
 *  ⚠ ABA problem: value A → B → A; CAS thinks nothing changed.
 *    Fix: AtomicStampedReference (adds a version number).
 *  ⚠ Heavy contention → many CAS retries → CPU spin. LongAdder helps.
 *  ⚠ LongAdder.sum() is not an exact snapshot while updates happen;
 *    no compareAndSet on it.
 *  ⚠ Function in updateAndGet may run MANY times → keep it side-effect free.
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. How does AtomicInteger work internally?
 *      → volatile value + CAS in a retry loop.
 *  Q2. What is CAS? Pros/cons vs lock?
 *      → Lock-free, no blocking/deadlock; but spins under high contention.
 *  Q3. What is the ABA problem? Fix?  → AtomicStampedReference.
 *  Q4. AtomicLong vs LongAdder?
 *      → LongAdder faster for many writers; AtomicLong for exact reads/CAS.
 *  Q5. incrementAndGet vs getAndIncrement?  → returns new vs old value.
 * ==========================================================================
 */
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.LongAdder;

public class AtomicExample { // fixes Synchronization.java race WITHOUT locks
    public static void main(String[] args) throws InterruptedException {
        AtomicInteger count = new AtomicInteger(0);

        Runnable task = () -> { for (int i = 0; i < 10_000; i++) count.incrementAndGet(); };
        Thread a = new Thread(task), b = new Thread(task);
        a.start(); b.start();
        a.join();  b.join();

        System.out.println("AtomicInteger → " + count.get()); // always 20000
    }
}

class CasDemo { // Compare-And-Swap: "set to NEW only if it is still EXPECTED"
    public static void main(String[] args) {
        AtomicInteger value = new AtomicInteger(5);

        boolean ok1 = value.compareAndSet(5, 10);  // 5 == 5  → set 10
        boolean ok2 = value.compareAndSet(5, 20);  // 10 != 5 → fail
        System.out.println(ok1 + " " + ok2 + " → value = " + value.get()); // true false → 10

        // updateAndGet = CAS loop done for you
        System.out.println("doubled = " + value.updateAndGet(v -> v * 2)); // 20

        AtomicReference<String> config = new AtomicReference<>("v1");
        config.compareAndSet("v1", "v2");
        System.out.println("config = " + config.get()); // v2
    }
}

class LongAdderDemo { // faster than AtomicLong when MANY threads update often
    public static void main(String[] args) throws InterruptedException {
        LongAdder hits = new LongAdder();
        Thread[] threads = new Thread[4];
        for (int t = 0; t < threads.length; t++) {
            threads[t] = new Thread(() -> { for (int i = 0; i < 100_000; i++) hits.increment(); });
            threads[t].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("LongAdder sum = " + hits.sum()); // 400000
    }
}
