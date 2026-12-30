/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class handles option 4 of the main menu (changing the area)

 * Method Descriptions:
 * takeBus: Manages map navigation and changing the player's current area
 **/


package Menu;

import java.util.Scanner;

import Engine.DisplayMachine;
import Map.Area;
import Map.GameMap;
import Player.Player;


public class BusMenu
{

	public static void takeBus (Player player, DisplayMachine inputDisplayMachine, GameMap inputGameMap, Scanner scan)
	{

		int choice = -1;

		while (true)
		{

			inputDisplayMachine.displayMapMenu(player);
			choice = InputHelper.parseInt(scan.nextLine());
			Area currentArea = player.getCurrentArea();

			if (currentArea == null) // current area is empty
			{
				System.out.println("\n  Your current location is not set.");
				InputHelper.waitForEnter(scan);
				break;
			}


			Area nextArea = null;
			String direction = ""; // for displaying message

			if (choice == MenuOption.BACK) break; // go back to main menu

			else if (choice == MenuOption.BUS_NORTH) // go to the North
			{
				nextArea = currentArea.north;
				direction = "north";
			}

			else if (choice == MenuOption.BUS_SOUTH) // go to the South
			{
				nextArea = currentArea.south;
				direction = "south";
			}

			else if (choice == MenuOption.BUS_WEST) // go to the West
			{
				nextArea = currentArea.west;
				direction = "west";
			}

			else if (choice == MenuOption.BUS_EAST) // go to the East
			{
				nextArea = currentArea.east;
				direction = "east";
			}

			else // invalid choice => ignore it and continue to get input
			{
				continue;
			}

			if (nextArea == null)
			{
				System.out.println("\n  You cannot go " + direction + " from " + currentArea.getName());
				InputHelper.waitForEnter(scan);
				continue;
			}

			player.setCurrentArea(nextArea);
			System.out.println("\n  You take the bus " + direction + " to " + nextArea.getName() + "!");
			InputHelper.waitForEnter(scan);
		
		}

	}

}
