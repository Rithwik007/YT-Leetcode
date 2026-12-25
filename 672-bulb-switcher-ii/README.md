# 672. Bulb Switcher II (Medium)

LeetCode Daily, 25 Dec 2026 · [Problem](https://leetcode.com/problems/bulb-switcher-ii/)

**Idea (parity masks + 3 bulbs):** flips commute and pressing a button twice cancels out, so only each button's
press count **parity** matters: 2^4 = 16 masks. A mask with `k` odd buttons is reachable with exactly `presses`
presses iff `k <= presses` and `presses - k` is even. The buttons repeat every 6 bulbs, and bulbs 1..3 decide the rest,
so only the first `min(n, 3)` bulbs matter. Count distinct statuses over the valid masks.

- Time: O(1)  ·  Space: O(1)
- Answers: `presses = 0` → 1; `n = 1` → 2; `n = 2` → 3 (one press) or 4; `n >= 3` → 4, 7, then 8 for 3+ presses.
- No overflow risk here (all counts ≤ 16), so plain `int` is safe.
- Brute force tries every press sequence: 4^presses ≈ 10^602 sequences for presses = 1000 → TLE.

`Solution.java` has `bruteForce` (all sequences + Set), `optimal`, and a `main` with the official examples, edge cases,
sorted/reverse sweeps, a large-n stability check, and 600 random stress tests.

```
javac Solution.java && java Solution
```
