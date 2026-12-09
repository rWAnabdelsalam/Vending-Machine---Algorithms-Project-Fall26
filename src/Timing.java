import java.io.FileWriter;
import java.io.IOException;

/**
 * Measures the running time of greedy and DP for bigger and bigger amounts
 * and saves it to results.csv.
 *
 * Theory:
 *   Greedy = O(k)      -> time should stay almost the same when the amount grows
 *   DP     = O(n * k)  -> time should grow linearly with the amount n
 *
 * To check DP is linear we print "ns per cell" = time / (n * k).
 * If that number stays roughly constant, the experiment matches the theory.
 */
public class Timing {

    static final int GREEDY_REPS = 200000; // greedy is too fast to time once, so we repeat it
    static final int DP_REPS = 5;

    // we add the results here so Java can't decide the calls are useless and skip them
    static long junk = 0;

    /** Average time of one greedy call in nanoseconds. */
    static double timeGreedy(int[] coins, int amt) {
        long start = System.nanoTime();
        for (int r = 0; r < GREEDY_REPS; r++) {
            int[] res = Greedy.makeChange(coins, amt);
            if (res != null) {
                junk += res[0];
            }
        }
        long end = System.nanoTime();
        return (double) (end - start) / GREEDY_REPS;
    }

    /** Average time of one DP call (fill table + rebuild) in nanoseconds. */
    static double timeDP(int[] coins, int amt) {
        long start = System.nanoTime();
        for (int r = 0; r < DP_REPS; r++) {
            int[] res = DP.makeChange(coins, amt);
            if (res != null) {
                junk += res[0];
            }
        }
        long end = System.nanoTime();
        return (double) (end - start) / DP_REPS;
    }

    /** Runs the experiment and writes the CSV file. */
    public static void run(int[] coins) {
        // warm up so the JVM compiles the code first, otherwise the first rows look slow
        System.out.println("Warming up the JVM...");
        for (int i = 0; i < 3; i++) {
            timeGreedy(coins, 100000);
            timeDP(coins, 100000);
        }

        int[] amounts = {1000, 5000, 10000, 50000, 100000, 250000, 500000, 1000000, 2000000};
        int k = coins.length;
        String csv = "amount,coin_types,greedy_ns,dp_ms,dp_ns_per_cell\n";

        System.out.println();
        System.out.println("Growing the amount (k = " + k + " coin types)");
        System.out.println("    amount |  greedy (ns) |    DP (ms) | DP ns per cell (n*k)");
        System.out.println("  ---------+--------------+------------+---------------------");

        for (int i = 0; i < amounts.length; i++) {
            int n = amounts[i];
            double g = timeGreedy(coins, n);
            double d = timeDP(coins, n);
            double perCell = d / ((double) n * k);

            System.out.printf("  %8d | %12.1f | %10.3f | %8.3f%n", n, g, d / 1e6, perCell);
            csv += n + "," + k + "," + g + "," + (d / 1e6) + "," + perCell + "\n";
        }

        try {
            FileWriter fw = new FileWriter("results.csv");
            fw.write(csv);
            fw.close();
            System.out.println();
            System.out.println("Saved to results.csv (open it in Excel to draw the graphs).");
        } catch (IOException e) {
            System.out.println("Could not save results.csv: " + e.getMessage());
        }
    }
}
