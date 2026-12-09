/**
 * Dynamic programming change making (unlimited coins).
 *
 * best[x] = the minimum number of coins needed to make amount x
 * last[x] = index of the coin we used last to reach x (used to rebuild the answer)
 *
 * Recurrence:
 *   best[0] = 0
 *   best[x] = min over every coin c <= x of ( best[x - c] + 1 )
 *
 * Time:  O(n * k)  n = amount, k = number of coin types
 * Space: O(n)
 * This is pseudo-polynomial because it depends on the value n, not on its number of digits.
 */
public class DP {

    // "infinity" = this amount can't be made. Not Integer.MAX_VALUE so that +1 does not overflow.
    public static final int INF = 999999999;

    /**
     * Fills the two tables best[] and last[] for every amount from 0 to amt.
     * Both arrays must have size amt + 1.
     */
    public static void fillTable(int[] coins, int amt, int[] best, int[] last) {
        best[0] = 0;
        last[0] = -1;

        for (int x = 1; x <= amt; x++) {
            best[x] = INF;
            last[x] = -1;

            // try every coin as the last coin
            for (int i = 0; i < coins.length; i++) {
                int c = coins[i];
                if (c <= x && best[x - c] != INF) {
                    if (best[x - c] + 1 < best[x]) {
                        best[x] = best[x - c] + 1;
                        last[x] = i;
                    }
                }
            }
        }
    }

    /**
     * Walks back from amt to 0 using last[] to find which coins were used.
     * This is the "reconstruct the solution" step.
     *
     * @return how many of each coin (same order as coins)
     */
    public static int[] rebuild(int[] coins, int[] last, int amt) {
        int[] used = new int[coins.length];
        int x = amt;

        while (x > 0) {
            int i = last[x];
            used[i]++;
            x = x - coins[i];
        }
        return used;
    }

    /**
     * Full DP solution: fill the table, then rebuild the coins.
     *
     * @return how many of each coin, or null if amt can't be made at all
     */
    public static int[] makeChange(int[] coins, int amt) {
        int[] best = new int[amt + 1];
        int[] last = new int[amt + 1];
        fillTable(coins, amt, best, last);

        if (best[amt] == INF) {
            return null;
        }
        return rebuild(coins, last, amt);
    }
}
