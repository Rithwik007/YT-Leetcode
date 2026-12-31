# 1791. Find Center of Star Graph (Easy)

LeetCode Daily, 31 Dec 2026 · [Problem](https://leetcode.com/problems/find-center-of-star-graph/)

**Idea (first two edges share the center):**
The center touches every edge, and every leaf touches exactly one edge. So the only node that
`edges[0]` and `edges[1]` have in common is the center. Take `a = edges[0][0]`: if `a` is in
`edges[1]`, it is the center; otherwise `edges[0][1]` is.

- Time: O(1) · Space: O(1)
- Labels are at most 10^5, so plain `int` is safe; no `long` needed.
- Brute force tries every node as the center and scans all edges: n · (n − 1) ≈ 10^10 checks for
  n = 10^5 → TLE. Degree counting is O(n); the two-edge trick needs no loop at all.
- Trap: the center can be the first OR the second node of an edge, in any order.

`Solution.java` has `bruteForce`, `degreeCount`, `optimal`, and a `main` with the 2 official examples,
10 edge cases (n = 3 in every position, max/min label centers, sorted/reverse-sorted, n = 100000)
and 600 random stress tests (612 checks).

```
javac Solution.java && java Solution
```
