import java.util.Arrays;

/**
 * Compares greedy against DP to find where greedy goes wrong.
 *
 * A coin system is called "canonical" if greedy is optimal for every amount.
 * To check it we fill ONE DP table up to some limit, then run greedy on every
 * amount and compare. DP is always correct, so any difference is a counterexample.
 */
public class Checker {

    /**
     * Finds the smallest amount (1..limit) where greedy is not optimal.
     * "Not optimal" means greedy uses more coins than DP, or greedy gets stuck
     * while DP finds a solution.
     *
     * @return the bad amount, or -1 if greedy was fine for all of them
     */
    public static int findCounterExample(int[] coins, int limit) {
        int[] best = new int[limit + 1];
        int[] last = new int[limit + 1];
        DP.fillTable(coins, limit, best, last);

        for (int x = 1; x <= limit; x++) {
            if (best[x] == DP.INF) {
                continue; // nobody can make this amount, skip it
            }
            int[] g = Greedy.makeChange(coins, x);
            if (g == null || Utils.total(g) > best[x]) {
                return x;
            }
        }
        return -1;
    }

    /** Runs the check on one coin system and prints the result. */
    public static void check(int[] coins, int limit) {
        System.out.println("Coins: " + Arrays.toString(coins));
        int bad = findCounterExample(coins, limit);

        if (bad == -1) {
            System.out.println("  Greedy was optimal for every amount from 1 to " + limit + ".");
        } else {
            System.out.println("  Counterexample found! amount = " + bad);
            System.out.println("  Greedy: " + Utils.toText(coins, Greedy.makeChange(coins, bad)));
            System.out.println("  DP    : " + Utils.toText(coins, DP.makeChange(coins, bad)));
        }
        System.out.println();
    }

    /**
     * The demo we show the TA: the default system is fine,
     * but small changes to the coins break greedy.
     */
    public static void demo() {
        System.out.println("=== Greedy vs DP: counterexample demo ===");
        System.out.println();

        System.out.println("1) Default Egyptian coins:");
        check(new int[] {25, 50, 100, 500, 1000, 2000}, 10000);

        System.out.println("2) Company adds 200 and 250 piaster coins:");
        check(new int[] {25, 50, 100, 200, 250, 500, 1000, 2000}, 10000);

        System.out.println("3) Classic textbook example:");
        check(new int[] {1, 3, 4}, 100);

        System.out.println("4) Company adds a 120 piaster coin (greedy even gets stuck):");
        check(new int[] {25, 50, 100, 120, 500, 1000, 2000}, 10000);
    }
}
