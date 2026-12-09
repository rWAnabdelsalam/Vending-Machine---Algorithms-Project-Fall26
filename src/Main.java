import java.util.Scanner;

/**
 * The Smart Vending Machine - main menu.
 * All amounts are in piasters (100 piasters = 1 EGP).
 */
public class Main {

    static Scanner sc = new Scanner(System.in);
    static int[] coins = {25, 50, 100, 500, 1000, 2000};

    // bonus: how many of each coin the machine holds (same order as coins)
    static int[] stock = {10, 10, 10, 4, 2, 1};

    public static void main(String[] args) {
        System.out.println("=====================================");
        System.out.println("     THE SMART VENDING MACHINE");
        System.out.println("  Greedy vs Dynamic Programming");
        System.out.println("=====================================");

        int choice = -1;
        while (choice != 0) {
            System.out.println();
            System.out.println("Coins: 25, 50, 100, 500, 1000, 2000 (piasters)");
            System.out.println("1) Buy a snack (Greedy vs DP)");
            System.out.println("2) Greedy counterexample demo");
            System.out.println("3) Running time experiment");
            System.out.println("4) BONUS: limited coin stock");
            System.out.println("5) BONUS: watch the DP table fill step by step");
            System.out.println("0) Exit");
            choice = readInt("Choose: ");

            if (choice == 1) {
                buySnack();
            } else if (choice == 2) {
                Checker.demo();
            } else if (choice == 3) {
                Timing.run(coins);
            } else if (choice == 4) {
                limitedMenu();
            } else if (choice == 5) {
                int amt = readInt("Small amount (up to 300): ");
                if (amt < 0 || amt > 300) {
                    System.out.println("Please pick something between 0 and 300.");
                } else {
                    Visualizer.run(coins, amt, sc);
                }
            } else if (choice != 0) {
                System.out.println("Wrong choice, try again.");
            }
        }
        System.out.println("Bye!");
    }

    /** Asks for price and money paid. Returns the change, or -1 if the input is wrong. */
    static int askChange(int maxChange) {
        int price = readInt("Snack price (piasters): ");
        int paid = readInt("Money paid (piasters): ");
        if (price < 0 || paid < price) {
            System.out.println("Not enough money (or wrong input).");
            return -1;
        }
        int change = paid - price;
        if (change > maxChange) {
            System.out.println("That's too much change for one vending machine!");
            return -1;
        }
        System.out.println("Change = " + change + " piasters");
        return change;
    }

    /** Option 1: the student pays, the machine gives change with both algorithms. */
    static void buySnack() {
        int change = askChange(10000000);
        if (change == -1) {
            return;
        }

        int[] g = Greedy.makeChange(coins, change);
        int[] d = DP.makeChange(coins, change);
        System.out.println("  Greedy: " + Utils.toText(coins, g));
        System.out.println("  DP    : " + Utils.toText(coins, d));

        if (d == null) {
            System.out.println("  This amount can't be made with these coins.");
        } else if (g == null || Utils.total(g) > Utils.total(d)) {
            System.out.println("  Greedy is NOT optimal here.");
        } else {
            System.out.println("  Both are optimal.");
        }
    }

    // ---------------- BONUS: limited stock ----------------

    /** Option 4: a machine that only holds a fixed number of each coin. */
    static void limitedMenu() {
        String ch = "";
        while (!ch.equals("c")) {
            System.out.println();
            printStock();
            System.out.println("a) Buy a snack");
            System.out.println("b) Refill the machine (set the stock)");
            System.out.println("c) Back");
            System.out.print("Choose: ");
            ch = sc.nextLine().trim();

            if (ch.equals("a")) {
                limitedBuy();
            } else if (ch.equals("b")) {
                for (int i = 0; i < coins.length; i++) {
                    int s = readInt("  How many " + coins[i] + " coins? ");
                    stock[i] = (s < 0) ? 0 : s;
                }
            } else if (!ch.equals("c")) {
                System.out.println("Wrong choice.");
            }
        }
    }

    /** Gives change using only the coins in stock, then removes them from the machine. */
    static void limitedBuy() {
        int change = askChange(100000);
        if (change == -1) {
            return;
        }

        int[] d = LimitedDP.makeChange(coins, stock, change);
        if (d == null) {
            System.out.println("  *** EXACT CHANGE ONLY ***");
            System.out.println("  The machine doesn't have the coins for this change. Money returned.");
            return;
        }

        System.out.println("  DP gives: " + Utils.toText(coins, d));
        for (int i = 0; i < coins.length; i++) {
            stock[i] -= d[i];
        }
    }

    static void printStock() {
        System.out.print("Machine stock: ");
        for (int i = 0; i < coins.length; i++) {
            System.out.print(coins[i] + " x " + stock[i]);
            if (i < coins.length - 1) {
                System.out.print(",  ");
            }
        }
        System.out.println();
    }

    /** Reads a whole number, keeps asking until the user types a valid one. */
    static int readInt(String msg) {
        while (true) {
            System.out.print(msg);
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }
}
