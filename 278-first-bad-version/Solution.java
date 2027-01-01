import java.util.*;
import java.util.function.IntPredicate;

/**
 * LeetCode 278. First Bad Version (Easy)
 *
 * Versions 1..n; every version from the first bad one onward is bad. Given the API
 * isBadVersion(v), return the first bad version while calling the API as few times as possible.
 * Constraints: 1 <= bad <= n <= 2^31 - 1.
 *
 * Key idea: the answers look like good, good, ..., good, BAD, BAD, ..., BAD (sorted / monotonic),
 * so binary search for the first BAD: about log2(n) <= 31 calls.
 *
 * Overflow trap: n can be 2^31 - 1 = 2,147,483,647. (lo + hi) / 2 overflows int when lo + hi
 * exceeds Integer.MAX_VALUE and goes negative. Use lo + (hi - lo) / 2 (or do the sum in long).
 */
public class Solution {

    /** The LeetCode API, simulated: versions >= bad are bad. Counts the calls. */
    static final class VersionApi {
        final int bad;
        long calls = 0;
        VersionApi(int bad) { this.bad = bad; }
        boolean isBadVersion(int v) { calls++; return v >= bad; }
    }

    /**
     * Brute force: ask version 1, 2, 3, ... until the first bad one.
     *
     * Constraint math: worst case bad = n = 2^31 - 1 -> about 2.1 * 10^9 API calls
     * -> ~21 s at ~10^8 calls per second -> Time Limit Exceeded (and "minimize calls" fails).
     * Note: the loop counter is a long so that v++ past Integer.MAX_VALUE never wraps.
     */
    public static int bruteForce(int n, VersionApi api) {
        for (long v = 1; v <= n; v++) {
            if (api.isBadVersion((int) v)) return (int) v;
        }
        return -1;
    }

    /** Optimal: binary search for the first bad version. Time O(log n), space O(1). */
    public static int optimal(int n, VersionApi api) {
        int lo = 1, hi = n;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;   // NOT (lo + hi) / 2: that overflows int
            if (api.isBadVersion(mid)) {
                hi = mid;                    // mid may be the first bad one: keep it
            } else {
                lo = mid + 1;                // mid is good: first bad is to the right
            }
        }
        return lo;
    }

    /** The buggy midpoint, kept to prove the overflow in the tests. */
    static int buggyMid(int lo, int hi) { return (lo + hi) / 2; }

    // ---------------------------------------------------------------- tests
    private static int passed = 0;

    private static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError("FAILED: " + name);
        passed++;
    }

    private static void both(int n, int bad, String name) {
        VersionApi a = new VersionApi(bad), b = new VersionApi(bad);
        int o = optimal(n, b);
        check(o == bad, name + " optimal=" + o);
        check(b.calls <= 32, name + " calls=" + b.calls);
        if (n <= 2_000_000) {
            int bf = bruteForce(n, a);
            check(bf == bad && bf == o, name + " brute=" + bf);
        }
    }

    public static void main(String[] args) {
        // Official examples
        both(5, 4, "example 1: n=5 bad=4");
        both(1, 1, "example 2: n=1 bad=1");

        // Edge cases
        both(2, 1, "n=2 bad=1 (first is bad)");
        both(2, 2, "n=2 bad=2 (last is bad)");
        both(100, 1, "bad at the very start");
        both(100, 100, "bad at the very end");
        both(1_000_000, 500_000, "middle of a million");
        int MAX = Integer.MAX_VALUE;
        both(MAX, MAX, "n = bad = 2^31-1 (overflow trap)");
        both(MAX, 1, "n = 2^31-1, bad = 1");
        both(MAX, MAX - 1, "n = 2^31-1, bad = n-1");
        both(MAX, 1_702_766_719, "n = 2^31-1, LeetCode-style bad");

        // Prove the trap: (lo + hi) / 2 really goes negative
        check(buggyMid(MAX - 1, MAX) < 0, "buggy mid overflows to negative");
        check((int) (((long) (MAX - 1) + MAX) / 2) == MAX - 1, "long sum is safe");

        // Dry-run trace for the video: n = 8, bad = 6 -> calls 4 (good), 6 (bad), 5 (good) -> 6
        VersionApi t = new VersionApi(6);
        check(optimal(8, t) == 6 && t.calls == 3, "dry run n=8 bad=6 uses 3 calls");
        // Example 1 trace: n = 5, bad = 4 -> mid 3 (good), mid 4 (bad) -> 4
        VersionApi t1 = new VersionApi(4);
        check(optimal(5, t1) == 4 && t1.calls == 2, "example 1 uses 2 calls");

        // Randomized stress: brute vs optimal on small n
        Random rnd = new Random(278);
        int stress = 0;
        for (int it = 0; it < 600; it++) {
            int n = 1 + rnd.nextInt(it < 300 ? 20 : 5000);
            int bad = 1 + rnd.nextInt(n);
            VersionApi a = new VersionApi(bad), b = new VersionApi(bad);
            int bf = bruteForce(n, a), o = optimal(n, b);
            check(bf == o && o == bad, "stress n=" + n + " bad=" + bad);
            int limit = 64 - Long.numberOfLeadingZeros(n) + 1;   // about ceil(log2 n) + 1
            check(b.calls <= limit, "stress calls n=" + n + " calls=" + b.calls);
            stress++;
        }
        // Random huge n (optimal only; brute would take billions of calls)
        for (int it = 0; it < 100; it++) {
            int n = MAX - rnd.nextInt(1000);
            int bad = 1 + rnd.nextInt(n);
            VersionApi b = new VersionApi(bad);
            check(optimal(n, b) == bad && b.calls <= 32, "huge n=" + n);
        }

        System.out.println("All " + passed + " checks passed (" + stress + " brute-vs-optimal stress tests).");
    }
}
