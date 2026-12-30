package Map;

import java.util.Scanner;
import Engine.DisplayMachine;
import Player.Player;

public abstract class Building {

    public abstract void enter(Player player, DisplayMachine displayMachine, Scanner scan);

    protected static int parseInt(String inpuString) {
        // empty input (just pressing Enter) or a lonely "-" is not a number => invalid
        if (inpuString.isEmpty() || inpuString.equals("-")) return -1;

        int ans = 0;
        int coef = 1;

        for (int i = 0; i < inpuString.length(); i++) {
            char c = inpuString.charAt(i);
            if (i == 0 && c == '-') {
                coef *= -1;
            } else if ('0' <= c && c <= '9') {
                ans = ans * 10 + (c - '0');
            } else {
                System.out.println("parseInt Error: this string does not contain a valid int");
                return -1;
            }
        }

        return ans * coef;
    }

    protected static void waitForEnter(Scanner scan) {
        System.out.print("\nPress Enter to continue...");
        scan.nextLine();
    }
}
