import java.util.*;

/**
 * LeetCode 3964. Minimum Lights to Illuminate a Road (Medium)
 *
 * lights[i] = v > 0 lights [max(0, i - v), min(n - 1, i + v)]. A new bulb at j lights
 * [j - 1, j + 1] (clamped). Return the minimum number of new bulbs so every position is lit.
 *
 * Key idea:
 *  1. Mark what the existing bulbs already light with a DIFFERENCE ARRAY: +1 at the range
 *     start, -1 just after the range end, then one prefix-sum pass. O(n) instead of painting
 *     every cell of every range.
 *  2. Greedy left to right: at the first dark position i, put the new bulb at i + 1 (one step
 *     AHEAD), so it lights i, i + 1, i + 2. Then jump to i + 3. Putting it at i itself wastes
 *     its left cell on positions that are already handled.
 */
public class Solution {

    /**
     * Brute force (two naive parts):
     *  (a) paint coverage cell by cell: for every bulb, loop over its whole range.
     *  (b) try every set of new bulb positions, smallest sets first, and return the first size
     *      that lights the whole road.
     *
     * Constraint math: n = 10^5 and lights[i] can be n, so one bulb can span the whole road.
     * Part (a) alone is up to n * (2n + 1) ~ 2 * 10^10 cell writes -> Time Limit Exceeded
     * (about 10^8 simple operations fit in one second). Part (b) is 2^n subsets: 2^(10^5) is
     * hopeless; it only works here because the stress tests use n <= 12.
     */
    public static int bruteForce(int[] lights) {
        int n = lights.length;
        boolean[] lit = new boolean[n];
        for (int i = 0; i < n; i++) {
            int v = lights[i];
            if (v > 0) {
                for (int p = Math.max(0, i - v); p <= Math.min(n - 1, i + v); p++) {
                    lit[p] = true;
                }
            }
        }
        int best = Integer.MAX_VALUE;
        for (int mask = 0; mask < (1 << n); mask++) {
            int size = Integer.bitCount(mask);
            if (size >= best) continue;
            boolean[] all = lit.clone();
            for (int j = 0; j < n; j++) {
                if ((mask >> j & 1) == 1) {
                    for (int p = Math.max(0, j - 1); p <= Math.min(n - 1, j + 1); p++) {
                        all[p] = true;
                    }
                }
            }
            boolean ok = true;
            for (boolean b : all) {
                if (!b) { ok = false; break; }
            }
            if (ok) best = size;
        }
        return best;
    }

    /**
     * Optimal: difference array + greedy. Time O(n), space O(n).
     * Clamp BEFORE indexing: i - v can go below 0 and i + v can reach 2n, which would be an
     * ArrayIndexOutOfBounds. Values stay below 2 * 10^5, so int is safe (no long needed);
     * the answer is at most ceil(n / 3).
     */
    public static int optimal(int[] lights) {
        int n = lights.length;
        int[] diff = new int[n + 1];
        for (int i = 0; i < n; i++) {
            int v = lights[i];
            if (v > 0) {
                int left = Math.max(0, i - v);
                int right = Math.min(n - 1, i + v);
                diff[left]++;
                diff[right + 1]--;
            }
        }
        boolean[] lit = new boolean[n];
        int cover = 0;
        for (int i = 0; i < n; i++) {
            cover += diff[i];
            lit[i] = cover > 0;
        }
        int added = 0;
        int i = 0;
        while (i < n) {
            if (lit[i]) {
                i++;
            } else {
                added++;      // new bulb at i + 1 lights i, i + 1, i + 2
                i += 3;
            }
        }
        return added;
    }

    private static int passed = 0;

    private static void check(String name, int[] lights, int expected) {
        int o = optimal(lights);
        if (o != expected) {
            throw new AssertionError(name + ": expected " + expected + " got optimal=" + o
                    + " for " + Arrays.toString(lights));
        }
        if (lights.length <= 14) {
            int b = bruteForce(lights);
            if (b != expected) {
                throw new AssertionError(name + ": expected " + expected + " got brute=" + b);
            }
        }
        passed++;
        System.out.println("PASS " + name + " -> " + o);
    }

    public static void main(String[] args) {
        // Official examples
        check("example 1", new int[]{0, 0, 0, 0}, 2);
        check("example 2", new int[]{0, 0, 0, 2, 0}, 1);

        // Video dry run: bulb at 2 lights 1..3, bulb at 8 (v=2) lights 6..9; dark 0,4,5
        check("dry run", new int[]{0, 0, 1, 0, 0, 0, 0, 0, 2, 0}, 2);

        // Edge cases
        check("n = 1 dark", new int[]{0}, 1);
        check("n = 1 lit", new int[]{1}, 0);
        check("n = 2 dark", new int[]{0, 0}, 1);
        check("n = 3 dark (one bulb in the middle)", new int[]{0, 0, 0}, 1);
        check("all lit already", new int[]{1, 1, 1, 1, 1}, 0);
        check("one huge bulb v = n", new int[]{0, 0, 0, 0, 0, 0, 6}, 0);
        check("huge bulb at the start, v = n", new int[]{5, 0, 0, 0, 0}, 0);
        check("dark tail after a bulb", new int[]{1, 0, 0, 0, 0, 0, 0}, 2);
        check("duplicates: overlapping bulbs", new int[]{2, 2, 2, 0, 0, 0, 0, 0}, 1);
        check("sorted increasing", new int[]{0, 1, 2, 3, 4, 5}, 0);
        check("reverse sorted", new int[]{3, 2, 1, 0, 0, 0, 0, 0, 0}, 2);
        check("alternating", new int[]{0, 1, 0, 0, 0, 1, 0}, 1);
        check("dark gap of 4 in the middle", new int[]{1, 0, 0, 0, 0, 0, 1}, 1);

        // Large: all dark n = 10^5 -> ceil(n / 3)
        int big = 100_000;
        check("n = 10^5 all dark", new int[big], (big + 2) / 3);
        int[] allMax = new int[big];
        Arrays.fill(allMax, big);
        check("n = 10^5 all v = n (clamping)", allMax, 0);

        // Randomized stress: brute vs optimal
        Random rnd = new Random(3964);
        int stress = 2000;
        for (int t = 0; t < stress; t++) {
            int n = 1 + rnd.nextInt(12);
            int[] a = new int[n];
            int zeroBias = rnd.nextInt(4);
            for (int i = 0; i < n; i++) {
                a[i] = rnd.nextInt(4) < zeroBias + 1 ? 0 : rnd.nextInt(n + 1);
            }
            int b = bruteForce(a);
            int o = optimal(a);
            if (b != o) {
                throw new AssertionError("stress mismatch " + Arrays.toString(a)
                        + " brute=" + b + " optimal=" + o);
            }
            passed++;
        }
        System.out.println("PASS " + stress + " random stress tests (n <= 12)");
        System.out.println("ALL " + passed + " TESTS PASSED");
    }
}
