/*  📘 NOTES
 * ==========================================================================
 *  03 · CREATING THREADS WITH LAMBDA
 *  Index → INDEX.md   |   Prev → ExtendVsImpl.java   |   Next → ThreadMethods.java
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • Functional interface → interface with exactly ONE abstract method.
 *    e.g. Runnable, Callable, Comparator, Supplier, Function.
 *  • Lambda → short way to implement a functional interface:
 *             (params) -> body
 *  • @FunctionalInterface → optional; compiler errors if >1 abstract method.
 *
 *  ── 3 WAYS TO CREATE A TASK ─────────────────────────────────
 *  1. Class:      class Task implements Runnable { public void run(){...} }
 *  2. Anonymous:  new Runnable() { public void run(){...} }
 *  3. Lambda:     () -> System.out.println("Hi")      ← shortest
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ Neither thread in this file is started → NOTHING prints.
 *    Add newThread.start(); lambdaThread.start();
 *  ⚠ Lambdas can only use local variables that are "effectively final"
 *    → that's why loops do: int taskId = i;  then use taskId inside.
 *  ⚠ "this" inside a lambda = enclosing class (in anonymous class = itself).
 *  ⚠ Runnable lambda can't throw checked exceptions → catch inside.
 *  ⚠ () -> { return x; } is a Callable, () -> doWork() may be either;
 *    submit() picks based on shape.
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. What is a functional interface? Examples?
 *      → 1 abstract method. Runnable, Callable, Comparator, Predicate.
 *  Q2. Why must captured variables be effectively final?
 *      → Lambda may run later / on another thread; Java copies the value,
 *        so changing it later would be confusing & unsafe.
 *  Q3. Lambda vs anonymous class?
 *      → Lambda: shorter, no own "this", only for functional interfaces.
 *        Anonymous class: can have fields/state, multiple methods.
 *  Q4. Can a default method exist in a functional interface?
 *      → Yes. Only ABSTRACT methods are counted.
 * ==========================================================================
 */
public class LambdaExpression {
    public static void main(String[] args) {
        Runnable runnable = () -> System.out.println("HEllo");
        Thread newThread = new Thread(runnable);

        // or
        // () -> System.out.println("Hello") - lambda expression, works with functional interface ( interface with only single abstract method )
        Thread lambdaThread = new Thread(() -> System.out.println("Hello"));
    }
}
