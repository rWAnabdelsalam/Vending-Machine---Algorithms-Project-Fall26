import java.util.Scanner;

/**
 * BONUS: shows the DP table filling up step by step for a small amount.
 *
 * It runs the same loop as DP.fillTable, but after each amount it prints
 * which coins it tried, which one won, and the table so far.
 * Press Enter for the next step, or type "a" to auto-play to the end.
 */
public class Visualizer {

    static boolean auto = false;

    public static void run(int[] coins, int amt, Scanner sc) {
        auto = false;
        int step = gcdOfCoins(coins);

        System.out.println();
        System.out.println("Coins: " + coinList(coins) + "   Amount: " + amt);
        System.out.println("best[x] = min coins for x,  last[x] = coin used last,  ? = not filled yet");
        if (step > 1) {
            System.out.println("Every coin is a multiple of " + step + ", so other amounts can never be made.");
            System.out.println("They are still filled (as impossible) but we only show multiples of " + step + ".");
        }

        int[] best = new int[amt + 1];
        int[] last = new int[amt + 1];
        best[0] = 0;
        last[0] = -1;

        System.out.println();
        System.out.println("Step 0: best[0] = 0, zero coins make zero piasters.");
        printRows(coins, best, last, amt, step, 0);
        waitForUser(sc);

        int stepNo = 1;
        for (int x = 1; x <= amt; x++) {
            best[x] = DP.INF;
            last[x] = -1;
            boolean show = (x % step == 0);

            if (show) {
                System.out.println("Step " + stepNo + ": filling best[" + x + "]");
            }

            boolean skipped = false;
            for (int i = 0; i < coins.length; i++) {
                int c = coins[i];
                if (c > x) {
                    skipped = true;
                    continue;
                }
                if (best[x - c] == DP.INF) {
                    if (show) {
                        System.out.println("  coin " + c + ": best[" + (x - c) + "] is impossible, skip");
                    }
                    continue;
                }

                int cand = best[x - c] + 1;
                String note = "";
                if (cand < best[x]) {
                    best[x] = cand;
                    last[x] = i;
                    note = "   <- new best";
                }
                if (show) {
                    System.out.println("  coin " + c + ": best[" + (x - c) + "] + 1 = " + cand + note);
                }
            }

            if (show) {
                if (skipped) {
                    System.out.println("  (coins bigger than " + x + " don't fit)");
                }
                if (best[x] == DP.INF) {
                    System.out.println("  => " + x + " can't be made");
                } else {
                    System.out.println("  => best[" + x + "] = " + best[x] + ", last coin = " + coins[last[x]]);
                }
                printRows(coins, best, last, amt, step, x);
                waitForUser(sc);
                stepNo++;
            }
        }

        // the table is full, now rebuild the answer by walking back
        System.out.println("Table is full! Now we rebuild the coins using last[]:");
        if (best[amt] == DP.INF) {
            System.out.println("  " + amt + " can't be made with these coins.");
            return;
        }
        int x = amt;
        String path = "  " + x;
        while (x > 0) {
            int c = coins[last[x]];
            x = x - c;
            path += " --(" + c + ")--> " + x;
        }
        System.out.println(path);
        System.out.println("  Answer: " + Utils.toText(coins, DP.rebuild(coins, last, amt)));
    }

    /** Prints the three table rows, filled up to amount cur. The current cell gets [ ]. */
    static void printRows(int[] coins, int[] best, int[] last, int amt, int step, int cur) {
        String r1 = "  amount |";
        String r2 = "  best   |";
        String r3 = "  last   |";

        for (int x = 0; x <= amt; x += step) {
            String b;
            String l;
            if (x > cur) {
                b = "?";
                l = "?";
            } else {
                b = (best[x] == DP.INF) ? "X" : String.valueOf(best[x]);
                l = (last[x] == -1) ? "-" : String.valueOf(coins[last[x]]);
            }
            if (x == cur) {
                b = "[" + b + "]";
                l = "[" + l + "]";
            }
            r1 += String.format("%6d", x);
            r2 += String.format("%6s", b);
            r3 += String.format("%6s", l);
        }

        System.out.println();
        System.out.println(r1);
        System.out.println(r2);
        System.out.println(r3);
        System.out.println();
    }

    /** Waits for Enter, unless auto-play is on (then it just pauses a bit). */
    static void waitForUser(Scanner sc) {
        if (auto) {
            try {
                Thread.sleep(600);
            } catch (InterruptedException e) {
                // ignore
            }
            return;
        }
        System.out.print("[Enter] next step   [a] auto-play: ");
        String in = sc.nextLine().trim();
        if (in.equals("a")) {
            auto = true;
        }
        System.out.println();
    }

    /** Greatest common divisor of all coins (25 for the default coins). */
    static int gcdOfCoins(int[] coins) {
        int g = coins[0];
        for (int i = 1; i < coins.length; i++) {
            int a = g;
            int b = coins[i];
            while (b != 0) {
                int t = a % b;
                a = b;
                b = t;
            }
            g = a;
        }
        return g;
    }

    static String coinList(int[] coins) {
        String s = "";
        for (int i = 0; i < coins.length; i++) {
            if (i > 0) {
                s += ", ";
            }
            s += coins[i];
        }
        return s;
    }
}
