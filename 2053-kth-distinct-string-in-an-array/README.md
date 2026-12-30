# 2053. Kth Distinct String in an Array (Easy)

LeetCode Daily, 30 Dec 2026 · [Problem](https://leetcode.com/problems/kth-distinct-string-in-an-array/)

**Idea (HashMap count + second pass in original order):**
1. Pass 1: count every string with a `HashMap<String, Integer>`.
2. Pass 2: walk `arr` again in its original order; every string with count 1 is distinct, so do `k--`.
   When `k` hits 0, return that string. If the loop ends, return `""`.
   Walking `arr` (not the map) keeps the order of appearance; a plain `HashMap` has no order.

- Time: O(n · L) (L ≤ 5)  ·  Space: O(n · L)
- Counts are at most 1000, so plain `int` is safe; no `long` needed.
- Brute force counts each string by rescanning the whole array: n² comparisons. Fine for n ≤ 1000 (10^6),
  but quadratic: on 10^5 strings it would be 10^10 comparisons → TLE.
- Traps: "a" appearing three times is not distinct; prefixes like "ab" and "abc" are different strings; order is
  order of appearance, not alphabetical.

`Solution.java` has `bruteForce`, `optimal`, and a `main` with the 3 official examples, 11 edge cases
(n = 1, all duplicates, triple copies, sorted/reverse-sorted n = 1000, all-same n = 1000) and 600 random stress tests (614 checks).

```
javac Solution.java && java Solution
```
