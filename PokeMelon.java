/**
 * Project: PokeMelon
 * Date: June 2026
 * Description: The main controller class that initializes game systems, manages the primary game loop, and handles user navigation through the various game menus

 * Method Descriptions:
 * main: Initializes all game engines and databases, handles file loading or new game setup, and executes the core gameplay loop

 * Each option of the main menu has its own class in the Menu folder:
 * 1. Catch wild pokemon & 2. Fight NPCs: BattleMenu
 * 3. Enter building: BuildingManager (in the Map folder)
 * 4. Take bus: BusMenu
 * 5. Manage party: PartyMenu
 * 6. Inventory: InventoryMenu
 * 7. Save game & 0. Exit game: SaveMenu
 * 8. Gift code: GiftCodeMenu
 **/


//import javax.swing.*;
//import java.awt.event.*;
import java.util.Scanner;

import Map.*;
import Menu.*;
import Engine.*;
import Player.Player;


class PokeMelon
{
	public static void main(String[] args) {

		// -------------------- FIELDS -------------------- //


		// setting fields & Engines
		Scanner scan = new Scanner(System.in);
		GameMap map = new GameMap ();

		DisplayMachine displayMachine = new DisplayMachine();
		NewGameEngine newGameEngine = new NewGameEngine();
		FileManager fileManager = new FileManager();
		SpawningMachine spawner = new SpawningMachine();

		// game fields
		Player player = new Player("PokeMelon");




		// -------------------- -------------------- G A M E P L A Y -------------------- -------------------- //




		// if save file does not exist => New Player
		if (!fileManager.checkSaveFile()) player = newGameEngine.startNewJourney(map);

		// if save file exists => load player from save file
		else
		{

			player = fileManager.loadGame(map);

			// if save file is damaged => ask to start a new game
			if (player == null)
			{
				if (!SaveMenu.keepDamagedSave(fileManager, scan)) return; // player chooses to exit
				player = newGameEngine.startNewJourney(map);
			}

		}


		// start the game loop
		while (true)
		{

			int gameChoice = -1;

			displayMachine.displayMainMenu(player);
			gameChoice = InputHelper.parseInt(scan.nextLine());

			if (gameChoice == MenuOption.MAIN_CATCH_WILD_POKEMON) BattleMenu.fightWildPokemon(player, displayMachine, scan, spawner);

			if (gameChoice == MenuOption.MAIN_FIGHT_NPCS) BattleMenu.fightNPCs(player, displayMachine, scan, spawner);

			if (gameChoice == MenuOption.MAIN_ENTER_BUILDING) BuildingManager.enterBuilding(player, displayMachine, scan);

			if (gameChoice == MenuOption.MAIN_TAKE_BUS) BusMenu.takeBus(player, displayMachine, map, scan);

			if (gameChoice == MenuOption.MAIN_MANAGE_PARTY) PartyMenu.manageParty(player, displayMachine, scan);

			if (gameChoice == MenuOption.MAIN_INVENTORY) InventoryMenu.displayInventory(player, displayMachine, scan);

			if (gameChoice == MenuOption.MAIN_SAVE_GAME) SaveMenu.saveGame(fileManager, player, scan);

			if (gameChoice == MenuOption.MAIN_GIFT_CODE) GiftCodeMenu.giftCode(player, displayMachine, scan);

			if (gameChoice == MenuOption.MAIN_EXIT_GAME && SaveMenu.confirmExit(fileManager, player, scan)) break;

		}

		scan.close();
		
	}

}
