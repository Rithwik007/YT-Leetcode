import java.util.*;

/**
 * LeetCode 1791. Find Center of Star Graph (Easy)
 *
 * A star graph on n nodes (labels 1..n) has one center joined to every other node by exactly
 * n - 1 edges. Given edges, return the center.
 * Constraints: 3 <= n <= 10^5, edges.length == n - 1, 1 <= ui, vi <= n, ui != vi, valid star.
 *
 * Key idea: the center is on EVERY edge, so it must be the one node that the first two edges
 * share. Leaves appear on exactly one edge each, so edges[0] and edges[1] share only the center.
 * Check one endpoint of edge 0 against edge 1: O(1) time, O(1) space.
 *
 * Overflow: labels and counts are at most 10^5, so int is safe; no long needed.
 */
public class Solution {

    /**
     * Brute force: try every node c = 1..n as the center, and scan ALL edges to count how many
     * touch c. The node whose count is n - 1 is the center.
     *
     * Constraint math: n candidates x (n - 1) edges = about n^2 checks.
     * n = 10^5 -> about 10^10 checks -> ~100 s at ~10^8 simple operations per second
     * -> Time Limit Exceeded.
     */
    public static int bruteForce(int[][] edges) {
        int n = edges.length + 1;
        for (int c = 1; c <= n; c++) {
            int count = 0;
            for (int[] e : edges) {
                if (e[0] == c || e[1] == c) count++;
            }
            if (count == n - 1) return c;
        }
        return -1;
    }

    /** Degree counting (the "normal" O(n) approach, shown in the video as the middle step). */
    public static int degreeCount(int[][] edges) {
        int n = edges.length + 1;
        int[] degree = new int[n + 1];
        for (int[] e : edges) {
            degree[e[0]]++;
            degree[e[1]]++;
        }
        for (int v = 1; v <= n; v++) {
            if (degree[v] == n - 1) return v;
        }
        return -1;
    }

    /** Optimal: the common node of the first two edges. Time O(1), space O(1). */
    public static int optimal(int[][] edges) {
        int a = edges[0][0];
        int b = edges[0][1];
        return (a == edges[1][0] || a == edges[1][1]) ? a : b;
    }

    // ---------------------------------------------------------------- tests
    private static int passed = 0;

    private static void check(String name, int[][] edges, int expected) {
        int b = bruteForce(edges);
        int d = degreeCount(edges);
        int o = optimal(edges);
        if (b != expected || d != expected || o != expected) {
            throw new AssertionError(name + ": expected " + expected + " brute=" + b
                    + " degree=" + d + " optimal=" + o);
        }
        passed++;
        System.out.println("PASS " + name + " -> " + o);
    }

    /** Builds a star with the given center, n nodes, leaves in the given order, random edge direction. */
    private static int[][] star(int n, int center, List<Integer> leaves, Random rnd) {
        int[][] edges = new int[n - 1][];
        for (int i = 0; i < n - 1; i++) {
            int leaf = leaves.get(i);
            edges[i] = (rnd != null && rnd.nextBoolean()) ? new int[]{leaf, center} : new int[]{center, leaf};
        }
        return edges;
    }

    private static List<Integer> leavesOf(int n, int center, boolean reverse) {
        List<Integer> leaves = new ArrayList<>();
        for (int v = 1; v <= n; v++) if (v != center) leaves.add(v);
        if (reverse) Collections.reverse(leaves);
        return leaves;
    }

    public static void main(String[] args) {
        // Official examples
        check("Example 1", new int[][]{{1, 2}, {2, 3}, {4, 2}}, 2);
        check("Example 2", new int[][]{{1, 2}, {5, 1}, {1, 3}, {1, 4}}, 1);

        // Edge cases
        check("Minimum n = 3, center first", new int[][]{{1, 2}, {1, 3}}, 1);
        check("Minimum n = 3, center second", new int[][]{{1, 2}, {3, 2}}, 2);
        check("Minimum n = 3, center 3", new int[][]{{3, 1}, {2, 3}}, 3);
        check("Center at end of edge 0, start of edge 1", new int[][]{{4, 7}, {7, 1}, {7, 2}, {3, 7}, {5, 7}, {6, 7}}, 7);
        check("Center is the max label", star(10, 10, leavesOf(10, 10, false), null), 10);
        check("Center is label 1, reverse-sorted leaves", star(10, 1, leavesOf(10, 1, true), null), 1);
        check("Sorted leaves, center in the middle", star(9, 5, leavesOf(9, 5, false), null), 5);
        check("Large n = 100000 (max), center 99999", star(100000, 99999, leavesOf(100000, 99999, false), null), 99999);
        check("Large n = 100000, center 1, reverse", star(100000, 1, leavesOf(100000, 1, true), null), 1);
        // the optimal also handles the trap: edge 0's FIRST node is a leaf
        check("Trap: edges[0][0] is a leaf", new int[][]{{3, 2}, {1, 2}}, 2);

        // Random stress: brute vs degree vs optimal
        Random rnd = new Random(1791);
        int stress = 600;
        for (int t = 0; t < stress; t++) {
            int n = 3 + rnd.nextInt(40);
            int center = 1 + rnd.nextInt(n);
            List<Integer> leaves = leavesOf(n, center, false);
            Collections.shuffle(leaves, rnd);
            int[][] edges = star(n, center, leaves, rnd);
            int b = bruteForce(edges), d = degreeCount(edges), o = optimal(edges);
            if (b != center || d != center || o != center) {
                throw new AssertionError("Stress " + t + ": center=" + center + " brute=" + b
                        + " degree=" + d + " optimal=" + o + " edges=" + Arrays.deepToString(edges));
            }
            passed++;
        }
        System.out.println("PASS " + stress + " random stress tests");
        System.out.println("ALL " + passed + " CHECKS PASSED");
    }
}
