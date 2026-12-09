/**
 * Small helper methods shared by the other classes (counting and printing coins).
 */
public class Utils {

    /** Total number of coins in a solution. */
    public static int total(int[] used) {
        int sum = 0;
        for (int i = 0; i < used.length; i++) {
            sum += used[i];
        }
        return sum;
    }

    /** Turns a solution into text like "2 x 500 + 1 x 25  (3 coins)". */
    public static String toText(int[] coins, int[] used) {
        if (used == null) {
            return "no solution";
        }
        String s = "";
        // print big coins first, it reads nicer
        for (int i = coins.length - 1; i >= 0; i--) {
            if (used[i] > 0) {
                if (!s.equals("")) {
                    s += " + ";
                }
                s += used[i] + " x " + coins[i];
            }
        }
        if (s.equals("")) {
            s = "nothing";
        }
        int n = total(used);
        return s + "  (" + n + (n == 1 ? " coin)" : " coins)");
    }
}
