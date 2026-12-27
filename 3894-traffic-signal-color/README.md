# 3894. Traffic Signal Color (Easy)

LeetCode Daily, 27 Dec 2026 · [Problem](https://leetcode.com/problems/traffic-signal-color/)

**Idea (boundary checks, in rule order):** `timer == 0` → Green, `timer == 30` → Orange,
`30 < timer <= 90` → Red, anything else → Invalid.
The traps are the edges: 30 is **Orange** (the Red range is strictly greater than 30), 90 is still **Red**,
91 and every value 1..29 are **Invalid**.

- Time: O(1)  ·  Space: O(1)
- No overflow risk (timer ≤ 1000), plain `int` is safe.
- Brute force lists every Red value (31..90) and scans it: ~60 checks here, fine, but a scan per query
  over a range of 10^9 with 10^5 queries would be ~10^14 ops → TLE. Two comparisons do it for any range size.

`Solution.java` has `bruteForce` (list scan), `optimal`, and a `main` with the official examples, every boundary
(0, 1, 29, 30, 31, 90, 91, 1000), an exhaustive sweep of 0..1000 and 2000 random stress tests (3012 tests).

```
javac Solution.java && java Solution
```
