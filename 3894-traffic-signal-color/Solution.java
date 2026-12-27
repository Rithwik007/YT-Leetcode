import java.util.*;

/**
 * LeetCode 3894. Traffic Signal Color (Easy)
 * timer == 0 -> "Green", timer == 30 -> "Orange", 30 < timer <= 90 -> "Red", else "Invalid".
 *
 * Key idea: it is pure boundary logic. The traps are the edges: 30 is Orange (not Red,
 * because the Red range is STRICTLY greater than 30), 90 is still Red, 91 is Invalid,
 * and every value from 1 to 29 is Invalid.
 */
public class Solution {

    /**
     * Brute force: write out the Red range as a list of every allowed value (31..90)
     * and scan it one by one to see if timer is inside.
     *
     * Constraint math: the Red range has 60 values, so one call does at most ~62 checks.
     * With 0 <= timer <= 1000 that passes easily. But it is the pattern that breaks at
     * scale: if the Red range were 1..10^9 and there were 10^5 queries, a scan per query
     * is 10^5 * 10^9 = 10^14 operations -> TLE (and a 10^9-entry list is ~4 GB of memory).
     * A range check is two comparisons, whatever the range size.
     */
    public static String bruteForce(int timer) {
        List<Integer> red = new ArrayList<>();
        for (int v = 31; v <= 90; v++) {
            red.add(v);
        }
        if (timer == 0) return "Green";
        if (timer == 30) return "Orange";
        for (int v : red) {
            if (v == timer) return "Red";
        }
        return "Invalid";
    }

    /**
     * Optimal: three direct comparisons, in rule order. Time O(1), space O(1).
     * timer <= 1000 fits easily in int, so no overflow concern.
     */
    public static String optimal(int timer) {
        if (timer == 0) return "Green";
        if (timer == 30) return "Orange";
        if (timer > 30 && timer <= 90) return "Red";
        return "Invalid";
    }

    private static int passed = 0;

    private static void check(String name, int timer, String expected) {
        String b = bruteForce(timer);
        String o = optimal(timer);
        if (!o.equals(expected) || !b.equals(expected)) {
            throw new AssertionError(name + ": timer=" + timer + " expected " + expected
                    + " brute=" + b + " optimal=" + o);
        }
        passed++;
        System.out.println("PASS " + name + " (timer=" + timer + ") -> " + o);
    }

    public static void main(String[] args) {
        // Official examples
        check("example 1", 60, "Red");
        check("example 2", 5, "Invalid");

        // Edge cases / boundaries
        check("minimum value", 0, "Green");
        check("just above zero", 1, "Invalid");
        check("just below 30", 29, "Invalid");
        check("exactly 30 is Orange, not Red", 30, "Orange");
        check("first Red", 31, "Red");
        check("last Red (inclusive)", 90, "Red");
        check("just above 90", 91, "Invalid");
        check("maximum value", 1000, "Invalid");
        check("duplicate call same value", 60, "Red");

        // Exhaustive sweep over the whole constraint range 0..1000
        for (int t = 0; t <= 1000; t++) {
            String b = bruteForce(t), o = optimal(t);
            if (!b.equals(o)) throw new AssertionError("sweep mismatch at " + t + ": " + b + " vs " + o);
            passed++;
        }

        // Randomized stress tests
        Random rnd = new Random(3894);
        int stress = 2000;
        for (int i = 0; i < stress; i++) {
            int t = rnd.nextInt(1001);
            String b = bruteForce(t), o = optimal(t);
            if (!b.equals(o)) throw new AssertionError("stress mismatch at " + t + ": " + b + " vs " + o);
            passed++;
        }
        System.out.println("All " + passed + " tests passed (11 named, 1001 exhaustive, " + stress + " random).");
    }
}
