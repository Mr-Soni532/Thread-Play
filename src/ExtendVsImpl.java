/*  📘 NOTES
 * ==========================================================================
 *  02 · extends Thread  vs  implements Runnable
 *  Index → INDEX.md   |   Prev → MyThread.java   |   Next → LambdaExpression.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • Runnable → interface with ONE method: void run(). Represents a TASK.
 *  • Thread   → class that represents the WORKER which executes a task.
 *  • Callable<V> → like Runnable but returns a value & can throw
 *                  checked exceptions (used with thread pools).
 *
 *  ── KEY POINTS ──────────────────────────────────────────────
 *  • Runnable way:  new Thread(runnable).start();
 *  • Java allows only ONE parent class → class A already extends B,
 *    so it CAN'T extend Thread → it implements Runnable instead.
 *  • Runnable separates WHAT (task) from WHO runs it (thread)
 *    → same task can run on a Thread, a thread pool, etc.
 *  • Thread class itself implements Runnable.
 *
 *    | extends Thread            | implements Runnable          |
 *    |---------------------------|------------------------------|
 * 
 *    | uses up your 1 superclass | can still extend another     |
 *    | task + thread mixed       | task separate from thread    |
 *    | can't pass to pools       | works with ExecutorService   |
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ A Runnable object is NOT a thread → a.run() runs on main thread.
 *  ⚠ new Thread(a) without start() stays in NEW state forever.
 *  ⚠ Same Runnable given to 2 Threads → both share its fields (shared state!).
 *  ⚠ run() can't return a value or throw checked exceptions → use Callable.
 *  ⚠ Default thread names: "main", "Thread-0", "Thread-1", ...
 *  ⚠ ExtendVsImpl extends Thread here but never uses it — not needed.
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. Which is better: extends Thread or implements Runnable?
 *      → Runnable: keeps inheritance free, cleaner design, pool-friendly.
 *  Q2. Runnable vs Callable?
 *      → Runnable.run(): no return, no checked exception.
 *        Callable.call(): returns V, can throw Exception, gives a Future.
 *  Q3. What happens if you call run() on a Runnable directly?
 *      → Runs synchronously on the current thread. No new thread.
 *  Q4. Does Thread implement Runnable?
 *      → Yes.
 * ==========================================================================
 */
class B {}
class A extends B implements Runnable {
    @Override
    public void run() {
        System.out.println("A Thread");
    }
}

public class ExtendVsImpl extends Thread{
    public static void main(String[] args) throws InterruptedException {
        System.out.println(Thread.currentThread().getState());
        System.out.println(Thread.currentThread().getName());
        A a = new A();
//        Thread newThread = new Thread(a);
//        System.out.println(newThread.getState());
//        System.out.println(newThread.getName());
//        newThread.start();
        System.out.println();
//        Thread.sleep(200);
//        a.run();
    }
}
