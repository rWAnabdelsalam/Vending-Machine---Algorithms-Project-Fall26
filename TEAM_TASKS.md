# Team Tasks (5 members)

Everyone owns one part, but **everyone must understand the whole project** because the TA can ask
anyone about anything. Before the discussion, each person explains their part to the others
(10 minutes each is enough), then go through the "everyone should know" list at the bottom.

---

## Member 1 — Greedy + menu
**Files:** `Greedy.java`, `Main.java`, `Utils.java`

- Explain how greedy picks the biggest coin first, and why we use `/` and `%` instead of a loop
  that subtracts one coin at a time.
- Explain why greedy can return `null` (example: amount 30 with the default coins).
- Walk through the menu and how input is checked (`readInt` keeps asking until it gets a number).

**Possible TA questions**
- What is the time complexity of greedy? → O(k). Plus O(k log k) if the coins need sorting.
- Is greedy always optimal? → No, only for canonical coin systems.
- What happens if the user types letters, or pays less than the price?

---

## Member 2 — DP table + bonus 2 (step-by-step table)
**Files:** `DP.java` (`fillTable`), `Visualizer.java`

- Explain what `best[x]` means and the recurrence `best[x] = min(best[x - c] + 1)`.
- Explain the base case `best[0] = 0` and why we use `INF` (and why not `Integer.MAX_VALUE`:
  `MAX_VALUE + 1` overflows to a negative number).
- Bonus 2: run menu option 5 with 150 and explain each step out loud. Show which coins
  were tried, which one became the new best, and how the table grows.
- Explain why the visualizer only shows multiples of 25 (gcd of the coins): every other amount is impossible.

**Possible TA questions**
- Why is this DP and not just recursion? → Overlapping subproblems + optimal substructure;
  each `best[x]` is computed once and reused.
- Time and space? → O(n·k) time, O(n) space.
- Why is it called pseudo-polynomial?
- Why do we fill from small amounts to big ones? → `best[x]` needs `best[x - c]`, which is smaller, so it must be ready first.

---

## Member 3 — Rebuilding the solution
**File:** `DP.java` (`rebuild`, `makeChange`)

- Explain the `last[]` array: it stores the coin that gave the best value for each amount.
- Explain the loop that walks back from the amount to 0.
- Show that the rebuilt coins really add up to the amount (`expectSum` in `Tests.java`).

**Possible TA questions**
- Can we rebuild the answer using only `best[]`? → Yes: at amount x, find a coin c with
  `best[x - c] == best[x] - 1`. Storing `last[]` just makes it faster and easier.
- What is the time of rebuilding? → O(number of coins in the answer), at most O(n).
- Can there be more than one optimal answer? → Yes, we return the first one we found.

---

## Member 4 — Counterexample + tests
**Files:** `Checker.java`, `Tests.java`

- Explain how the checker fills ONE DP table and then compares greedy for every amount.
- Present the counterexamples (menu option 2):
  - `{25, 50, 100, 200, 250, ...}` amount 400 → greedy 3 coins, DP 2 coins
  - `{25, 50, 100, 120, ...}` amount 125 → greedy gets stuck, DP 100 + 25
  - `{1, 3, 4}` amount 6 → greedy 4+1+1, DP 3+3
- Explain why the default coins are fine: each coin divides the next bigger one
  (25 | 50 | 100 | 500 | 1000 | 2000), so using a big coin never hurts.
- Run the tests and explain a couple of them.

**Possible TA questions**
- What is a canonical coin system?
- Why can't we prove greedy is correct just by testing? → Testing up to a limit only shows it for those
  amounts. (Known result by Kozen and Zaks: for a coin system that has a 1 coin, if there is a
  counterexample, there is one below the sum of the two biggest coins, so checking up to there is enough.)

---

## Member 5 — Timing experiment + bonus 1 (limited stock)
**Files:** `Timing.java`, `LimitedDP.java`, the limited-stock part of `Main.java`

- Explain how we time with `System.nanoTime()`, why we repeat greedy many times
  (it's too fast to measure once), and why we warm up the JVM first.
- Show the results table and the graph from `results.csv`. Explain the "ns per cell" column:
  if it stays about the same, DP really is O(n·k).
- Bonus 1: explain the limited-stock DP (2D table, `take[i][x]`) and why `t` never goes above the stock.
- Demo with menu option 4: refill with two 25s, no 50s, one 100. Ask for 150 change → 100 + 25 + 25.
  Ask again → the machine is empty, so it prints EXACT CHANGE ONLY.
- Show that the stock goes down after every sale.

**Possible TA questions**
- Why aren't the times exactly linear? → JVM warm-up, garbage collection, CPU cache, other programs.
- Why does greedy time not grow with the amount?
- Why does the limited version need a 2D table? → Because using a coin changes how many are left,
  so `best[x]` alone doesn't know which coins are still available.
- What's the complexity of the limited version? → O(n·S) time, S = total coins in stock; O(n·k) space.

---

## Everyone should know
1. What greedy does and its complexity, O(k).
2. The DP recurrence, base case and complexity, O(n·k) time and O(n) space.
3. One counterexample by heart: coins with 200 and 250, amount 400.
4. How the solution is rebuilt from `last[]`.
5. Both bonuses: limited stock (EXACT CHANGE ONLY) and the step-by-step table.
6. What the timing experiment showed and if it matched the theory.
7. Final answer to the company: greedy works for today's coins, but DP is the safe choice
   because it is always optimal for any coin system.
