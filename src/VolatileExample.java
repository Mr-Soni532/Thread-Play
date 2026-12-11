/*  📘 NOTES
 * ==========================================================================
 *  17 · volatile & JAVA MEMORY MODEL (JMM)
 *  Index → INDEX.md   |   Prev → CompletableFutureExample.java   |   Next → AtomicExample.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • CPU cache     → each core keeps its own copy of variables for speed.
 *  • Visibility problem → thread A writes, thread B still sees OLD value
 *                         from its cache / a JIT-optimised register.
 *  • volatile      → every read/write goes to MAIN memory → all threads
 *                    see the latest value. Also stops reordering around it.
 *  • Reordering    → compiler/CPU may change instruction order for speed
 *                    (safe for 1 thread, surprising for many).
 *  • Java Memory Model (JMM) → rules for WHEN one thread's writes become
 *                    visible to another.
 *  • Happens-before → if A happens-before B, B is guaranteed to see A's writes.
 *
 *  ── HAPPENS-BEFORE RULES (remember these 5) ─────────────────
 *  1. unlock / exit synchronized  →  later lock of SAME lock
 *  2. write to volatile           →  later read of SAME volatile
 *  3. t.start()                   →  everything inside t
 *  4. everything inside t         →  t.join() returns
 *  5. Within one thread           →  code order
 *
 *  ── KEY POINTS ──────────────────────────────────────────────
 *  • VolatileExample   → stop flag. Without volatile, the loop may never end.
 *  • VolatileNotAtomic → volatile int count++ STILL loses updates.
 *  • volatile = visibility + ordering.  NOT atomicity.
 *  • Perfect for: stop flags, status flags, "one writer, many readers".
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ Removing volatile may still "work" on your machine → bug is
 *    JIT/CPU dependent. Never rely on it.
 *  ⚠ count++, check-then-act (if x==null x=new) → need lock or Atomic.
 *  ⚠ volatile on a reference makes the REFERENCE visible, not the
 *    object's inner fields (volatile List → list contents not protected).
 *  ⚠ Double-checked locking singleton NEEDS volatile on the instance
 *    field, else another thread may see a half-built object.
 *  ⚠ long/double writes may be split into 2×32-bit on old JVMs;
 *    volatile makes them atomic.
 *  ⚠ volatile reads are slightly slower (no caching) — don't spray it everywhere.
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. What does volatile do?
 *      → Guarantees visibility & prevents reordering of that variable.
 *  Q2. Is volatile enough for a counter?
 *      → No. count++ is read-modify-write. Use AtomicInteger.
 *  Q3. volatile vs synchronized?
 *      → volatile: visibility only, no lock, no blocking.
 *        synchronized: visibility + atomicity + mutual exclusion.
 *  Q4. What is happens-before?
 *      → Guarantee that writes before X are visible after Y.
 *  Q5. Why volatile in double-checked locking?
 *      → Prevents another thread seeing a partially constructed object.
 *  Q6. Can volatile cause deadlock?  → No, it never locks.
 * ==========================================================================
 */
public class VolatileExample { // volatile → VISIBILITY across threads
    // Try removing "volatile" → worker may NEVER stop (it keeps reading a cached value)
    private static volatile boolean running = true;

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            long count = 0;
            while (running) { count++; }          // reads latest value every time
            System.out.println("Worker stopped. count = " + count);
        }, "worker");

        worker.start();
        Thread.sleep(1000);
        running = false;                           // visible to worker immediately
        System.out.println("Main set running = false");
        worker.join();
    }
}

class VolatileNotAtomic { // volatile does NOT make count++ safe
    private static volatile int count = 0;

    public static void main(String[] args) throws InterruptedException {
        Runnable task = () -> { for (int i = 0; i < 10_000; i++) count++; };
        Thread a = new Thread(task), b = new Thread(task);
        a.start(); b.start();
        a.join();  b.join();
        System.out.println("Expected 20000, got " + count); // usually LESS → lost updates
    }
}
