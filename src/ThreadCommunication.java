/*  📘 NOTES
 * ==========================================================================
 *  06 · INTER-THREAD COMMUNICATION: wait / notify  (Producer–Consumer)
 *  Index → INDEX.md   |   Prev → Synchronization.java   |   Next → DeadlockExample.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • wait()      → RELEASE the lock and sleep until notified. (WAITING)
 *  • notify()    → wake ONE waiting thread on this object (any one).
 *  • notifyAll() → wake ALL waiting threads; they compete for the lock.
 *  • Producer–Consumer → one thread makes data, another uses it,
 *                        via a shared buffer.
 *  • Spurious wakeup  → thread wakes from wait() WITHOUT notify (rare, allowed).
 *  • Guarded block    → while (!condition) wait();
 *
 *  ── KEY POINTS ──────────────────────────────────────────────
 *  • wait/notify/notifyAll are in Object (every object is a lock),
 *    not in Thread.
 *  • Must be called inside synchronized on the SAME object
 *    → else IllegalMonitorStateException.
 *  • Always wait in a WHILE loop, never IF → re-check condition after waking.
 *  • notify() doesn't free the lock right away → freed when the
 *    synchronized method/block ends.
 *  • Here: hasData = buffer of size 1.
 *    Producer waits while FULL, Consumer waits while EMPTY.
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ Many producers + many consumers → use notifyAll().
 *    notify() may wake the wrong side (producer wakes producer) → all wait → stuck.
 *  ⚠ Lost notification: notify() before the other thread waits does nothing
 *    (not remembered). The flag + while loop protects us.
 *  ⚠ consume() catches Exception → better catch InterruptedException only.
 *  ⚠ After restoring interrupt, loop continues → in real code, exit/return.
 *  ⚠ Modern way: BlockingQueue.put()/take() does all this for you.
 *    Or Lock + Condition (await / signal).
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. Why are wait/notify in Object, not Thread?
 *      → Threads wait on a LOCK, and any object can be a lock.
 *  Q2. Why must wait() be called inside synchronized?
 *      → To check-condition-then-wait safely (no lost wakeup). JVM enforces it.
 *  Q3. Why while instead of if around wait()?
 *      → Spurious wakeups / condition may change before thread gets the lock.
 *  Q4. notify() vs notifyAll()?
 *      → One random thread vs all threads. notifyAll is safer.
 *  Q5. Does wait() release the lock? Does sleep()?
 *      → wait: YES. sleep: NO.
 *  Q6. Producer-consumer without wait/notify?
 *      → BlockingQueue (ArrayBlockingQueue / LinkedBlockingQueue).
 * ==========================================================================
 */
class SharedResources {
    private int data;
    private boolean hasData;

    public synchronized void produce(int value){
        while(hasData){
            try{
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        data = value;
        hasData = true;
        System.out.println("Produced Value " + value);
        notify();
    }

    public synchronized void consume(){
        while(!hasData){
            try{
                wait();
            } catch (Exception e) {
                Thread.currentThread().interrupt();
            }
        }
        hasData = false;
        notify();
        System.out.println("Consumed: " + data);
    }
}

class Producer implements Runnable {
    private SharedResources resource;

    public Producer(SharedResources sharedResources){
        this.resource = sharedResources;
    }

    @Override
    public void run() {
        for (int i = 0; i < 10; i++) {
            resource.produce(i);
        }
    }
}

class Consumer implements Runnable {
    private SharedResources resource;

    public Consumer(SharedResources sharedResources){
        this.resource = sharedResources;
    }

    @Override
    public void run() {
        for (int i = 0; i < 10; i++) {
            resource.consume();
        };
    }
}

public class ThreadCommunication {
    public static void main(String[] args) {
        SharedResources resource = new SharedResources();
        Thread producerThread = new Thread(new Producer(resource));
        Thread consumerThread = new Thread(new Consumer(resource));

        producerThread.start();
        consumerThread.start();
    }
}
