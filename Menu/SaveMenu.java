/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class handles saving (option 7 of the main menu), leaving the game (option 0) and damaged save files

 * Method Descriptions:
 * saveGame: Triggers the FileManager to persist the player's current game state to a file
 * keepDamagedSave: Asks what to do when the save file cannot be loaded, and keeps the damaged file under another name
 * confirmExit: Asks the player to save before leaving the game
 **/


package Menu;

import java.util.Scanner;

import Engine.FileManager;
import Player.Player;


public class SaveMenu
{

	public static void saveGame (FileManager fileManager, Player player, Scanner scan)
	{
		fileManager.saveGame(player);
		InputHelper.waitForEnter(scan);
	}


	// ask what to do with a damaged save file. Return true => start a new game, return false => exit the game
	public static boolean keepDamagedSave (FileManager fileManager, Scanner scan)
	{

		while (true)
		{

			System.out.println("\n  Your save file is damaged and cannot be loaded.");
			System.out.println("  [1] Start a new game (the damaged file will be kept under another name)");
			System.out.println("  [0] Exit without changing anything");
			System.out.print("> ");
			int choice = InputHelper.parseInt(scan.nextLine());

			if (choice == MenuOption.DAMAGED_SAVE_EXIT) return false;

			if (choice == MenuOption.DAMAGED_SAVE_NEW_GAME)
			{

				String newName = fileManager.keepDamagedSave();

				if (newName == null)
				{
					System.out.println("  The damaged file could not be renamed, so no new game was started.");
					return false;
				}

				System.out.println("  The damaged file is now called " + newName);
				InputHelper.waitForEnter(scan);
				return true;

			}

		}

	}




	// ask the player to save before leaving. Return true => leave the game, return false => go back to the main menu
	public static boolean confirmExit (FileManager fileManager, Player player, Scanner scan)
	{

		while (true)
		{

			System.out.println("\n  Save before leaving?");
			System.out.println("  [1] Save and exit");
			System.out.println("  [2] Exit without saving");
			System.out.println("  [0] Go back");
			System.out.print("> ");
			int choice = InputHelper.parseInt(scan.nextLine());

			if (choice == MenuOption.BACK) return false;
			if (choice == MenuOption.EXIT_WITHOUT_SAVING) return true;

			if (choice == MenuOption.EXIT_SAVE)
			{
				if (fileManager.saveGame(player)) return true; // only leave when the game is saved successfully
				InputHelper.waitForEnter(scan);
				return false;
			}

		}

	}

}
