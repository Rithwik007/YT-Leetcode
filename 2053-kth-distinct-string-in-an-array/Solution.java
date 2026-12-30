import java.util.*;

/**
 * LeetCode 2053. Kth Distinct String in an Array (Easy)
 *
 * A distinct string appears exactly once in arr. Return the k-th distinct string in the
 * order of appearance, or "" if there are fewer than k distinct strings.
 * Constraints: 1 <= k <= arr.length <= 1000, 1 <= arr[i].length <= 5, lowercase letters.
 *
 * Key idea: TWO PASSES. Pass 1 counts every string in a HashMap. Pass 2 walks arr in its
 * ORIGINAL order and counts down k on each string whose count is 1. Walking arr again (not
 * the map) keeps the order of appearance, which a plain HashMap does not keep.
 *
 * Overflow: counts are at most 1000, so int is safe; no long needed.
 */
public class Solution {

    /**
     * Brute force: for every index i, scan the WHOLE array again to count arr[i].
     *
     * Constraint math: n scans of n strings = n^2 comparisons (each up to 5 chars).
     * Here n <= 1000 -> 10^6 comparisons, which still passes on LeetCode. But it is quadratic:
     * the same idea on n = 10^5 strings would be 10^10 comparisons -> ~100 s at ~10^8 simple
     * operations per second -> Time Limit Exceeded. The HashMap version stays at 2n steps.
     */
    public static String bruteForce(String[] arr, int k) {
        int n = arr.length;
        for (int i = 0; i < n; i++) {
            int count = 0;
            for (int j = 0; j < n; j++) {
                if (arr[i].equals(arr[j])) count++;
            }
            if (count == 1) {
                k--;
                if (k == 0) return arr[i];
            }
        }
        return "";
    }

    /** Optimal: HashMap frequency count + second pass in original order. Time O(n*L), space O(n*L). */
    public static String optimal(String[] arr, int k) {
        Map<String, Integer> freq = new HashMap<>();
        for (String s : arr) {
            freq.merge(s, 1, Integer::sum);
        }
        for (String s : arr) {
            if (freq.get(s) == 1 && --k == 0) {
                return s;
            }
        }
        return "";
    }

    // ---------------------------------------------------------------- tests
    private static int passed = 0;

    private static void check(String name, String[] arr, int k, String expected) {
        String b = bruteForce(arr, k);
        String o = optimal(arr, k);
        if (!o.equals(expected) || !b.equals(expected)) {
            throw new AssertionError(name + ": expected \"" + expected + "\" brute=\"" + b
                    + "\" optimal=\"" + o + "\" arr=" + Arrays.toString(arr) + " k=" + k);
        }
        passed++;
        System.out.println("PASS " + name + " -> \"" + o + "\"");
    }

    public static void main(String[] args) {
        // Official examples
        check("Example 1", new String[]{"d", "b", "c", "b", "c", "a"}, 2, "a");
        check("Example 2", new String[]{"aaa", "aa", "a"}, 1, "aaa");
        check("Example 3", new String[]{"a", "b", "a"}, 3, "");

        // Edge cases
        check("Minimum size", new String[]{"x"}, 1, "x");
        check("All duplicates", new String[]{"a", "a", "b", "b"}, 1, "");
        check("Triple copy is not distinct", new String[]{"a", "a", "a", "b"}, 1, "b");
        check("Last element is the answer", new String[]{"a", "b", "a", "c", "b"}, 1, "c");
        check("k = number of distinct", new String[]{"p", "q", "r"}, 3, "r");
        check("Order of appearance, not alphabet", new String[]{"z", "a", "m"}, 1, "z");
        check("Prefixes are different strings", new String[]{"ab", "abc", "ab", "a"}, 2, "a");
        check("Max length strings", new String[]{"abcde", "abcde", "edcba"}, 1, "edcba");
        String[] sorted = new String[1000];
        String[] reversed = new String[1000];
        for (int i = 0; i < 1000; i++) {
            sorted[i] = String.format("%04d", i).replace('0', 'a').replace('1', 'b').replace('2', 'c')
                    .replace('3', 'd').replace('4', 'e').replace('5', 'f').replace('6', 'g')
                    .replace('7', 'h').replace('8', 'i').replace('9', 'j');
            reversed[999 - i] = sorted[i];
        }
        check("Sorted n = 1000, k = 1000", sorted, 1000, sorted[999]);
        check("Reverse-sorted n = 1000, k = 1", reversed, 1, reversed[0]);
        String[] same = new String[1000];
        Arrays.fill(same, "aaaaa");
        check("n = 1000 all same", same, 1, "");

        // Random stress: brute vs optimal
        Random rnd = new Random(2053);
        int stress = 600;
        for (int t = 0; t < stress; t++) {
            int n = 1 + rnd.nextInt(12);
            int alphabet = 1 + rnd.nextInt(3);
            String[] arr = new String[n];
            for (int i = 0; i < n; i++) {
                int len = 1 + rnd.nextInt(2);
                StringBuilder sb = new StringBuilder();
                for (int c = 0; c < len; c++) sb.append((char) ('a' + rnd.nextInt(alphabet)));
                arr[i] = sb.toString();
            }
            int k = 1 + rnd.nextInt(n);
            String b = bruteForce(arr, k);
            String o = optimal(arr, k);
            if (!b.equals(o)) {
                throw new AssertionError("Stress " + t + " mismatch: " + Arrays.toString(arr) + " k=" + k
                        + " brute=" + b + " optimal=" + o);
            }
            passed++;
        }
        System.out.println("PASS " + stress + " random stress tests (brute == optimal)");
        System.out.println("ALL " + passed + " CHECKS PASSED");
    }
}
