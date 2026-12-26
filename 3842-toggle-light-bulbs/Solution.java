import java.util.*;

/**
 * LeetCode 3842. Toggle Light Bulbs (Easy)
 * 100 bulbs, all off. For each bulbs[i], flip bulb number bulbs[i]. Return the bulbs that are on, ascending.
 *
 * Key idea: a bulb ends ON  <=>  it was toggled an ODD number of times.
 */
public class Solution {

    /**
     * Brute force: keep a List of bulbs that are on. For every value, search the list
     * (contains = linear scan); if found remove it (another linear scan + shift), else add it.
     * Sort at the end.
     *
     * Constraint math: each step scans up to min(n, 100) items -> O(n * k) + sort O(k log k).
     * With n <= 100 that is ~10^4 operations, so it passes here. But it is the pattern that
     * breaks at scale: if n were 10^5 and labels up to 10^5, the list can hold 10^5 bulbs,
     * so 10^5 steps * 10^5 scan = 10^10 operations, roughly 100 s at ~10^8 ops/s -> TLE.
     */
    public static List<Integer> bruteForce(int[] bulbs) {
        List<Integer> on = new ArrayList<>();
        for (int b : bulbs) {
            Integer key = b;
            if (on.contains(key)) {
                on.remove(key); // remove(Object), not remove(index)
            } else {
                on.add(key);
            }
        }
        Collections.sort(on);
        return on;
    }

    /**
     * Optimal: a boolean[101] switch board. Flip on[b] for every value (O(1) each),
     * then sweep 1..100 once, which returns the answer already sorted.
     * Time O(n + 100), space O(100). Values are tiny, no overflow possible.
     */
    public static List<Integer> optimal(int[] bulbs) {
        boolean[] on = new boolean[101];
        for (int b : bulbs) {
            on[b] = !on[b];
        }
        List<Integer> result = new ArrayList<>();
        for (int label = 1; label <= 100; label++) {
            if (on[label]) {
                result.add(label);
            }
        }
        return result;
    }

    private static int passed = 0;

    private static void check(String name, int[] input, List<Integer> expected) {
        List<Integer> b = bruteForce(input.clone());
        List<Integer> o = optimal(input.clone());
        if (!o.equals(expected) || !b.equals(expected)) {
            throw new AssertionError(name + ": expected " + expected + " brute=" + b + " optimal=" + o
                    + " input=" + Arrays.toString(input));
        }
        passed++;
        System.out.println("PASS " + name + " -> " + o);
    }

    public static void main(String[] args) {
        // Official examples
        check("example 1", new int[]{10, 30, 20, 10}, List.of(20, 30));
        check("example 2", new int[]{100, 100}, List.of());

        // Edge cases
        check("min size, single bulb", new int[]{1}, List.of(1));
        check("single max label", new int[]{100}, List.of(100));
        check("three toggles = on", new int[]{7, 7, 7}, List.of(7));
        check("four toggles = off", new int[]{7, 7, 7, 7}, List.of());
        check("sorted input", new int[]{1, 2, 3, 4, 5}, List.of(1, 2, 3, 4, 5));
        check("reverse sorted input", new int[]{5, 4, 3, 2, 1}, List.of(1, 2, 3, 4, 5));
        check("duplicates mixed", new int[]{3, 1, 3, 2, 1, 3}, List.of(2, 3));
        check("boundaries 1 and 100", new int[]{100, 1, 100}, List.of(1));
        int[] all = new int[100];
        for (int i = 0; i < 100; i++) all[i] = 100 - i;
        List<Integer> oneTo100 = new ArrayList<>();
        for (int i = 1; i <= 100; i++) oneTo100.add(i);
        check("all 100 bulbs once (n = 100, max length)", all, oneTo100);
        int[] pairs = new int[100];
        for (int i = 0; i < 100; i++) pairs[i] = i / 2 + 1;
        check("every bulb twice -> empty", pairs, List.of());
        int[] same = new int[100];
        Arrays.fill(same, 42);
        check("same bulb 100 times (even)", same, List.of());
        int[] same99 = new int[99];
        Arrays.fill(same99, 42);
        check("same bulb 99 times (odd)", same99, List.of(42));

        // Randomized stress tests: brute vs optimal
        Random rnd = new Random(3842);
        int stress = 0;
        for (int t = 0; t < 2000; t++) {
            int n = 1 + rnd.nextInt(100);
            int range = 1 + rnd.nextInt(100); // small ranges force many duplicates
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = 1 + rnd.nextInt(range);
            List<Integer> b = bruteForce(a.clone());
            List<Integer> o = optimal(a.clone());
            if (!b.equals(o)) {
                throw new AssertionError("stress mismatch on " + Arrays.toString(a) + " brute=" + b + " optimal=" + o);
            }
            for (int i = 1; i < o.size(); i++) {
                if (o.get(i - 1) >= o.get(i)) throw new AssertionError("not strictly ascending " + o);
            }
            stress++;
        }
        passed += stress;
        System.out.println("PASS " + stress + " randomized stress tests (brute == optimal, ascending)");
        System.out.println("ALL TESTS PASSED: " + passed);
    }
}
