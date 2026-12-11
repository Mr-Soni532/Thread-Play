/*  📘 NOTES
 * ==========================================================================
 *  EXTRA · JAVA STREAMS: character frequency   (NOT multithreading)
 *  Index → INDEX.md
 *
 *  ── DEFINITIONS ─────────────────────────────────────────────
 *  • str.chars()      → IntStream of char codes.
 *  • mapToObj(c -> (char) c) → convert int → Character.
 *  • groupingBy(key, downstream) → group into a Map by key.
 *  • counting()       → count items per group (Long).
 *
 *  ── EDGE CASES / GOTCHAS ────────────────────────────────────
 *  ⚠ groupingBy uses HashMap → order NOT guaranteed.
 *    Use groupingBy(c -> c, LinkedHashMap::new, counting()) to keep order.
 *  ⚠ Space ' ' is also counted. 'H' and 'h' are different.
 *  ⚠ Commented code prints e.getValue() (always 1) → should print e.getKey().
 *  ⚠ str.chars() breaks emojis (surrogate pairs) → use codePoints().
 *  ⚠ parallelStream() uses ForkJoinPool.commonPool() → link to ForkJoinDemo.
 *
 *  ── INTERVIEW QUESTIONS ─────────────────────────────────────
 *  Q1. Count frequency of each char using streams.  → this file.
 *  Q2. First non-repeating char?
 *      → LinkedHashMap grouping + filter(count == 1) + findFirst().
 *  Q3. When are parallel streams a bad idea?
 *      → small data, blocking IO, shared mutable state, order-dependent work.
 * ==========================================================================
 */
import java.util.LinkedHashMap;
import java.util.stream.Collectors;

public class mjee {
    public static void main(String[] args) {
        String str = "Hello World";
        str.chars()
                .mapToObj(c -> (char) c)
                .collect(Collectors.groupingBy(c->c, Collectors.counting()))
                .forEach((ch, count) -> System.out.println(ch + " -> " + count));

//        str.chars()
//                .mapToObj(c -> (char) c)
//                .collect(Collectors.groupingBy(c -> c, LinkedHashMap::new, Collectors.counting()))
//                .entrySet().stream()
//                .filter(e -> e.getValue() == 1)
//                .forEach(e -> System.out.println(e.getValue()));
    }


}
