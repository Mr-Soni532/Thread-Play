/*  📘 NOTES
 * ==========================================================================
 *  04 · THREAD METHODS: sleep · join · yield · priority · daemon · interrupt
 *  Index → INDEX.md   |   Prev → LambdaExpression.java   |   Next → Synchronization.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • sleep(ms)     → pause CURRENT thread. Keeps locks. State: TIMED_WAITING.
 *  • join()        → caller waits until that thread finishes.
 *  • yield()       → hint: "I can pause, let others run". May be ignored.
 *  • setPriority() → 1 (MIN) .. 5 (NORM, default) .. 10 (MAX). Only a hint.
 *  • User thread   → JVM waits for ALL user threads before exiting.
 *  • Daemon thread → background helper; JVM exits without waiting for it
 *                    (e.g. Garbage Collector).
 *  • interrupt()   → politely ASKS a thread to stop (sets a flag).
 *                    Thread must check the flag itself. Not forced.
 *  • isInterrupted()      → reads the flag (does NOT clear it).
 *  • Thread.interrupted() → static; reads AND CLEARS the flag.
 *
 *  ── KEY POINTS ──────────────────────────────────────────────
 *  • Interrupting a thread that is in sleep()/wait()/join()
 *    → it throws InterruptedException AND the flag is CLEARED.
 *  • Correct pattern:
 *      catch (InterruptedException e) {
 *          Thread.currentThread().interrupt();  // restore flag
 *          return;                              // stop work
 *      }
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ Commented run(): catch only prints → flag cleared → loop runs
 *    FOREVER. Classic bug.
 *  ⚠ setDaemon(true) must be called BEFORE start()
 *    → otherwise IllegalThreadStateException.
 *  ⚠ Here "a" is daemon → when main ends, JVM kills it mid-work.
 *    finally blocks in daemon threads may NOT run.
 *  ⚠ New threads inherit daemon status & priority from the parent.
 *  ⚠ Priority is OS-dependent → never rely on it for correctness.
 *  ⚠ stop(), suspend(), resume() are deprecated (unsafe, can corrupt
 *    data / deadlock). Use interrupt or a volatile boolean flag.
 *  ⚠ join() on a thread that was never started returns immediately.
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. sleep() vs wait()?
 *      → sleep: Thread's static method, KEEPS lock, no sync needed.
 *        wait : Object's method, RELEASES lock, must be in synchronized,
 *               woken by notify().
 *  Q2. How do you stop a thread safely?
 *      → interrupt() + check isInterrupted(), or a volatile boolean flag.
 *  Q3. isInterrupted() vs Thread.interrupted()?
 *      → first only reads; second reads + clears.
 *  Q4. What is a daemon thread? Example?
 *      → Background thread JVM doesn't wait for. e.g. GC.
 *  Q5. What does t.join() do?
 *      → Current thread waits until t is TERMINATED.
 *  Q6. Does yield() or setPriority() guarantee anything?
 *      → No, both are only hints to the scheduler.
 *  Q7. What happens when you interrupt a sleeping thread?
 *      → InterruptedException is thrown, flag is reset to false.
 * ==========================================================================
 */

class Method extends Thread{
    public Method(String name){
        super(name);
    }
//    @Override
//    public void run() {
//        for (int i = 0; ; i++) {
//            try {
//                Thread.sleep(100);
//            } catch (InterruptedException e) {
//                System.out.println("Thread Interrupted");
//            }
//            System.out.println(Thread.currentThread().getName() + " running" + "- count " + i);
//            Thread.yield();
//        }
//    }

    @Override
    public void run() {
        int i = 0;
        while (!Thread.currentThread().isInterrupted()) {

            System.out.println(Thread.currentThread().getName() + " running - count " + i++);
        }
    }
}

public class ThreadMethods{

    public static void main(String[] args) throws InterruptedException {
//        Method a = new Method("a");
//        a.setPriority(Thread.MAX_PRIORITY);
//        Method b = new Method("b");
//        b.setPriority(Thread.NORM_PRIORITY);
//        Method c = new Method("c");
//        c.setPriority(Thread.NORM_PRIORITY);
//        a.start();
//        b.start();
//        c.start();
        Method a = new Method("a");
        a.setDaemon(true);
        a.start();
//        Thread.sleep(1000);
        a.interrupt();
//        Thread.sleep(1000);
        System.out.println("MAIN ENDED");
    }
}
