/*  📘 NOTES
 * ==========================================================================
 *  07 · DEADLOCK  (+ livelock, starvation)
 *  Index → INDEX.md   |   Prev → ThreadCommunication.java   |   Next → ReentrantExample.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • Deadlock   → 2+ threads wait for each other's locks FOREVER.
 *                 T1 holds A wants B, T2 holds B wants A.
 *  • Livelock   → threads keep reacting to each other but make no progress
 *                 (two people stepping aside in a corridor forever).
 *  • Starvation → a thread never gets CPU/lock because others always win.
 *
 *  ── 4 CONDITIONS FOR DEADLOCK (all must be true) ────────────
 *  1. Mutual exclusion → resource held by one thread only
 *  2. Hold and wait    → hold one lock while waiting for another
 *  3. No preemption    → locks can't be taken away
 *  4. Circular wait    → T1 → T2 → T1 ...
 *  Break ANY one → no deadlock.
 *
 *  ── PREVENTION ──────────────────────────────────────────────
 *  • Lock ORDERING   → every thread takes locks in the same order (A then B).
 *  • tryLock(timeout)→ give up instead of waiting forever (ReentrantLock).
 *  • Avoid nested locks / keep critical sections small.
 *  • Use higher-level tools (concurrent collections, executors).
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ Deadlock is timing-dependent → may not happen every run
 *    (sleep(100) below makes it almost certain).
 *  ⚠ Deadlocked threads are BLOCKED, CPU ~0% → app just "hangs".
 *  ⚠ Detect: jstack <pid> / thread dump shows "Found one Java-level deadlock",
 *    or ThreadMXBean.findDeadlockedThreads().
 *  ⚠ synchronized deadlocks can't be broken by interrupt().
 *  ⚠ Can happen with ONE lock too: thread waits for itself with a
 *    non-reentrant lock, or thread joins itself.
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. What is deadlock? Write code that causes it.  → see below.
 *  Q2. 4 necessary conditions?  → mutual exclusion, hold & wait,
 *      no preemption, circular wait.
 *  Q3. How to prevent?  → consistent lock order, tryLock with timeout.
 *  Q4. How to detect in production?  → thread dump (jstack, VisualVM).
 *  Q5. Deadlock vs livelock vs starvation?
 *      → stuck & idle  /  busy but no progress  /  one thread never served.
 * ==========================================================================
 */
public class DeadlockExample {
    private static final Object lockA = new Object();
    private static final Object lockB = new Object();

    public static void main(String[] args) {
        Thread t1 = new Thread(() -> {
            synchronized (lockA) {                                   // T1 takes A
                System.out.println("T1 holds A, waiting for B...");
                pause(100);
                synchronized (lockB) {                               // ...then wants B
                    System.out.println("T1 got B");
                }
            }
        }, "T1");

        Thread t2 = new Thread(() -> {
            synchronized (lockB) {                                   // T2 takes B  ⚠ opposite order
                System.out.println("T2 holds B, waiting for A...");
                pause(100);
                synchronized (lockA) {                               // ...then wants A
                    System.out.println("T2 got A");
                }
            }
        }, "T2");

        t1.start();
        t2.start();
        // Program hangs forever → DEADLOCK.
        // FIX: make T2 take lockA first, then lockB (same order as T1).
    }

    private static void pause(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
