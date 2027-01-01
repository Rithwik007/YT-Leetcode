# 278. First Bad Version (Easy)

LeetCode Daily, 1 Jan 2027 · [Problem](https://leetcode.com/problems/first-bad-version/)

**Idea (binary search on a good/bad boundary):**
`isBadVersion` answers look like `good, good, ..., good, BAD, BAD, ..., BAD`: sorted. So binary
search for the first `BAD`. If `mid` is bad, the answer is `mid` or to its left (`hi = mid`);
if it is good, the answer is to its right (`lo = mid + 1`). Stop when `lo == hi`.

- Time: O(log n), at most ~31 API calls for n = 2^31 − 1 · Space: O(1)
- **Overflow trap:** `n` can be 2,147,483,647 = `Integer.MAX_VALUE`, so `(lo + hi) / 2` can overflow
  `int` and go negative. Use `mid = lo + (hi - lo) / 2` (or do the sum in `long`).
- Brute force asks 1, 2, 3, ... in order: up to ~2.1 × 10^9 calls → TLE.

`Solution.java` has `bruteForce`, `optimal`, a simulated `isBadVersion` API that counts calls, and a
`main` with the 2 official examples, edge cases (n = 1, n = 2, bad at start/end, n = bad = 2^31 − 1,
a proof that `(lo + hi) / 2` goes negative), 600 brute-vs-optimal stress tests and 100 huge-n tests
(1333 checks).

```
javac Solution.java && java Solution
```
