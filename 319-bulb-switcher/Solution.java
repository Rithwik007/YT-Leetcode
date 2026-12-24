import java.util.*;

/**
 * LeetCode 319 - Bulb Switcher (Medium)
 *
 * n bulbs start off. Round i toggles every i-th bulb (i = 1..n).
 * Return how many bulbs are on after n rounds.
 *
 * Key idea: bulb k is toggled once per divisor of k. Divisors come in pairs
 * (d, k/d), so the count is odd only when k is a perfect square.
 * Answer = number of perfect squares <= n = floor(sqrt(n)).
 */
public class Solution {

    /**
     * Brute force: simulate every round on a boolean array.
     *
     * Work = n/1 + n/2 + ... + n/n ~ n * ln(n) toggles.
     * For n = 10^9: about 10^9 * 20.7 ~ 2 * 10^10 toggles -> far beyond the
     * ~10^8 simple ops/sec budget, so Time Limit Exceeded.
     * Memory: a boolean[10^9] is ~1 GB -> Memory Limit Exceeded even before TLE.
     */
    public static int bruteForce(int n) {
        boolean[] on = new boolean[n + 1];
        for (int round = 1; round <= n; round++) {
            for (int bulb = round; bulb <= n; bulb += round) {
                on[bulb] = !on[bulb];
            }
        }
        int count = 0;
        for (int k = 1; k <= n; k++) {
            if (on[k]) count++;
        }
        return count;
    }

    /**
     * Optimal: count perfect squares <= n = floor(sqrt(n)), O(1) time, O(1) space.
     * Math.sqrt on a double can be off by one near big squares, so we correct it.
     * r * r is computed in long: (r + 1) * (r + 1) can pass Integer.MAX_VALUE
     * when r is close to 46341.
     */
    public static int optimal(int n) {
        long r = (long) Math.sqrt(n);
        while (r * r > n) r--;
        while ((r + 1) * (r + 1) <= n) r++;
        return (int) r;
    }

    private static int passed = 0;

    private static void check(String name, long got, long want) {
        if (got != want) {
            throw new AssertionError(name + ": got " + got + ", expected " + want);
        }
        passed++;
    }

    public static void main(String[] args) {
        // Official examples
        check("example n=3", optimal(3), 1);
        check("example n=0", optimal(0), 0);
        check("example n=1", optimal(1), 1);
        check("brute n=3", bruteForce(3), 1);
        check("brute n=0", bruteForce(0), 0);
        check("brute n=1", bruteForce(1), 1);

        // Edge cases: squares and their neighbours
        check("n=2", optimal(2), 1);
        check("n=4", optimal(4), 2);
        check("n=8", optimal(8), 2);
        check("n=9", optimal(9), 3);
        check("n=10", optimal(10), 3);
        check("n=99", optimal(99), 9);
        check("n=100", optimal(100), 10);
        // Maximum constraint
        check("n=1e9", optimal(1_000_000_000), 31622);
        // Largest square <= 1e9 is 31622^2 = 999950884
        check("n=31622^2", optimal(999_950_884), 31622);
        check("n=31622^2-1", optimal(999_950_883), 31621);
        // Extreme int values (beyond the constraint, guards overflow path)
        check("n=Integer.MAX", optimal(Integer.MAX_VALUE), 46340);
        check("n=46340^2", optimal(46340 * 46340), 46340);
        check("n=46340^2-1", optimal(46340 * 46340 - 1), 46339);

        // Every perfect square boundary up to the max constraint
        for (long r = 1; r * r <= 1_000_000_000L; r++) {
            int sq = (int) (r * r);
            check("square " + sq, optimal(sq), r);
            check("square-1 " + sq, optimal(sq - 1), r - 1);
        }

        // Exhaustive brute vs optimal for small n (sorted sweep)
        for (int n = 0; n <= 300; n++) {
            check("sweep n=" + n, optimal(n), bruteForce(n));
        }
        // Reverse sweep
        for (int n = 300; n >= 0; n--) {
            check("reverse n=" + n, optimal(n), bruteForce(n));
        }

        // 1000 randomized stress tests (n up to 20000)
        Random rnd = new Random(319);
        int stress = 0;
        for (int t = 0; t < 1000; t++) {
            int n = rnd.nextInt(20001);
            check("stress n=" + n, optimal(n), bruteForce(n));
            stress++;
        }

        System.out.println("All " + passed + " tests passed (" + stress
                + " randomized brute-vs-optimal stress tests).");
    }
}
