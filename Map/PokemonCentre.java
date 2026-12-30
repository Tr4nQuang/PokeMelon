package Map;

import java.util.Scanner;
import Engine.DisplayMachine;
import Menu.MenuOption;
import Move.Move;
import Pokemon.Pokemon;
import Player.Player;

public class PokemonCentre extends Building {

    @Override
    public void enter(Player player, DisplayMachine displayMachine, Scanner scan) {
        int choice = -1;

        while (true) {
            displayMachine.displayPokemonCentreMenu();
            choice = parseInt(scan.nextLine());

            if (choice == MenuOption.CENTRE_HEAL_POKEMON) {
                System.out.println("Healing your Pokemon...");

                healParty(player);

                System.out.println("All your Pokemon have been fully healed!");
                waitForEnter(scan);
            } else if (choice == MenuOption.CENTRE_OPEN_BOXES) {
                openBoxes(player, displayMachine, scan);
            } else if (choice == MenuOption.BACK) {
                break;
            }
        }
    }

    // heal the HP and the PP of every Pokemon in the party (the 2D version uses this too)
    public static void healParty(Player player) {
        for (int i = 0; i < player.getParty().getSize(); i++) {
            Pokemon p = player.getParty().getPokemon(i);
            if (p != null) {
                p.setHp(p.getMaxHp());
                for (Move m : p.getMoveActivated()) {
                    if (m != null) {
                        m.setCurrentPP(m.getMaxPP());
                    }
                }
                for (Move m : p.getMoveList()) {
                    if (m != null) {
                        m.setCurrentPP(m.getMaxPP());
                    }
                }
            }
        }
    }

    private void openBoxes(Player player, DisplayMachine displayMachine, Scanner scan) {
        int choice = -1;

        while (true) {
            displayMachine.displayBoxesMenu(player);
            var boxes = player.getBoxes();
            var boxesList = boxes.getBoxes();
            choice = parseInt(scan.nextLine());

            if (choice == MenuOption.BOXES_MOVE_TO_PARTY) {
                if (boxesList.size() == 0) {
                    System.out.println("  No Pokemon in boxes!");
                    waitForEnter(scan);
                } else if (player.getParty().isFull()) {
                    System.out.println("  Your party is full!");
                    waitForEnter(scan);
                } else {
                    System.out.print("  Select Pokemon ID (1-" + boxesList.size() + "): ");
                    int pokemonId = parseInt(scan.nextLine());
                    if (pokemonId > 0 && pokemonId <= boxesList.size()) {
                        var p = boxesList.get(pokemonId - 1);
                        player.getParty().addPokemon(p);
                        boxes.removePokemon(p);
                        System.out.println("  " + p.getName() + " has been moved to your party!");
                        waitForEnter(scan);
                    }
                }
            } else if (choice == MenuOption.BOXES_STORE_POKEMON) {
                if (player.getParty().getSize() == 0) {
                    System.out.println("  Your party is empty!");
                    waitForEnter(scan);
                } else {
                    System.out.print("  Select Pokemon (1-" + player.getParty().getSize() + "): ");
                    int pokemonId = parseInt(scan.nextLine());
                    if (pokemonId > 0 && pokemonId <= player.getParty().getSize()) {
                        var p = player.getParty().getPokemon(pokemonId - 1);
                        if (p != null) {
                            boxes.addPokemon(p);
                            player.getParty().removePokemon(pokemonId - 1);
                            System.out.println("  " + p.getName() + " has been stored in your boxes!");
                            waitForEnter(scan);
                        }
                    }
                }
            } else if (choice == MenuOption.BACK) {
                break;
            }
        }
    }
}
