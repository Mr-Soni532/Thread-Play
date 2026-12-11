/*  📘 NOTES
 * ==========================================================================
 *  05 · RACE CONDITION & synchronized
 *  Index → INDEX.md   |   Prev → ThreadMethods.java   |   Next → ThreadCommunication.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • Shared resource   → data used by multiple threads (Counter here).
 *  • Race condition    → result depends on thread timing → wrong output.
 *  • Critical section  → code touching shared data; only 1 thread at a time.
 *  • Atomic operation  → happens fully or not at all, can't be split.
 *  • Monitor / intrinsic lock → every Java object has one built-in lock.
 *  • synchronized      → keyword that takes that lock → mutual exclusion.
 *  • Visibility        → whether one thread can SEE another's latest write.
 *
 *  ── KEY POINTS ──────────────────────────────────────────────
 *  • count++ is NOT atomic. It's 3 steps:  READ → ADD 1 → WRITE.
 *    Both threads read 5 → both write 6 → one update LOST.
 *    Expected 2000, you may get 1734 (changes every run).
 *  • Fixes:
 *    1. synchronized void increment()          → method-level lock
 *    2. synchronized(this) { count++; }        → block-level (smaller = better)
 *    3. AtomicInteger.incrementAndGet()        → lock-free (CAS)
 *    4. ReentrantLock                          → see ReentrantExample.java
 *  • Instance synchronized → locks "this".
 *    static synchronized   → locks Counter.class.
 *  • synchronized gives BOTH atomicity AND visibility.
 *  • a.join(); b.join(); → main waits, so final print is after both finish.
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ Integer is immutable → count++ creates a NEW object.
 *    Never do synchronized(count) → lock object keeps changing.
 *  ⚠ getCount() without sync may read a stale value (visibility).
 *  ⚠ Two threads with DIFFERENT Counter objects → different locks → no protection.
 *  ⚠ static synchronized & instance synchronized do NOT block each other.
 *  ⚠ volatile does NOT fix count++ (gives visibility, not atomicity).
 *  ⚠ synchronized is reentrant → same thread can re-enter its own lock.
 *  ⚠ Never lock on String literals / boxed Integers → shared JVM-wide.
 *  ⚠ Small loop (e.g. 10) may "look" correct → race still exists.
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. What is a race condition? How to fix?
 *      → Unsafe concurrent access to shared data. Fix with
 *        synchronized / Lock / Atomic classes.
 *  Q2. Is count++ atomic?
 *      → No: read-modify-write = 3 steps.
 *  Q3. synchronized method vs block?
 *      → Block locks less code & can choose the lock object → faster.
 *  Q4. Which lock does a static synchronized method use?
 *      → The Class object (Counter.class).
 *  Q5. volatile vs synchronized?
 *      → volatile: visibility only. synchronized: visibility + atomicity
 *        + mutual exclusion.
 *  Q6. What is CAS (AtomicInteger)?
 *      → Compare-And-Swap: update only if value unchanged, else retry.
 *        No lock needed.
 *  Q7. Can 2 threads run 2 different synchronized methods of SAME object?
 *      → No, same lock. A non-synchronized method? Yes, freely.
 * ==========================================================================
 */
class S_Thread extends Thread {
    Counter counter;
   S_Thread(String name, Counter counter){
       super(name);
       this.counter = counter;
   }
    @Override
    public void run(){
        for (int i = 0; i < 1000; i++) {
            counter.increment();
        }
   }
}

class Counter {
    private Integer count = 0;
    void increment(){
//        System.out.println("Thread Reading:" + Thread.currentThread().getName() + " Count: " + count);
//        synchronized(this) {count++;}
        count++;  // ⚠ NOT atomic (read → +1 → write) → race condition. Fix: uncomment synchronized line above.
//        System.out.println("Thread:" + Thread.currentThread().getName() + " Count: " + count);
    }
    Integer getCount(){
        return count;
    }
}

public class Synchronization {
    public static void main(String[] args) {
        Counter counter = new Counter();
        S_Thread a = new S_Thread("a", counter);
        S_Thread b = new S_Thread("b", counter);
        a.start();
        b.start();

        try{
            a.join();
            b.join();
        } catch (Exception e) {}

        System.out.println(counter.getCount());
    }

}