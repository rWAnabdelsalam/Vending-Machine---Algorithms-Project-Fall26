/**
 * BONUS: change making when the machine holds a fixed number of each coin.
 *
 * The normal DP can use a coin as many times as it wants. Here it must never use
 * more coins than are in the machine, so we use a 2D table:
 *
 * best[i][x] = min coins to make x using only the first i coin types
 * take[i][x] = how many pieces of coin i-1 we took in that best answer
 *
 * Recurrence (c = coins[i-1], s = stock[i-1]):
 *   best[0][0] = 0, best[0][x] = INF for x > 0
 *   best[i][x] = min over t = 0..s (with t*c <= x) of ( best[i-1][x - t*c] + t )
 *
 * Because t never goes above s, the answer can never use more coins than the stock.
 *
 * Time:  O(n * S)  where S = total coins in stock (sum of all s)
 * Space: O(n * k)
 */
public class LimitedDP {

    /**
     * @param coins coin values sorted small to big
     * @param stock how many pieces of each coin the machine has
     * @param amt   amount of change
     * @return how many of each coin, or null if it can't be done with this stock
     */
    public static int[] makeChange(int[] coins, int[] stock, int amt) {
        int k = coins.length;
        int[][] best = new int[k + 1][amt + 1];
        int[][] take = new int[k + 1][amt + 1];

        // with zero coin types we can only make 0
        best[0][0] = 0;
        for (int x = 1; x <= amt; x++) {
            best[0][x] = DP.INF;
        }

        for (int i = 1; i <= k; i++) {
            int c = coins[i - 1];
            int s = stock[i - 1];

            for (int x = 0; x <= amt; x++) {
                best[i][x] = DP.INF;
                // try taking t pieces of this coin (never more than the stock)
                for (int t = 0; t <= s && t * c <= x; t++) {
                    int prev = best[i - 1][x - t * c];
                    if (prev != DP.INF && prev + t < best[i][x]) {
                        best[i][x] = prev + t;
                        take[i][x] = t;
                    }
                }
            }
        }

        if (best[k][amt] == DP.INF) {
            return null;
        }

        // rebuild: go from the last coin type back to the first
        int[] used = new int[k];
        int x = amt;
        for (int i = k; i >= 1; i--) {
            used[i - 1] = take[i][x];
            x = x - take[i][x] * coins[i - 1];
        }
        return used;
    }
}
