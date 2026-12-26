# 3842. Toggle Light Bulbs (Easy)

LeetCode Daily, 26 Dec 2026 · [Problem](https://leetcode.com/problems/toggle-light-bulbs/)

**Idea (parity switch board):** a bulb ends ON exactly when it is toggled an **odd** number of times.
Keep a `boolean[101]`, flip `on[b]` for every value, then sweep labels 1..100 once: the result comes out
already sorted, so no sort is needed.

- Time: O(n + 100)  ·  Space: O(100) = O(1)
- No overflow risk (labels ≤ 100, n ≤ 100), plain `int` is safe.
- Brute force keeps a `List` of lit bulbs and calls `contains`/`remove` (linear scans) per value, then sorts:
  ~10^4 ops here, fine, but O(n · k) — with n and labels up to 10^5 it would be ~10^10 ops → TLE.

`Solution.java` has `bruteForce` (List + contains/remove + sort), `optimal`, and a `main` with the official examples,
edge cases (single bulb, odd/even repeats, sorted/reverse-sorted, all 100 bulbs, labels 1 and 100) and 2000 random stress tests.

```
javac Solution.java && java Solution
```
