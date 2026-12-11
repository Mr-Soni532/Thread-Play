/*  📘 NOTES
 * ==========================================================================
 *  20 · Lock + Condition  (await / signal)
 *  Index → INDEX.md   |   Prev → ConcurrentCollectionsExample.java   |   Next → VirtualThreadExample.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • Condition → a "waiting room" attached to a Lock.
 *                Create with lock.newCondition().
 *  • await()     → release lock & wait (like wait()).
 *  • signal()    → wake ONE thread in THIS condition (like notify()).
 *  • signalAll() → wake ALL in THIS condition (like notifyAll()).
 *  • Bounded buffer → fixed-size queue: producers wait when full,
 *                     consumers wait when empty.
 *
 *  ── KEY POINTS ──────────────────────────────────────────────
 *  • synchronized has ONE waiting room per object.
 *    A Lock can have MANY → notFull for producers, notEmpty for consumers.
 *  • So signal() wakes exactly the right TYPE of thread
 *    (no producer waking producer like notify() can).
 *
 *    | wait / notify             | Condition                    |
 *    |---------------------------|------------------------------|
 *    | inside synchronized       | between lock() & unlock()    |
 *    | 1 wait-set per object     | many Conditions per lock     |
 *    | wait() / notify()         | await() / signal()           |
 *    | no timeout by deadline    | awaitNanos, awaitUntil, ...  |
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ await()/signal() without holding the lock → IllegalMonitorStateException.
 *  ⚠ Still use WHILE, not if → spurious wakeups apply here too.
 *  ⚠ Don't confuse: Condition.await() vs Object.wait() — calling
 *    condition.wait() compiles but uses the WRONG monitor → exception.
 *  ⚠ Always unlock in finally, else waiting threads hang forever.
 *  ⚠ signal() before anyone awaits is lost → condition check protects you.
 *  ⚠ In real code just use ArrayBlockingQueue (built exactly like this).
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. What is a Condition? Why better than wait/notify?
 *      → Multiple wait-sets per lock → targeted wakeups.
 *  Q2. Implement a bounded buffer.  → this file.
 *  Q3. await() vs wait()?  → Condition/Lock vs Object/synchronized.
 *  Q4. signal() vs signalAll()?  → one vs all in that condition.
 * ==========================================================================
 */
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

class BoundedBuffer { // modern version of wait/notify: Lock + 2 Conditions
    private final Queue<Integer> items = new LinkedList<>();
    private final int capacity;
    private final Lock lock = new ReentrantLock();
    private final Condition notFull  = lock.newCondition(); // producers wait here
    private final Condition notEmpty = lock.newCondition(); // consumers wait here

    BoundedBuffer(int capacity) { this.capacity = capacity; }

    void put(int value) throws InterruptedException {
        lock.lock();
        try {
            while (items.size() == capacity) notFull.await();   // releases lock while waiting
            items.add(value);
            System.out.println("Put  " + value + " | size " + items.size());
            notEmpty.signal();                                  // wake ONE consumer only
        } finally {
            lock.unlock();
        }
    }

    int take() throws InterruptedException {
        lock.lock();
        try {
            while (items.isEmpty()) notEmpty.await();
            int value = items.remove();
            System.out.println("   Take " + value + " | size " + items.size());
            notFull.signal();                                   // wake ONE producer only
            return value;
        } finally {
            lock.unlock();
        }
    }
}

public class ConditionExample {
    public static void main(String[] args) {
        BoundedBuffer buffer = new BoundedBuffer(2);

        Thread producer = new Thread(() -> {
            try { for (int i = 1; i <= 6; i++) buffer.put(i); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }, "producer");

        Thread consumer = new Thread(() -> {
            try { for (int i = 1; i <= 6; i++) { buffer.take(); Thread.sleep(200); } }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }, "consumer");

        producer.start();
        consumer.start();
    }
}
