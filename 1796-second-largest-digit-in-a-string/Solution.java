import java.util.*;

/**
 * LeetCode 1796. Second Largest Digit in a String (Easy)
 *
 * Given an alphanumeric string s (lowercase letters + digits), return the second largest
 * DISTINCT digit in s, or -1 if it does not exist.
 * Constraints: 1 <= s.length <= 500.
 *
 * Key idea: one pass with two variables, first (largest) and second (second largest, distinct).
 *   d > first          -> second = first, first = d   (old champion drops to second place)
 *   first > d > second -> second = d                  (new runner-up)
 *   d == first         -> ignore                      (duplicate trap: "1111" -> -1)
 *
 * Overflow: not possible here (values are 0..9, length <= 500), so int is safe.
 */
public class Solution {

    /**
     * Brute force: collect every digit into a list, sort it descending, then walk from the
     * top and return the first digit that is smaller than the maximum.
     *
     * Constraint math: n <= 500 -> sorting costs about 500 * log2(500) ~ 4,500 comparisons,
     * so it does NOT TLE. Why it is still the weaker answer: O(n log n) time and O(n) extra
     * space for a question whose answer space is only 10 digits. And the naive version of it,
     * "return sorted.get(1)", gives a WRONG ANSWER on duplicates ("abc1111" -> 1, expected -1),
     * which is why this brute force must skip equal values.
     */
    public static int bruteForce(String s) {
        List<Integer> digits = new ArrayList<>();
        for (char c : s.toCharArray()) {
            if (Character.isDigit(c)) digits.add(c - '0');
        }
        if (digits.isEmpty()) return -1;
        digits.sort(Collections.reverseOrder());
        int max = digits.get(0);
        for (int d : digits) {
            if (d < max) return d;          // first value strictly below the max
        }
        return -1;                          // all digits equal the max
    }

    /** The trap people fall into: sorted.get(1) without handling duplicates. Kept for tests. */
    static int naiveSecond(String s) {
        List<Integer> digits = new ArrayList<>();
        for (char c : s.toCharArray()) if (Character.isDigit(c)) digits.add(c - '0');
        digits.sort(Collections.reverseOrder());
        return digits.size() < 2 ? -1 : digits.get(1);
    }

    /** Optimal: single pass, two variables. Time O(n), space O(1). */
    public static int optimal(String s) {
        int first = -1, second = -1;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!Character.isDigit(c)) continue;   // letters do not matter
            int d = c - '0';
            if (d > first) {
                second = first;                    // old largest becomes second largest
                first = d;
            } else if (d < first && d > second) {
                second = d;                        // strictly between: new runner-up
            }                                      // d == first: duplicate, ignore
        }
        return second;
    }

    // ---------------------------------------------------------------- tests
    private static int passed = 0;

    private static void check(String name, int got, int want) {
        if (got != want) throw new AssertionError(name + ": got " + got + ", want " + want);
        passed++;
    }

    private static void both(String s, int want) {
        check("brute(" + s + ")", bruteForce(s), want);
        check("optimal(" + s + ")", optimal(s), want);
    }

    public static void main(String[] args) {
        // Official examples
        both("dfa12321afd", 2);
        both("abc1111", -1);

        // Edge cases
        both("a", -1);                  // minimum size, no digit
        both("7", -1);                  // minimum size, one digit
        both("abcdefg", -1);            // no digits at all
        both("99", -1);                 // duplicates only
        both("98", 8);                  // reverse-sorted
        both("0123456789", 8);          // sorted
        both("9876543210", 8);          // reverse-sorted full
        both("00", -1);                 // zero duplicates
        both("01", 0);                  // second largest is 0 (not -1!)
        both("a1b0", 0);
        both("ck077", 0);               // LeetCode known case
        both("55554", 4);               // max first, then smaller
        both("45555", 4);               // smaller first, then max
        both("x9y9z8", 8);
        both("dfa12321afd".repeat(45), 2); // long string (495 chars)
        StringBuilder max = new StringBuilder();
        for (int i = 0; i < 500; i++) max.append('9');
        both(max.toString(), -1);       // 500 equal digits

        // The trap: naive sorted.get(1) is WRONG on duplicates
        check("naive trap abc1111", naiveSecond("abc1111"), 1); // wrong answer 1 instead of -1
        check("naive trap a3b3c2", naiveSecond("a3b3c2"), 3); both("a3b3c2", 2); // naive says 3, truth is 2

        // Randomized stress tests: brute vs optimal
        Random rnd = new Random(1796);
        String alphabet = "abcdefghijklmnopqrstuvwxyz0123456789";
        int stress = 2000;
        for (int t = 0; t < stress; t++) {
            int len = 1 + rnd.nextInt(12);
            StringBuilder sb = new StringBuilder();
            int mode = rnd.nextInt(3);
            for (int i = 0; i < len; i++) {
                if (mode == 0) sb.append(alphabet.charAt(rnd.nextInt(alphabet.length())));
                else if (mode == 1) sb.append((char) ('0' + rnd.nextInt(3)));  // few digits, many dups
                else sb.append(rnd.nextBoolean() ? (char) ('a' + rnd.nextInt(26)) : (char) ('0' + rnd.nextInt(10)));
            }
            String s = sb.toString();
            int a = bruteForce(s), b = optimal(s);
            if (a != b) throw new AssertionError("Mismatch on " + s + ": brute=" + a + " optimal=" + b);
            passed++;
        }
        System.out.println("All " + passed + " checks passed (" + stress + " random stress tests).");
    }
}
