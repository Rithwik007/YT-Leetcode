# 3964. Minimum Lights to Illuminate a Road (Medium)

LeetCode Daily, 28 Dec 2026 · [Problem](https://leetcode.com/problems/minimum-lights-to-illuminate-a-road/)

**Idea (difference array + greedy):**
1. Mark what the existing bulbs already light with a difference array: `+1` at `max(0, i - v)`,
   `-1` at `min(n - 1, i + v) + 1`, then one prefix-sum pass. O(n) instead of painting every range cell by cell.
2. Scan left to right. At the first dark position `i`, put the new bulb at `i + 1` (one step ahead),
   so it lights `i, i + 1, i + 2`, and jump to `i + 3`.

- Time: O(n)  ·  Space: O(n)
- Clamp the range before indexing (`i - v` can be negative, `i + v` can reach 2n). Values stay under 2·10^5,
  so plain `int` is safe; the answer is at most ceil(n / 3).
- Brute force paints every range cell by cell (up to ~2·10^10 writes when every `lights[i] = n` → TLE)
  and tries every subset of new bulb positions (2^n).

`Solution.java` has `bruteForce`, `optimal`, and a `main` with the official examples, edge cases
(n = 1, all lit, v = n, overlaps, sorted / reverse sorted, n = 10^5) and 2000 random stress tests (2018 tests).

```
javac Solution.java && java Solution
```
