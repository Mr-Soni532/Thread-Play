/*  📘 NOTES
 * ==========================================================================
 *  08 · ReentrantLock & tryLock
 *  Index → INDEX.md   |   Prev → DeadlockExample.java   |   Next → ReadWriteLockExample.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • Lock (interface) → explicit lock: lock() / unlock(). More control than synchronized.
 *  • ReentrantLock    → same thread can lock it AGAIN without blocking itself.
 *  • Hold count       → times current thread has locked it (getHoldCount()).
 *                       Must unlock the same number of times.
 *  • tryLock()        → take lock if free, else return false IMMEDIATELY.
 *  • tryLock(t, unit) → wait up to t, then give up (returns false).
 *  • Fair lock        → new ReentrantLock(true): longest waiter goes first.
 *                       Default = unfair (faster).
 *
 *  ── KEY POINTS ──────────────────────────────────────────────
 *  • Golden pattern:
 *        lock.lock();
 *        try { ...critical section... }
 *        finally { lock.unlock(); }
 *  • outerLock() → innerLock() works because lock is REENTRANT
 *    (hold count 1 → 2 → 1 → 0). A non-reentrant lock would self-deadlock.
 *  • getState() prints RUNNABLE → holding a lock ≠ waiting.
 *  • Extras over synchronized: tryLock, timeout, lockInterruptibly(),
 *    fairness, multiple Conditions, isLocked().
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ BUG in BankAccount.withdraw(): if amount > balance, the lock is taken
 *    but NEVER unlocked (unlock is only in the inner finally).
 *    Next thread waits forever / times out.
 *    FIX:  if (lock.tryLock(...)) { try { ...all logic... } finally { lock.unlock(); } }
 *  ⚠ Demo flow: T1 holds lock 3s, T2 waits only 1s → "could not acquire".
 *  ⚠ unlock() by a thread that doesn't own it → IllegalMonitorStateException.
 *  ⚠ Call lock() BEFORE try, not inside → if lock() fails, finally
 *    would unlock a lock you never got.
 *  ⚠ Empty catch (Exception e) {} hides errors → at least log it.
 *  ⚠ tryLock() with no args ignores fairness (barges in).
 *  ⚠ Unused import java.sql.Time — safe to remove.
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. synchronized vs ReentrantLock?
 *      → synchronized: automatic unlock, simple.
 *        ReentrantLock: tryLock, timeout, fairness, interruptible,
 *        multiple Conditions — but you MUST unlock manually.
 *  Q2. What does "reentrant" mean? Is synchronized reentrant?
 *      → Same thread can re-acquire a lock it holds. Yes, both are.
 *  Q3. Why unlock in finally?
 *      → So the lock is released even when an exception happens.
 *  Q4. How does tryLock help avoid deadlock?
 *      → Thread gives up instead of waiting forever.
 *  Q5. lock() vs lockInterruptibly()?
 *      → lockInterruptibly() stops waiting if the thread is interrupted.
 *  Q6. Fair vs unfair lock?
 *      → Fair = FIFO, no starvation, slower. Unfair = faster throughput.
 * ==========================================================================
 */
import java.sql.Time;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

class ReentrantLockExample {
   private final  Lock lock = new ReentrantLock();

   public void outerLock(){
      lock.lock();
      try{
         System.out.println("Outer Lock");
         innerLock();
      } finally {
         System.out.println(Thread.currentThread().getState());
         lock.unlock();
         System.out.println("Outer Unlocked");
      }
   }
   public void innerLock(){
      lock.lock();
      try{
         System.out.println("Inner Lock");
      } finally {
         System.out.println(Thread.currentThread().getState());
         lock.unlock();
         System.out.println("Inner Unlocked");
      }
   }

   public static void main(String[] args) {
      ReentrantLockExample example = new ReentrantLockExample();
      example.outerLock();
   }
}

class BankAccount {
   private Integer balance = 100;
   Lock lock = new ReentrantLock();
   void withdraw(Integer amount){
      System.out.println(Thread.currentThread().getName() + " attempting to withdraw " + amount);
      try{
         if(lock.tryLock(1000, TimeUnit.MILLISECONDS)){
            if(amount <= balance) {
               System.out.println(Thread.currentThread().getName() + " proceeding with withdrawal");
               try {
                  Thread.sleep(3000);
                  balance -= amount;
                  System.out.println(Thread.currentThread().getName() + " completed withdrawal. Remaining balance is " + balance);
               } catch (InterruptedException ignored){}
               finally {
                  lock.unlock();
               }
            } else {
               System.out.println(Thread.currentThread().getName() + " insufficient balance");
               // ⚠ BUG: lock is never unlocked on this path → see EDGE CASES in header
            }
         } else {
            System.out.println(Thread.currentThread().getName() + " could not acquire the lock, will try again later");
         }
      } catch (Exception e){

      }
   }
}

class BankOperation {

   public static void main(String[] args) {
      BankAccount sbi = new BankAccount();
      Runnable task = new Runnable() {
         @Override
         public void run() {
            sbi.withdraw(40);
         }
      };
      Thread t1 = new Thread(task, "T1");
      Thread t2 = new Thread(task, "T2");
      t1.start();t2.start();
   }
}
