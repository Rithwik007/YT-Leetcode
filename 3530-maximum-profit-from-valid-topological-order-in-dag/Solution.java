import java.util.*;

/**
 * LeetCode 3530. Maximum Profit from Valid Topological Order in DAG (Hard)
 *
 * n nodes (n <= 22), DAG edges u -> v, score[i] <= 10^5. Process the nodes in a valid
 * topological order; the node at 1-based position p earns score * p. Return the maximum
 * total profit.
 *
 * Key idea: BITMASK DP over "which nodes are already placed".
 *  - If a set `mask` of nodes is already placed, the next node goes to position
 *    popcount(mask) + 1. The ORDER inside mask does not matter for the future, only the set.
 *  - dp[mask] = best profit for placing exactly the nodes of mask first.
 *  - Node v can be placed next only if all its parents are inside mask:
 *    (pre[v] & mask) == pre[v], where pre[v] is the bitmask of v's parents.
 *  - 2^22 = 4,194,304 states x 22 choices ~ 9.2 * 10^7 simple steps -> fits.
 *
 * Overflow check: the answer is at most 10^5 * (1 + 2 + ... + 22) = 10^5 * 253 = 2.53 * 10^7,
 * far below Integer.MAX_VALUE (~2.1 * 10^9), so int is safe here; no long needed.
 */
public class Solution {

    /**
     * Brute force: try EVERY valid topological order with backtracking and keep the best.
     *
     * Constraint math: with no edges every permutation is valid, so there are n! orders.
     * 22! ~ 1.1 * 10^21 orders, each costing up to 22 steps; at ~10^8 simple operations per
     * second that is hundreds of thousands of years -> Time Limit Exceeded. It is only usable
     * here because the stress tests keep n <= 8 (8! = 40,320).
     */
    public static int bruteForce(int n, int[][] edges, int[] score) {
        int[] pre = parents(n, edges);
        return dfs(0, 1, n, pre, score);
    }

    private static int dfs(int placed, int pos, int n, int[] pre, int[] score) {
        if (pos > n) return 0;
        int best = Integer.MIN_VALUE;
        for (int v = 0; v < n; v++) {
            if ((placed >> v & 1) == 0 && (pre[v] & placed) == pre[v]) {
                best = Math.max(best, score[v] * pos + dfs(placed | 1 << v, pos + 1, n, pre, score));
            }
        }
        return best;
    }

    /** Optimal: bitmask DP over placed sets. Time O(2^n * n), space O(2^n). */
    public static int optimal(int n, int[][] edges, int[] score) {
        int[] pre = parents(n, edges);
        int full = 1 << n;
        int[] dp = new int[full];
        Arrays.fill(dp, -1);           // -1 = this set can never be placed first
        dp[0] = 0;
        for (int mask = 0; mask < full; mask++) {
            if (dp[mask] < 0) continue;
            int pos = Integer.bitCount(mask) + 1;   // position of the NEXT node
            for (int v = 0; v < n; v++) {
                if ((mask >> v & 1) == 0 && (pre[v] & mask) == pre[v]) {
                    int next = mask | 1 << v;
                    dp[next] = Math.max(dp[next], dp[mask] + score[v] * pos);
                }
            }
        }
        return dp[full - 1];
    }

    /** pre[v] = bitmask of the parents of v (nodes that must come before v). */
    private static int[] parents(int n, int[][] edges) {
        int[] pre = new int[n];
        for (int[] e : edges) pre[e[1]] |= 1 << e[0];
        return pre;
    }

    /** The tempting WRONG greedy: always take the smallest available score next. */
    public static int greedySmallestFirst(int n, int[][] edges, int[] score) {
        int[] pre = parents(n, edges);
        int placed = 0, total = 0;
        for (int pos = 1; pos <= n; pos++) {
            int pick = -1;
            for (int v = 0; v < n; v++) {
                if ((placed >> v & 1) == 0 && (pre[v] & placed) == pre[v]
                        && (pick == -1 || score[v] < score[pick])) pick = v;
            }
            placed |= 1 << pick;
            total += score[pick] * pos;
        }
        return total;
    }

    // ------------------------------------------------------------------ tests
    private static int passed = 0;

    private static void check(String name, int got, int want) {
        if (got != want) throw new AssertionError(name + ": got " + got + ", want " + want);
        passed++;
    }

    private static void both(String name, int n, int[][] edges, int[] score, int want) {
        check(name + " optimal", optimal(n, edges, score), want);
        if (n <= 9) check(name + " brute", bruteForce(n, edges, score), want);
    }

    public static void main(String[] args) {
        // Official examples
        both("example 1", 2, new int[][]{{0, 1}}, new int[]{2, 3}, 8);
        both("example 2", 3, new int[][]{{0, 1}, {0, 2}}, new int[]{1, 6, 3}, 25);

        // Hook / greedy trap: 0 (score 5) unlocks 1,2,3 (score 1); 4 (score 4) is free.
        int[][] hookE = {{0, 1}, {0, 2}, {0, 3}};
        int[] hookS = {5, 1, 1, 1, 4};
        both("hook", 5, hookE, hookS, 34);   // order 0,1,2,3,4 = 5+2+3+4+20
        check("greedy trap", greedySmallestFirst(5, hookE, hookS), 26); // 4,0,1,2,3 = 4+10+3+4+5
        System.out.println("Greedy smallest-first on hook case: 26 (Wrong Answer), optimal: 34");

        // Edge cases
        both("n = 1", 1, new int[][]{}, new int[]{7}, 7);
        both("n = 1 max", 1, new int[][]{}, new int[]{100000}, 100000);
        both("no edges sorted", 4, new int[][]{}, new int[]{1, 2, 3, 4}, 1 + 4 + 9 + 16);
        both("no edges reverse", 4, new int[][]{}, new int[]{4, 3, 2, 1}, 1 + 4 + 9 + 16);
        both("duplicates", 4, new int[][]{}, new int[]{5, 5, 5, 5}, 5 * 10);
        both("chain forces order", 4, new int[][]{{0, 1}, {1, 2}, {2, 3}}, new int[]{4, 3, 2, 1}, 4 + 6 + 6 + 4);
        both("reverse chain", 4, new int[][]{{3, 2}, {2, 1}, {1, 0}}, new int[]{4, 3, 2, 1}, 1 + 4 + 9 + 16);
        both("big parent first", 3, new int[][]{{0, 1}, {0, 2}}, new int[]{100000, 1, 1}, 100000 + 2 + 3);
        int[][] complete = new int[10][];
        int k = 0;
        for (int i = 0; i < 5; i++) for (int j = i + 1; j < 5; j++) complete[k++] = new int[]{i, j};
        both("complete DAG", 5, complete, new int[]{9, 1, 8, 2, 7}, 9 + 2 + 24 + 8 + 35);

        // Largest input: n = 22, all scores 10^5 (max answer), no edges and a full chain.
        int[] maxS = new int[22];
        Arrays.fill(maxS, 100000);
        long t0 = System.nanoTime();
        check("n=22 no edges", optimal(22, new int[][]{}, maxS), 100000 * 253);
        int[][] chain = new int[21][];
        for (int i = 0; i < 21; i++) chain[i] = new int[]{i, i + 1};
        check("n=22 chain", optimal(22, chain, maxS), 100000 * 253);
        int[] inc = new int[22];
        for (int i = 0; i < 22; i++) inc[i] = 100000 - i;
        int want = 0;
        for (int p = 1; p <= 22; p++) want += (100000 - 22 + p) * p;  // sorted ascending
        check("n=22 distinct", optimal(22, new int[][]{}, inc), want);
        System.out.printf("n = 22 cases: %.2f s total%n", (System.nanoTime() - t0) / 1e9);

        // Randomized stress tests: brute vs optimal on random DAGs, n <= 8
        Random rnd = new Random(3530);
        int stress = 600, greedyWrong = 0;
        for (int t = 0; t < stress; t++) {
            int n = 1 + rnd.nextInt(8);
            int[] perm = new int[n];
            for (int i = 0; i < n; i++) perm[i] = i;
            for (int i = n - 1; i > 0; i--) { int j = rnd.nextInt(i + 1); int x = perm[i]; perm[i] = perm[j]; perm[j] = x; }
            double p = rnd.nextDouble() * 0.6;
            List<int[]> es = new ArrayList<>();
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (rnd.nextDouble() < p) es.add(new int[]{perm[i], perm[j]});
            int[][] edges = es.toArray(new int[0][]);
            int[] score = new int[n];
            int maxV = rnd.nextBoolean() ? 5 : 100000;
            for (int i = 0; i < n; i++) score[i] = 1 + rnd.nextInt(maxV);
            int b = bruteForce(n, edges, score);
            check("stress " + t, optimal(n, edges, score), b);
            if (greedySmallestFirst(n, edges, score) != b) greedyWrong++;
        }
        System.out.println("Greedy was wrong on " + greedyWrong + " of " + stress + " random cases");
        System.out.println("ALL " + passed + " CHECKS PASSED (" + stress + " random stress tests)");
    }
}
