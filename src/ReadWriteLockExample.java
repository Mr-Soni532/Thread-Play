/*  📘 NOTES
 * ==========================================================================
 *  09 · ReadWriteLock
 *  Index → INDEX.md   |   Prev → ReentrantExample.java   |   Next → ThreadPoolExample.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • ReadWriteLock → a PAIR of locks: read lock + write lock.
 *  • Read lock     → SHARED: many readers at once (if no writer).
 *  • Write lock    → EXCLUSIVE: one writer, no readers.
 *  • ReentrantReadWriteLock → standard implementation.
 *
 *  ── KEY POINTS ──────────────────────────────────────────────
 *  • Best when reads >> writes (caches, config, lookup tables).
 *
 *         |        | Read | Write |
 *         |--------|------|-------|
 *         | Read   |  ✅  |  ❌   |
 *         | Write  |  ❌  |  ❌   |
 *
 *  • Here: while writer sleeps 1s inside writeLock, both readers wait.
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ UPGRADE not allowed: holding read lock then calling writeLock.lock()
 *    → waits forever (deadlock with itself).
 *  ⚠ DOWNGRADE allowed: take readLock before releasing writeLock.
 *  ⚠ Writer starvation: constant readers may keep a writer waiting
 *    (unfair mode). Use new ReentrantReadWriteLock(true) if needed.
 *  ⚠ Thread.sleep() while holding the write lock blocks all readers —
 *    fine for a demo, bad in real code.
 *  ⚠ For tiny critical sections, a plain lock can be FASTER (RW has overhead).
 *  ⚠ Returning a mutable object from readCount()-style methods leaks
 *    it outside the lock — return copies / immutable values.
 *  ⚠ StampedLock (Java 8) → optimistic reads, faster, but NOT reentrant.
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. When use ReadWriteLock over ReentrantLock?
 *      → Many reads, few writes.
 *  Q2. Can 2 threads hold the read lock together? Read + write together?
 *      → Yes. No.
 *  Q3. Lock upgrade vs downgrade?
 *      → Upgrade (read→write) not supported → deadlock.
 *        Downgrade (write→read) supported.
 *  Q4. What is StampedLock?
 *      → Faster RW lock with optimistic reading; not reentrant.
 * ==========================================================================
 */
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class ReadWriteLockExample {
    Integer count = 0;
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private final Lock readLock =  lock.readLock();
    private final Lock writeLock =  lock.writeLock();

    void increment() {
        writeLock.lock();
        try{
            System.out.println(Thread.currentThread().getName() + " incrementing...");
            count++;
            Thread.sleep(1000);
            System.out.println(Thread.currentThread().getName() + " increment done");
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            writeLock.unlock();
        }
    }

    Integer readCount() {
        readLock.lock();
        try{
            return count;
        } finally {
            readLock.unlock();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        ReadWriteLockExample counter = new ReadWriteLockExample();

        Runnable readTask = new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < 10 ; i++) {
                    System.out.println(Thread.currentThread().getName() + " read: " + counter.readCount());
                }
            }
        };

        Runnable writeTask = new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < 10; i++) {
                    counter.increment();
                    System.out.println(Thread.currentThread().getName() + " incremented");
                }
            }
        };

        Thread readThread1 = new Thread(readTask, "readThread1");
        Thread readThread2 = new Thread(readTask, "readThread2");
        Thread writerThread = new Thread(writeTask, "writerThread");

        writerThread.start();
        readThread1.start();
        readThread2.start();

        writerThread.join();
        readThread1.join();
        readThread2.join();
    }
}
