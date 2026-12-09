/**
 * Simple tests with answers we worked out by hand.
 * Run it with:  java -cp out Tests
 */
public class Tests {

    static int passed = 0;
    static int failed = 0;

    /** Compares the number of coins we got with the number we expect (-1 = no solution). */
    static void expect(String name, int[] used, int want) {
        int got = (used == null) ? -1 : Utils.total(used);
        if (got == want) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name + "  (expected " + want + ", got " + got + ")");
        }
    }

    /** Checks the coins in a solution really add up to the amount. */
    static void expectSum(String name, int[] coins, int[] used, int amt) {
        int sum = 0;
        for (int i = 0; i < coins.length; i++) {
            sum += coins[i] * used[i];
        }
        if (sum == amt) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name + "  (coins add up to " + sum + ", not " + amt + ")");
        }
    }

    /** Passes if ok is true. */
    static void expectTrue(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    public static void main(String[] args) {
        int[] egp = {25, 50, 100, 500, 1000, 2000};
        int[] small = {1, 3, 4};
        int[] bad = {25, 50, 100, 200, 250, 500, 1000, 2000};

        // default coins: greedy and DP should agree
        expect("greedy 0", Greedy.makeChange(egp, 0), 0);
        expect("greedy 175 = 100+50+25", Greedy.makeChange(egp, 175), 3);
        expect("dp 175", DP.makeChange(egp, 175), 3);
        expect("dp 3875", DP.makeChange(egp, 3875), 8);
        expect("amount 30 is impossible (greedy)", Greedy.makeChange(egp, 30), -1);
        expect("amount 30 is impossible (dp)", DP.makeChange(egp, 30), -1);

        // {1,3,4} and 6: greedy 4+1+1, DP 3+3
        expect("greedy {1,3,4} 6", Greedy.makeChange(small, 6), 3);
        expect("dp {1,3,4} 6", DP.makeChange(small, 6), 2);

        // with 200 and 250: greedy 250+100+50, DP 200+200
        expect("greedy 400 with 250 coin", Greedy.makeChange(bad, 400), 3);
        expect("dp 400 with 250 coin", DP.makeChange(bad, 400), 2);

        // the rebuilt DP solution must add up to the amount
        expectSum("dp rebuild sums to 400", bad, DP.makeChange(bad, 400), 400);
        expectSum("dp rebuild sums to 3875", egp, DP.makeChange(egp, 3875), 3875);

        // counterexample search
        int ce1 = Checker.findCounterExample(egp, 10000);
        int ce2 = Checker.findCounterExample(small, 100);
        expectTrue("default coins have no counterexample", ce1 == -1);
        expectTrue("{1,3,4} first counterexample is 6", ce2 == 6);

        // bonus: limited stock (default coins 25, 50, 100, 500, 1000, 2000)
        // no 50 coins left, so 150 must be 100 + 25 + 25 instead of 100 + 50
        int[] stock = {2, 0, 1, 0, 0, 0};
        int[] lim = LimitedDP.makeChange(egp, stock, 150);
        expect("limited dp 150 = 100+25+25", lim, 3);
        expectTrue("limited dp never uses more than the stock", lim[0] <= 2 && lim[1] == 0 && lim[2] <= 1);
        expectSum("limited dp sums to 150", egp, lim, 150);

        // only one 25 left: 150 is impossible -> "exact change only"
        expect("limited dp exact change only", LimitedDP.makeChange(egp, new int[] {1, 0, 1, 0, 0, 0}, 150), -1);
        expect("limited dp empty machine", LimitedDP.makeChange(egp, new int[6], 100), -1);
        expect("limited dp zero change", LimitedDP.makeChange(egp, new int[6], 0), 0);

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
