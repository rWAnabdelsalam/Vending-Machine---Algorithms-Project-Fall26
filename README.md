# The Smart Vending Machine
Basics of Algorithms — Greedy Algorithms vs. Dynamic Programming

The machine has to give back change using as few coins as possible.
All amounts are in piasters (100 piasters = 1 EGP).
Default coins: `{25, 50, 100, 500, 1000, 2000}`.

## How to run

You need Java (JDK 8 or newer). From the `SmartVendingMachine` folder:

```bash
javac -d out src/*.java
```

```bash
java -cp out Main
```

Run the tests:

```bash
java -cp out Tests
```

## Files

| File | What it does |
|---|---|
| `src/Main.java` | The menu: buy a snack, run the demos, the limited-stock machine |
| `src/Greedy.java` | Greedy algorithm (biggest coin first) |
| `src/DP.java` | Dynamic programming: fills the table and rebuilds the coins |
| `src/Checker.java` | Compares greedy with DP and finds counterexamples |
| `src/Timing.java` | Running time experiment, saves `results.csv` |
| `src/LimitedDP.java` | Bonus: DP that never uses more coins than the machine holds |
| `src/Visualizer.java` | Bonus: shows the DP table filling up step by step |
| `src/Utils.java` | Small helpers (count coins, print a solution) |
| `src/Tests.java` | Test cases with answers worked out by hand |

## Requirement checklist

| Requirement | Where |
|---|---|
| Greedy algorithm | `Greedy.makeChange` |
| Dynamic programming algorithm | `DP.fillTable` + `DP.makeChange` |
| Greedy is not always correct, with a counterexample | `Checker.demo` (menu option 2) |
| Rebuild the actual coins from the DP table | `DP.rebuild` using the `last[]` array |
| Measure running time and compare to theory | `Timing.run` (menu option 3), writes `results.csv` |

| Bonus | Where |
|---|---|
| Limited stock: DP never uses more coins than are available, prints "exact change only" when it can't give change | `LimitedDP.makeChange` + `Main.limitedBuy` (menu option 4) |
| Visualize the DP table filling up step by step for a small amount | `Visualizer.run` (menu option 5) |

## The two algorithms

### Greedy
Take as many of the biggest coin as possible, then move to the next coin, and so on.

```
for each coin from biggest to smallest:
    used = left / coin
    left = left % coin
if left != 0: greedy failed
```

- Time: **O(k)**, k = number of coin types (does not depend on the amount, because we divide).
- Always fast, but only correct for some coin systems ("canonical" systems).

### Dynamic programming
`best[x]` = the smallest number of coins that makes amount `x`.

```
best[0] = 0
best[x] = min over all coins c <= x of ( best[x - c] + 1 )
```

While filling the table we also store `last[x]` = the coin that gave the best answer for `x`.
To rebuild the solution we start at the amount and keep subtracting `last[x]`:

```
x = amount
while x > 0:
    take coin last[x]
    x = x - last[x]
```

- Time: **O(n · k)**, n = amount. Space: **O(n)**.
- It is *pseudo-polynomial*: it grows with the value of n, not with the number of digits of n.
- Always optimal, for any coin system.

Small trace with coins `{25, 50, 100, 200, 250}` and amount 400:

| x | 0 | 25 | 50 | 100 | 200 | 250 | 400 |
|---|---|---|---|---|---|---|---|
| best[x] | 0 | 1 | 1 | 1 | 1 | 1 | 2 |
| last[x] | - | 25 | 50 | 100 | 200 | 250 | 200 |

Rebuild: 400 → (200) → 200 → (200) → 0, so the answer is 200 + 200.

## Why greedy can be wrong

For the default Egyptian coins greedy is always optimal (our checker tests every amount up to 10000
and finds no counterexample). That's because each coin divides the next bigger one
(25 | 50 | 100 | 500 | 1000 | 2000), so taking the biggest coin never hurts.

But if the company adds a **200** and a **250** piaster coin, change of **400**:

- Greedy: 250 + 100 + 50 = **3 coins**
- DP: 200 + 200 = **2 coins**

Even worse, if a **120** piaster coin is added, change of **125**:

- Greedy: 120, then 5 is left and no coin fits → **stuck, no change at all**
- DP: 100 + 25 = **2 coins**

The textbook example `{1, 3, 4}` with amount 6 also works: greedy 4+1+1, DP 3+3.

**Conclusion for the company:** with the current coins greedy is fine and faster,
but DP is the one to trust, because it stays correct if the coin system ever changes.

## Running time experiment

Menu option 3 runs greedy and DP for amounts from 1,000 to 2,000,000 with the default 6 coins
and saves the results to `results.csv`.

The column *ns per cell* = DP time / (n · k). If it stays about the same in every row,
the experiment matches the O(n · k) theory.

What we got on an Apple M-series laptop: *ns per cell* stayed around 0.6 to 0.7 for every amount,
so DP grows linearly with n. Greedy stayed around 10 ns no matter how big the amount was, as O(k) says.
Small jumps (like the 500,000 row) are normal noise: JVM warm-up, garbage collection, CPU cache,
other programs running.

To draw the graph, open `results.csv` in Excel or Google Sheets and make a line chart
of amount vs DP time.

## Bonus 1: limited stock

The machine holds a fixed number of each coin (menu option 4 shows the stock and lets you refill it).
The normal DP can use a coin as many times as it wants, so we changed it to a 2D table:

```
best[i][x] = min coins to make x using only the first i coin types
best[i][x] = min over t = 0..stock[i] of ( best[i-1][x - t*coin[i]] + t )
```

Since t never goes above `stock[i]`, the answer never uses more coins than are in the machine.
`take[i][x]` remembers t, and we rebuild from the last coin type back to the first.
After every sale the coins given are removed from the stock.
If the DP finds no answer, the machine prints **EXACT CHANGE ONLY** and returns the money.

Time is O(n · S) where S is the total number of coins in stock. Space is O(n · k).

Example: refill with two 25s, no 50s and one 100, then ask for 150 change.
The normal answer 100 + 50 is impossible, so DP gives 100 + 25 + 25.
Ask for 150 again: the machine is empty, so it prints "exact change only".

## Bonus 2: watching the DP table fill

Menu option 5 asks for a small amount (up to 300) and fills the table one amount at a time.
For each amount it prints every coin it tried, which one became the new best, and the table so far:

```
Step 3: filling best[75]
  coin 25: best[50] + 1 = 2   <- new best
  coin 50: best[25] + 1 = 2
  (coins bigger than 75 don't fit)
  => best[75] = 2, last coin = 25

  amount |     0    25    50    75   100
  best   |     0     1     1   [2]     ?
  last   |     -    25    50  [25]     ?
```

Press Enter for the next step, or type `a` to auto-play. At the end it shows how the coins
are rebuilt by walking back through `last[]`.
Since every coin is a multiple of 25, other amounts can never be made, so the table only shows multiples of 25.
