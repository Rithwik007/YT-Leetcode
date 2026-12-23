import java.util.*;

/**
 * LeetCode 2262 - Total Appeal of A String (Hard)
 *
 * Appeal of a string = number of distinct characters in it.
 * Return the total appeal of all substrings of s.
 * Constraints: 1 <= s.length <= 10^5, lowercase English letters.
 */
public class Solution {

    /**
     * Brute force: fix every start, extend the end one char at a time,
     * keep a running distinct count with a Set, add it for every substring.
     *
     * Why it fails:
     *   number of substrings = n * (n + 1) / 2
     *   n = 10^5  ->  ~5 * 10^9 substrings, each needing at least one step
     *   ~5 * 10^9 ops  >>  ~10^8 ops/sec budget  ->  Time Limit Exceeded.
     *   (The even more naive "build each substring and count" is O(n^3) ~ 10^15.)
     *
     * Overflow trap (applies to both versions):
     *   all 26 letters spread out, total can reach roughly 26 * n^2 / 2 ~ 1.3 * 10^11,
     *   far above Integer.MAX_VALUE (~2.1 * 10^9), so the answer must be long.
     */
    static long bruteForce(String s) {
        int n = s.length();
        long total = 0L;
        for (int start = 0; start < n; start++) {
            Set<Character> seen = new HashSet<>();
            for (int end = start; end < n; end++) {
                seen.add(s.charAt(end));
                total += seen.size();
            }
        }
        return total;
    }

    /**
     * Optimal: contribution technique.
     * In each substring, credit a character only at its FIRST occurrence.
     * s[i] is the first copy of its letter in substring [l, r] exactly when
     *   last[c] < l <= i   ->  (i - last[c]) choices for l
     *   i <= r <= n - 1    ->  (n - i)       choices for r
     * so s[i] contributes (i - last[c]) * (n - i). Sum it in long.
     * Time O(n), space O(1) (26 ints).
     */
    static long optimal(String s) {
        int n = s.length();
        int[] last = new int[26];
        Arrays.fill(last, -1);
        long total = 0L;
        for (int i = 0; i < n; i++) {
            int c = s.charAt(i) - 'a';
            long left = i - last[c];
            long right = n - i;
            total += left * right;
            last[c] = i;
        }
        return total;
    }

    // ---------------- tests ----------------
    static int passed = 0;

    static void check(String name, long got, long want) {
        if (got != want) {
            throw new AssertionError(name + ": got " + got + ", want " + want);
        }
        passed++;
        System.out.println("PASS " + name + " -> " + got);
    }

    public static void main(String[] args) {
        // Official examples
        check("example1 abbca", optimal("abbca"), 28);
        check("example2 code", optimal("code"), 20);
        check("example1 brute", bruteForce("abbca"), 28);
        check("example2 brute", bruteForce("code"), 20);

        // Edge cases
        check("n=1", optimal("z"), 1);
        check("all same aaaa", optimal("aaaa"), 10);           // every substring has appeal 1 -> 4*5/2
        check("two chars ab", optimal("ab"), 4);                // a,b,ab -> 1+1+2
        check("duplicates abab", optimal("abab"), bruteForce("abab"));
        check("sorted abcdef", optimal("abcdef"), bruteForce("abcdef"));
        check("reverse sorted fedcba", optimal("fedcba"), bruteForce("fedcba"));
        check("full alphabet", optimal("abcdefghijklmnopqrstuvwxyz"),
                bruteForce("abcdefghijklmnopqrstuvwxyz"));

        // Max-size all-same: n = 10^5 -> n(n+1)/2 = 5,000,050,000 > Integer.MAX_VALUE
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 100000; i++) sb.append('a');
        check("max n all same (overflow guard)", optimal(sb.toString()), 5000050000L);

        // Max-size cycling alphabet: just verify > int range and fast
        sb.setLength(0);
        for (int i = 0; i < 100000; i++) sb.append((char) ('a' + i % 26));
        long t0 = System.nanoTime();
        long big = optimal(sb.toString());
        long ms = (System.nanoTime() - t0) / 1_000_000;
        if (big <= Integer.MAX_VALUE) throw new AssertionError("expected > int max, got " + big);
        passed++;
        System.out.println("PASS max n cycling alphabet -> " + big + " (" + ms + " ms, > Integer.MAX_VALUE)");

        // Randomized stress tests: brute vs optimal
        Random rnd = new Random(2262);
        int stress = 1000;
        for (int t = 0; t < stress; t++) {
            int len = 1 + rnd.nextInt(40);
            int alpha = 1 + rnd.nextInt(26);
            char[] cs = new char[len];
            for (int i = 0; i < len; i++) cs[i] = (char) ('a' + rnd.nextInt(alpha));
            String str = new String(cs);
            long b = bruteForce(str), o = optimal(str);
            if (b != o) throw new AssertionError("stress mismatch on " + str + ": brute " + b + " optimal " + o);
        }
        passed += stress;
        System.out.println("PASS " + stress + " randomized stress tests (brute == optimal)");
        System.out.println("ALL " + passed + " CHECKS PASSED");
    }
}
