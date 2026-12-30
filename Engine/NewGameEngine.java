/**
 * Project: PokeMelon
 * Date: June 2026
 * Description: this class handles the new game section (set player's name & set player's starter pokemom)

 * Method Descriptions:
 * startNewJourney: get player input for the player name, and triggers the starter selection process
 * chooseStarterPokemon: Provides a menu to select a starter, adds it to the player's party, initializes starting inventory/funds, and sets the player's initial world location
 **/


package Engine;

import java.util.*;

import Map.Area;
import Map.GameMap;
import Menu.MenuOption;
import Player.Player;
import Pokemon.*;


public class NewGameEngine 
{

    // -------------------- FIELDS -------------------- //


    private Scanner scan = new Scanner(System.in);
    private DisplayMachine displayMachine = new DisplayMachine();
    private Pokedex pokedex = Pokedex.getShared();


    // -------------------- OPERATIONS -------------------- //


    public Player startNewJourney(GameMap gameMap)
    {

        displayMachine.clearScreen();
        
        System.out.println("=========================================================\n");
        System.out.println(" 🌳 Hello there! Welcome to the world of POKEMELON!");
        System.out.println(" 👋 My name is 👨🥼🔬 PROFESSOR MELON 🍈");
        System.out.println("\n=========================================================\n");
        
        // 1. Get the Player's Name
        System.out.print(" First, tell me... what shall I call you?\n > ");
        String playerName = scan.nextLine().trim();
        
        if (playerName.isEmpty()) playerName = "Watermelon 🍉"; // Default name
        
        Player newPlayer = new Player(playerName);
        
        System.out.println("\n Ah, right! " + newPlayer.getName().toUpperCase() + "! Your very own legend is about to unfold! 🐉\n");
        System.out.print(" Press ENTER to continue...");
        scan.nextLine(); 
        
        // 2. Choose the Starter Pokemon
        chooseStarterPokemon(newPlayer, gameMap);
        
        // 3. Return the fully built player!
        return newPlayer;

    }


    // give the player everything that a new game starts with
    private static void giveStarterGifts(Player player, Pokemon starter, GameMap gameMap)
    {

        player.getParty().addPokemon(starter);

        // new player's area
        Area startingArea = gameMap.getArea("🏡 Kiwi Village");

        if (startingArea == null) startingArea = new Area("Kiwi Village", 8);
        player.setCurrentArea(startingArea);

        player.addMoney(10000); // add money
        player.getInventory().addItem(1, 10); // add potion
        player.getInventory().addItem(7, 10); // add pokeball

    }


    // create a new player without asking anything (the 2D version asks on its own screens)
    public static Player createPlayer(String name, int starterId, GameMap gameMap, Pokedex pokedex)
    {

        Player player = new Player(name.trim().isEmpty() ? "Watermelon" : name.trim());
        giveStarterGifts(player, new Pokemon(pokedex, starterId, 5), gameMap);
        return player;

    }


    private void chooseStarterPokemon(Player player, GameMap gameMap)
    {

        while (true)
        {

            displayMachine.clearScreen();

            System.out.println("=========================================================");
            System.out.println(" 🎁 Choose your first partner Pokémon!");
            System.out.println("=========================================================\n");
            
            System.out.println("  [1] 🍃 BULBASAUR  (Grass)");
            System.out.println("  [2] 🔥 CHARMANDER (Fire)");
            System.out.println("  [3] 💧 SQUIRTLE   (Water)\n");
            System.out.print("> ");
            
            String choice = scan.nextLine().trim();
            Pokemon starter = null;
            
            if (choice.equals(String.valueOf(MenuOption.STARTER_BULBASAUR))) starter = new Pokemon(pokedex, 1, 5); 
            else if (choice.equals(String.valueOf(MenuOption.STARTER_CHARMANDER))) starter = new Pokemon(pokedex, 4, 5);
            else if (choice.equals(String.valueOf(MenuOption.STARTER_SQUIRTLE))) starter = new Pokemon(pokedex, 7, 5);
            else continue;
            
            giveStarterGifts(player, starter, gameMap);

            System.out.println("\n 🎉 You received " + starter.getName().toUpperCase() + "!");

            System.out.println("\n 🎁 New player gift:\n    🧧 10,000\n    🩹 Potion (x10)\n    🔴 Poké Ball (x10)\n");

            System.out.println(" Your epic journey will start in Kiwi Village 🏡\n");
            System.out.print(" Press ENTER to begin your journey...");
            scan.nextLine();
            
            break; // Exit the loop completely

        }

    }

}
