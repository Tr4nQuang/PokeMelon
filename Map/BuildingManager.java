package Map;

import java.util.Scanner;

import Engine.DisplayMachine;
import Menu.MenuOption;
import Player.Player;

public class BuildingManager {

    public static void enterBuilding(Player player, DisplayMachine inputDisplayMachine, Scanner scan) {
        if (player.getCurrentArea() == null) {
            System.out.println("\n  Your current location is not set.");
            waitForEnter(scan);
            return;
        }

        String currentArea = player.getCurrentArea().getName();
        Building pokemonCentre = new PokemonCentre();
        Building gymTower = new GymTower();

        while (true) {
            inputDisplayMachine.displayBuildingMenu(currentArea);
            int choice = parseInt(scan.nextLine());

            if (choice == MenuOption.BUILDING_POKEMON_CENTRE) {
                pokemonCentre.enter(player, inputDisplayMachine, scan);
            } else if (choice == MenuOption.BUILDING_GYM_TOWER && currentArea.equalsIgnoreCase("🏙️ Fruit City")) {
                gymTower.enter(player, inputDisplayMachine, scan);
            } else if (choice == MenuOption.BACK) {
                break;
            }
        }
    }

    private static int parseInt(String inpuString) {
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

    private static void waitForEnter(Scanner scan) {
        System.out.print("\nPress Enter to continue...");
        scan.nextLine();
    }
}
