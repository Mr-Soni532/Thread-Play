/*  📘 NOTES
 * ==========================================================================
 *  19 · CONCURRENT COLLECTIONS
 *  Index → INDEX.md   |   Prev → AtomicExample.java   |   Next → ConditionExample.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • Concurrent collection → collection safe for many threads, built for
 *    speed (not one big lock).
 *  • ConcurrentHashMap     → thread-safe map; locks per bucket (bin),
 *                            reads mostly lock-free. No null keys/values.
 *  • CopyOnWriteArrayList  → every write COPIES the whole array; readers
 *                            use the old snapshot. Great for read-heavy lists.
 *  • BlockingQueue         → queue whose put() waits when FULL and take()
 *                            waits when EMPTY. Built-in producer–consumer.
 *  • Fail-fast iterator    → throws ConcurrentModificationException if
 *                            collection changes while iterating (ArrayList, HashMap).
 *  • Weakly consistent / fail-safe iterator → never throws; may or may
 *                            not show recent changes (concurrent collections).
 *
 *  ── WHICH ONE? ──────────────────────────────────────────────
 *    | Need                          | Use                        |
 *    |-------------------------------|----------------------------|
 *    | Shared map                    | ConcurrentHashMap          |
 *    | Sorted shared map             | ConcurrentSkipListMap      |
 *    | Read-heavy list (listeners)   | CopyOnWriteArrayList       |
 *    | Producer–consumer (bounded)   | ArrayBlockingQueue         |
 *    | Producer–consumer (linked)    | LinkedBlockingQueue        |
 *    | Tasks by priority             | PriorityBlockingQueue      |
 *    | Delayed tasks                 | DelayQueue                 |
 *    | Non-blocking queue            | ConcurrentLinkedQueue      |
 *
 *  ── KEY POINTS ──────────────────────────────────────────────
 *  • ConcurrentCollectionsExample → HashMap total often wrong, CHM always 20000.
 *  • CopyOnWriteDemo   → add during loop; no exception, loop sees snapshot.
 *  • BlockingQueueDemo → same as ThreadCommunication.java in ~10 lines.
 *  • Poison pill → special value telling the consumer to stop.
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ HashMap under threads → lost updates; old Java even infinite loops.
 *  ⚠ Collections.synchronizedMap(...) → ONE lock for all → slow,
 *    and you must still synchronize manually while iterating.
 *  ⚠ CHM: map.get(k) then map.put(k, v+1) → NOT atomic (check-then-act).
 *    Use merge(), compute(), putIfAbsent(), computeIfAbsent().
 *  ⚠ CHM size() is an estimate while other threads modify.
 *  ⚠ CHM doesn't allow null → put(k, null) throws NullPointerException.
 *  ⚠ CopyOnWriteArrayList with frequent writes → huge copying cost.
 *  ⚠ BlockingQueue: offer()/poll() don't block (return false/null);
 *    put()/take() block. add() throws if full.
 *  ⚠ LinkedBlockingQueue with no capacity = unbounded → memory risk.
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. HashMap vs Hashtable vs synchronizedMap vs ConcurrentHashMap?
 *      → not safe / one lock (legacy) / one lock wrapper / fine-grained & fast.
 *  Q2. Why does ConcurrentHashMap not allow null?
 *      → get() returning null would be ambiguous (absent vs null) in concurrent use.
 *  Q3. Fail-fast vs fail-safe iterator?
 *  Q4. When to use CopyOnWriteArrayList?  → many reads, rare writes.
 *  Q5. How to count words safely with CHM?  → map.merge(word, 1, Integer::sum).
 *  Q6. put/take vs offer/poll?  → blocking vs non-blocking.
 * ==========================================================================
 */
import java.util.*;
import java.util.concurrent.*;

public class ConcurrentCollectionsExample { // HashMap vs ConcurrentHashMap under 2 threads
    public static void main(String[] args) throws InterruptedException {
        Map<Integer, Integer> unsafe = new HashMap<>();
        Map<Integer, Integer> safe   = new ConcurrentHashMap<>();

        Runnable task = () -> {
            for (int i = 0; i < 10_000; i++) {
                unsafe.merge(i % 10, 1, Integer::sum);   // ⚠ race
                safe.merge(i % 10, 1, Integer::sum);     // atomic per key
            }
        };
        Thread a = new Thread(task), b = new Thread(task);
        a.start(); b.start();
        a.join();  b.join();

        int unsafeTotal = 0; for (int v : unsafe.values()) unsafeTotal += v;
        int safeTotal   = 0; for (int v : safe.values())   safeTotal   += v;
        System.out.println("HashMap total           = " + unsafeTotal + " (expected 20000)");
        System.out.println("ConcurrentHashMap total = " + safeTotal);
    }
}

class CopyOnWriteDemo { // modify while iterating → no ConcurrentModificationException
    public static void main(String[] args) {
        List<String> listeners = new CopyOnWriteArrayList<>(List.of("A", "B", "C"));
        for (String l : listeners) {           // iterates over a SNAPSHOT
            if (l.equals("B")) listeners.add("D");
            System.out.println("Notify " + l);  // prints A, B, C (not D)
        }
        System.out.println("Final list = " + listeners);

        // Same thing with ArrayList → throws ConcurrentModificationException
        // List<String> normal = new ArrayList<>(List.of("A","B","C"));
        // for (String l : normal) if (l.equals("B")) normal.add("D");
    }
}

class BlockingQueueDemo { // Producer–Consumer WITHOUT wait/notify (compare with ThreadCommunication.java)
    private static final int POISON_PILL = -1;  // special value that means "stop"

    public static void main(String[] args) {
        BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(3); // capacity 3

        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 6; i++) {
                    queue.put(i);                       // blocks if FULL
                    System.out.println("Produced " + i + " | size " + queue.size());
                }
                queue.put(POISON_PILL);
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });

        Thread consumer = new Thread(() -> {
            try {
                while (true) {
                    int item = queue.take();            // blocks if EMPTY
                    if (item == POISON_PILL) break;
                    System.out.println("   Consumed " + item);
                    Thread.sleep(300);
                }
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });

        producer.start();
        consumer.start();
    }
}
