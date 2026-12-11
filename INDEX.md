# 🧵 Thread Play — Java Multithreading Notes (Index)

Start here. Each file in `src/` has a **📘 NOTES** block at the top:
**Definitions → Key Points → Edge Cases ⚠ → Interview Questions**.
Read the notes, then run the `main()` and watch the output.

---

## 🗺️ Learning Path (read in order)

| # | File | Topic | You'll learn |
|---|------|-------|--------------|
| **Part 1 — Basics** ||||
| 01 | [MyThread.java](src/MyThread.java) | Thread basics & lifecycle | `start()` vs `run()`, 6 thread states |
| 02 | [ExtendVsImpl.java](src/ExtendVsImpl.java) | `Thread` vs `Runnable` | Why Runnable is preferred, Callable |
| 03 | [LambdaExpression.java](src/LambdaExpression.java) | Threads with lambdas | Functional interface, effectively final |
| 04 | [ThreadMethods.java](src/ThreadMethods.java) | Thread methods | sleep, join, yield, priority, daemon, interrupt |
| **Part 2 — Thread Safety** ||||
| 05 | [Synchronization.java](src/Synchronization.java) | Race condition & `synchronized` | Why `count++` breaks, intrinsic locks |
| 06 | [ThreadCommunication.java](src/ThreadCommunication.java) | `wait` / `notify` | Producer–Consumer, spurious wakeups |
| 07 | [DeadlockExample.java](src/DeadlockExample.java) | Deadlock | 4 conditions, lock ordering, detection |
| **Part 3 — Explicit Locks** ||||
| 08 | [ReentrantExample.java](src/ReentrantExample.java) | `ReentrantLock` | Reentrancy, `tryLock`, fairness |
| 09 | [ReadWriteLockExample.java](src/ReadWriteLockExample.java) | `ReadWriteLock` | Shared reads, exclusive writes |
| **Part 4 — Executors** ||||
| 10 | [ThreadPoolExample.java](src/ThreadPoolExample.java) | Thread pools & `Future` | Pool params, task flow, rejection |
| **Part 5 — Synchronizers** ||||
| 11 | [CountDownLatchExample.java](src/CountDownLatchExample.java) | `CountDownLatch` | Wait for N events (one-time) |
| 12 | [CyclicBarrierExample.java](src/CyclicBarrierExample.java) | `CyclicBarrier` | Threads wait for each other (reusable) |
| 13 | [SemaphoreExample.java](src/SemaphoreExample.java) | `Semaphore` | Limit concurrent access with permits |
| **Part 6 — Advanced** ||||
| 14 | [ThreadLocalDemo.java](src/ThreadLocalDemo.java) | `ThreadLocal` | Per-thread copies, leak risk in pools |
| 15 | [ForkJoinDemo.java](src/ForkJoinDemo.java) | Fork/Join | Divide & conquer, work-stealing |
| 16 | [CompletableFutureExample.java](src/CompletableFutureExample.java) | `CompletableFuture` | Async chaining, combine, errors |
| **Part 7 — Memory, Lock-free & Modern** ||||
| 17 | [VolatileExample.java](src/VolatileExample.java) | `volatile` & Java Memory Model | Visibility, happens-before |
| 18 | [AtomicExample.java](src/AtomicExample.java) | Atomic classes & CAS | Lock-free counters, ABA, LongAdder |
| 19 | [ConcurrentCollectionsExample.java](src/ConcurrentCollectionsExample.java) | Concurrent collections | ConcurrentHashMap, CopyOnWrite, BlockingQueue |
| 20 | [ConditionExample.java](src/ConditionExample.java) | `Lock` + `Condition` | `await`/`signal`, bounded buffer |
| 21 | [VirtualThreadExample.java](src/VirtualThreadExample.java) | Virtual threads (Java 21) | Carrier threads, pinning |
| **Extra** ||||
| — | [mjee.java](src/mjee.java) | Streams (not threading) | Char frequency with `groupingBy` |

---

## 🧭 Big Picture

```
Create threads ──► Make them safe ──► Coordinate them ──► Manage them at scale
 (01–04)            (05, 07–09)         (06, 11–13)          (10, 14–16)
                    (17–19)             (19, 20)             (21)
```

---

## 🧰 Which tool do I need?

| Problem | Use |
|---------|-----|
| Run a task in background | `Runnable` + `ExecutorService` |
| Need a result back | `Callable` + `Future` / `CompletableFuture` |
| Protect shared data | `synchronized`, `ReentrantLock`, `AtomicInteger` |
| Many reads, few writes | `ReadWriteLock` |
| Don't wait forever for a lock | `tryLock(timeout)` |
| One thread hands data to another | `BlockingQueue` (or `wait/notify`, `Condition`) |
| Stop flag / status read by many threads | `volatile` |
| Shared map / list | `ConcurrentHashMap`, `CopyOnWriteArrayList` |
| Thousands of blocking IO tasks | Virtual threads (Java 21) |
| Wait until N tasks finish | `CountDownLatch` / `allOf()` |
| Threads move in phases together | `CyclicBarrier` |
| Max N threads at once | `Semaphore` |
| Each thread needs its own copy | `ThreadLocal` |
| Split big CPU work recursively | `ForkJoinPool` |
| Chain async calls without blocking | `CompletableFuture` |

---

## ⚖️ Quick Comparisons (most asked)

| A | B | Difference |
|---|---|-----------|
| `start()` | `run()` | New thread vs normal method call |
| `sleep()` | `wait()` | Keeps lock vs releases lock |
| `synchronized` | `ReentrantLock` | Auto vs manual unlock; Lock has tryLock/fairness |
| `volatile` | `synchronized` | Visibility only vs visibility + atomicity |
| `notify()` | `notifyAll()` | Wake one vs wake all |
| `execute()` | `submit()` | No result vs returns `Future` |
| `shutdown()` | `shutdownNow()` | Finish queued vs interrupt all |
| `CountDownLatch` | `CyclicBarrier` | One-time, events vs reusable, threads |
| `Semaphore` | `Lock` | N permits, no owner vs 1 owner |
| `wait/notify` | `Condition` | 1 wait-set vs many per lock |
| `AtomicLong` | `LongAdder` | Exact CAS vs faster under contention |
| `HashMap` | `ConcurrentHashMap` | Unsafe vs thread-safe, no nulls |
| Platform thread | Virtual thread | OS thread, heavy vs JVM-managed, cheap |
| `thenApply` | `thenCompose` | map vs flatMap |
| `get()` | `join()` | Checked vs unchecked exception |

---

## ⚠️ Bugs flagged inside your code

| File | Issue |
|------|-------|
| ReentrantExample.java | `BankAccount.withdraw()` never unlocks when balance is insufficient |
| SemaphoreExample.java | `release()` runs even if `acquire()` was interrupted → extra permits |
| CompletableFutureExample.java | Custom pools never shut down → JVM doesn't exit |
| LambdaExpression.java | Threads created but never `start()`ed |

---

## 📌 Next steps (beyond these notes)

- **ScheduledExecutorService** → run tasks after a delay / at fixed rate.
- **Phaser & Exchanger** → advanced synchronizers.
- **StampedLock** → optimistic reads.
- **Structured concurrency & ScopedValue** → newer Java (21+ preview APIs).

---

## 🎯 Top Interview Questions (revise before interview)

1. Process vs thread? → *01*
2. `start()` vs `run()`? → *01*
3. Runnable vs Callable? → *02*
4. How to stop a thread safely? → *04*
5. What is a race condition? Is `count++` atomic? → *05*
6. Why `wait()` inside `while` and `synchronized`? → *06*
7. What is deadlock and how to prevent it? → *07*
8. `synchronized` vs `ReentrantLock`? → *08*
9. Explain `ThreadPoolExecutor` parameters & task flow. → *10*
10. `thenApply` vs `thenCompose`? → *16*
11. `volatile` vs `synchronized` / is volatile enough for a counter? → *17*
12. How does `AtomicInteger` / CAS work? → *18*
13. `HashMap` vs `ConcurrentHashMap`? → *19*
14. Virtual vs platform threads? → *21*
