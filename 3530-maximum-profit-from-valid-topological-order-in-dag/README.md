# 3530. Maximum Profit from Valid Topological Order in DAG (Hard)

LeetCode Daily, 29 Dec 2026 · [Problem](https://leetcode.com/problems/maximum-profit-from-valid-topological-order-in-dag/)

**Idea (bitmask DP over placed sets):**
1. If a set `mask` of nodes is already placed, the next node always lands at position `popcount(mask) + 1`.
   Only the set matters, not the order inside it.
2. `dp[mask]` = best profit for placing exactly the nodes of `mask` first. Node `v` can go next only if all its
   parents are placed: `(pre[v] & mask) == pre[v]`. Then `dp[mask | 1 << v] = max(dp[mask] + score[v] * pos)`.

- Time: O(2^n · n) (about 9.2·10^7 steps for n = 22)  ·  Space: O(2^n) (4,194,304 ints = 16 MB)
- The answer is at most 10^5 · 253 = 2.53·10^7, so plain `int` is safe; no `long` needed.
- Brute force tries every topological order: with no edges that is n! = 22! ≈ 1.1·10^21 orders → TLE.
- Trap: the greedy "smallest available score first" is wrong (scores [5,1,1,1,4], edges 0→1,2,3: greedy 26, optimal 34).

`Solution.java` has `bruteForce`, `optimal`, and a `main` with the official examples, the greedy trap, edge cases
(n = 1, no edges, duplicates, chain, reverse chain, complete DAG, n = 22 with max scores) and 600 random stress tests (628 checks).

```
javac Solution.java && java Solution
```
