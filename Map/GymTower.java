package Map;

import java.util.Scanner;
import Engine.DisplayMachine;
import Player.Player;

public class GymTower extends Building {

    @Override
    public void enter(Player player, DisplayMachine displayMachine, Scanner scan) {
        System.out.println("\n  You step into the massive Gym Tower...");
        waitForEnter(scan);
    }
}
