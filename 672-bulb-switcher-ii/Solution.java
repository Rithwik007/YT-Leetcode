import java.util.*;

/**
 * LeetCode 672 - Bulb Switcher II (Medium)
 *
 * n bulbs (labels 1..n) all start ON. Four buttons:
 *   B1 flips all, B2 flips even labels, B3 flips odd labels, B4 flips labels 3k+1.
 * Exactly `presses` presses in total. Return the number of different final statuses.
 *
 * Key ideas:
 *  1. Pressing a button twice cancels out, and order does not matter (flips commute).
 *     So only the PARITY of each button's count matters: 2^4 = 16 "masks".
 *  2. A mask with k buttons pressed an odd number of times is reachable with exactly
 *     `presses` presses iff k <= presses and (presses - k) is even (waste presses in pairs).
 *  3. Every button's effect repeats with period 6 (lcm of 2 and 3), and in fact bulbs
 *     1..3 decide bulbs 4..6, so only the first min(n, 3) bulbs matter.
 */
public class Solution {

    /**
     * Brute force: try every sequence of presses (4 choices each), simulate all n bulbs,
     * and put each final status in a Set.
     *
     * Work = 4^presses sequences * presses * n flips.
     * For presses = 1000: 4^1000 ~ 10^602 sequences -> hopeless, Time Limit Exceeded
     * (the judge does ~10^8 simple ops per second). Even presses = 20 gives
     * 4^20 ~ 1.1 * 10^12 sequences. Only usable for tiny inputs (our stress tests).
     */
    public static int bruteForce(int n, int presses) {
        Set<String> seen = new HashSet<>();
        boolean[] bulbs = new boolean[n + 1];
        Arrays.fill(bulbs, true);
        dfs(bulbs, n, presses, seen);
        return seen.size();
    }

    private static void dfs(boolean[] bulbs, int n, int left, Set<String> seen) {
        if (left == 0) {
            StringBuilder sb = new StringBuilder(n);
            for (int j = 1; j <= n; j++) sb.append(bulbs[j] ? '1' : '0');
            seen.add(sb.toString());
            return;
        }
        for (int button = 1; button <= 4; button++) {
            press(bulbs, n, button);
            dfs(bulbs, n, left - 1, seen);
            press(bulbs, n, button); // undo (flipping twice restores)
        }
    }

    private static void press(boolean[] bulbs, int n, int button) {
        for (int j = 1; j <= n; j++) {
            boolean hit;
            switch (button) {
                case 1: hit = true; break;
                case 2: hit = (j % 2 == 0); break;
                case 3: hit = (j % 2 == 1); break;
                default: hit = (j % 3 == 1); break;
            }
            if (hit) bulbs[j] = !bulbs[j];
        }
    }

    /**
     * Optimal: try the 16 parity masks on the first min(n, 3) bulbs.
     * O(16 * 3) = O(1) time, O(1) space, no matter how big n or presses are.
     */
    public static int optimal(int n, int presses) {
        int m = Math.min(n, 3);
        Set<Integer> statuses = new HashSet<>();
        for (int mask = 0; mask < 16; mask++) {
            int k = Integer.bitCount(mask);
            if (k > presses || (presses - k) % 2 != 0) continue;
            int status = 0;
            for (int j = 1; j <= m; j++) {
                boolean on = true;
                if ((mask & 1) != 0) on = !on;                  // B1: all
                if ((mask & 2) != 0 && j % 2 == 0) on = !on;    // B2: even
                if ((mask & 4) != 0 && j % 2 == 1) on = !on;    // B3: odd
                if ((mask & 8) != 0 && j % 3 == 1) on = !on;    // B4: 3k+1
                if (on) status |= 1 << (j - 1);
            }
            statuses.add(status);
        }
        return statuses.size();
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
        check("ex1 n=1 p=1", optimal(1, 1), 2);
        check("ex2 n=2 p=1", optimal(2, 1), 3);
        check("ex3 n=3 p=1", optimal(3, 1), 4);
        check("brute ex1", bruteForce(1, 1), 2);
        check("brute ex2", bruteForce(2, 1), 3);
        check("brute ex3", bruteForce(3, 1), 4);

        // Edge cases: zero presses, minimum n, big values
        check("n=1 p=0", optimal(1, 0), 1);
        check("n=1000 p=0", optimal(1000, 0), 1);
        check("n=1 p=1000", optimal(1, 1000), 2);
        check("n=2 p=2", optimal(2, 2), 4);
        check("n=3 p=2", optimal(3, 2), 7);
        check("n=3 p=3", optimal(3, 3), 8);
        check("n=1000 p=1", optimal(1000, 1), 4);
        check("n=1000 p=2", optimal(1000, 2), 7);
        check("n=1000 p=1000", optimal(1000, 1000), 8);
        check("n=1000 p=999", optimal(1000, 999), 8);

        // Exhaustive sweep, small n and presses (sorted order)
        for (int n = 1; n <= 8; n++) {
            for (int p = 0; p <= 6; p++) {
                check("sweep n=" + n + " p=" + p, optimal(n, p), bruteForce(n, p));
            }
        }
        // Reverse-sorted sweep
        for (int n = 8; n >= 1; n--) {
            for (int p = 6; p >= 0; p--) {
                check("rev n=" + n + " p=" + p, optimal(n, p), bruteForce(n, p));
            }
        }

        // Large-n consistency: answer for n >= 3 never changes (only 3 bulbs matter)
        for (int n = 3; n <= 1000; n++) {
            for (int p = 0; p <= 6; p++) {
                check("stable n=" + n + " p=" + p, optimal(n, p), optimal(3, p));
            }
        }

        // 600 randomized stress tests (n up to 12, presses up to 7)
        Random rnd = new Random(672);
        int stress = 0;
        for (int t = 0; t < 600; t++) {
            int n = 1 + rnd.nextInt(12);
            int p = rnd.nextInt(8);
            check("stress n=" + n + " p=" + p, optimal(n, p), bruteForce(n, p));
            stress++;
        }

        System.out.println("All " + passed + " tests passed (" + stress
                + " randomized brute-vs-optimal stress tests).");
    }
}
