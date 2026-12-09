/**
 * Greedy change making.
 *
 * Idea: always give the biggest coin that still fits, then repeat with what is left.
 * Time: O(k) where k = number of coin types (we use division instead of
 * subtracting one coin at a time).
 *
 * Greedy is fast but NOT always optimal. It depends on the coin system.
 * See Checker.java for counterexamples.
 */
public class Greedy {

    /**
     * Makes change for amt using the greedy rule.
     *
     * @param coins coin values sorted from small to big
     * @param amt   the amount of change in piasters
     * @return how many of each coin we used (same order as coins),
     *         or null if greedy got stuck and could not finish
     */
    public static int[] makeChange(int[] coins, int amt) {
        int[] used = new int[coins.length];
        int left = amt;

        // start from the biggest coin and go down
        for (int i = coins.length - 1; i >= 0; i--) {
            used[i] = left / coins[i];
            left = left % coins[i];
        }

        if (left != 0) {
            return null;
        }
        return used;
    }
}
