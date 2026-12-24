# 319. Bulb Switcher (Medium)

LeetCode Daily, 24 Dec 2026 · [Problem](https://leetcode.com/problems/bulb-switcher/)

**Idea (count divisors):** bulb `k` is toggled once for every divisor of `k`. Divisors come in pairs `(d, k/d)`,
so the count is odd only when `k` is a perfect square. Bulbs left on = perfect squares `<= n` = `floor(sqrt(n))`.

- Time: O(1)  ·  Space: O(1)
- Use `long` for `r * r`: `Math.sqrt` on a double is corrected by ±1, and `(r + 1) * (r + 1)` can pass `Integer.MAX_VALUE` near the top of the `int` range.
- Brute force simulates every round: ~n·ln(n) ≈ 2 × 10^10 toggles and a 1 GB `boolean[]` for n = 10^9 → TLE / MLE.

`Solution.java` has `bruteForce` (simulation), `optimal`, and a `main` with edge cases, every square boundary up to 10^9, and 1000 random stress tests.

```
javac Solution.java && java Solution
```
