/*  📘 NOTES
 * ==========================================================================
 *  01 · THREAD BASICS & LIFECYCLE  (extends Thread)
 *  Index → INDEX.md   |   Next → ExtendVsImpl.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • Process        → a running program with its OWN memory.
 *  • Thread         → smallest unit of execution inside a process.
 *                     Threads SHARE heap memory, each has its OWN stack.
 *  • Multithreading → many threads running concurrently in one process.
 *  • Concurrency    → tasks take turns / interleave (possible on 1 core).
 *  • Parallelism    → tasks run at the exact same time (needs multi-core).
 *  • main thread    → thread the JVM creates to run main().
 *  • Thread Scheduler → part of JVM/OS that decides which thread runs when.
 *
 *  ── THREAD STATES (Thread.State) ────────────────────────────
 *    NEW ──start()──► RUNNABLE ──► TERMINATED
 *                        ▲ │
 *                        │ ▼
 *           BLOCKED / WAITING / TIMED_WAITING
 *  • NEW           → object created, start() not called yet
 *  • RUNNABLE      → running OR ready to run (Java has no "RUNNING" state)
 *  • BLOCKED       → waiting to get a synchronized (monitor) lock
 *  • WAITING       → wait(), join() with no timeout
 *  • TIMED_WAITING → sleep(ms), wait(ms), join(ms)
 *  • TERMINATED    → run() finished (normally or via exception)
 *
 *  ── KEY POINTS ──────────────────────────────────────────────
 *  • run()   → the TASK (what the thread does). Override it.
 *  • start() → creates a NEW thread, which then calls run().
 *  • Order of output between threads is NOT guaranteed.
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ Calling t1.run() directly → NO new thread, runs on main thread.
 *  ⚠ Calling start() twice → IllegalThreadStateException.
 *  ⚠ A TERMINATED thread can't be restarted → create a new object.
 *  ⚠ sleep() is STATIC → t1.sleep() still sleeps the CURRENT thread.
 *  ⚠ sleep() does NOT release locks the thread holds.
 *  ⚠ Exception inside run() kills only that thread, not main/others.
 *  ⚠ In this demo: 1st print = NEW, 2nd = RUNNABLE (just started),
 *    3rd = RUNNABLE (main is checking itself, so it is running).
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. start() vs run()?
 *      → start() creates a new thread; run() is just a normal method call.
 *  Q2. Can you start a thread twice?
 *      → No. IllegalThreadStateException.
 *  Q3. Name all thread states.
 *      → NEW, RUNNABLE, BLOCKED, WAITING, TIMED_WAITING, TERMINATED.
 *  Q4. BLOCKED vs WAITING?
 *      → BLOCKED = waiting for a lock.
 *        WAITING = waiting for another thread's action (notify / finish).
 *  Q5. Process vs Thread?
 *      → Process = own memory, heavy. Thread = shares memory, lightweight.
 *  Q6. Can we override start()?
 *      → Yes, but if super.start() isn't called, no new thread is created.
 * ==========================================================================
 */
public class MyThread extends Thread{

    @Override
    public void run() {
//        super.run();
        System.out.println("Running");
        try {
            MyThread.sleep(2000);
            System.out.println("HOLD");
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) throws InterruptedException{
        MyThread t1 = new MyThread();
        System.out.println(t1.getState());
        t1.start();
        System.out.println(t1.getState());
        Thread.sleep(100);
        System.out.println(Thread.currentThread().getState());
    }

}
