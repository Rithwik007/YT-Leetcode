# 1796. Second Largest Digit in a String (Easy)

LeetCode Daily, 2 Jan 2027 · [Problem](https://leetcode.com/problems/second-largest-digit-in-a-string/)

**Idea (one pass, two variables):**
Keep `first` (largest digit) and `second` (second largest, distinct), both starting at `-1`.
Skip letters. For each digit `d`:
- `d > first` → `second = first`, `first = d` (the old champion drops to second place)
- `first > d > second` → `second = d`
- `d == first` → ignore (the duplicate trap: `"abc1111"` must give `-1`, not `1`)

- Time: O(n) · Space: O(1)
- Brute force collects the digits, sorts them (O(n log n), O(n) space) and returns the first value
  below the max. With n ≤ 500 it does not TLE, but the naive `sorted.get(1)` gives a wrong answer
  on duplicates.
- No overflow risk here (digits are 0..9), so plain `int` is enough.

`Solution.java` has `bruteForce`, `optimal`, the buggy `sorted.get(1)` version (to prove the trap),
and a `main` with the 2 official examples, edge cases (one char, no digits, all equal, sorted /
reverse-sorted, second largest = 0, 500 chars) and 2000 brute-vs-optimal stress tests (2040 checks).

```
javac Solution.java && java Solution
```
