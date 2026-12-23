# 2262. Total Appeal of A String (Hard)

LeetCode Daily, 23 Dec 2026 · [Problem](https://leetcode.com/problems/total-appeal-of-a-string/)

**Idea (contribution technique):** give each distinct letter's point only to its *first* occurrence in a substring.
Index `i` with letter `c` then scores in `(i - last[c]) * (n - i)` substrings. Sum these over one pass.

- Time: O(n)  ·  Space: O(1) (`int[26]`)
- Use `long`: with n = 10^5 the answer can reach ~1.3 × 10^11, well above `Integer.MAX_VALUE`.

`Solution.java` has `bruteForce` (O(n²), TLE), `optimal`, and a `main` with edge cases and 1000 random stress tests.

```
javac Solution.java && java Solution
```
