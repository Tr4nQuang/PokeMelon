/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class handles option 8 of the main menu (gift codes)

 * Method Descriptions:
 * giftCode: Validates input codes to grant rewards like money and items to the player
 **/


package Menu;

import java.util.Scanner;

import Engine.DisplayMachine;
import Player.Player;


public class GiftCodeMenu
{

	public static void giftCode (Player player, DisplayMachine inputDisplayMachine, Scanner scan)
	{

		/*
		* GOITANTHUVIP: x20 of each items & 100,000 money
		*/

		System.out.print ("Enter giftcode: ");
		String giftcode = scan.nextLine();

		if (giftcode.equals("GOITANTHUVIP"))
		{

			// add items
			for (int i = 1; i <= 15; i++) player.getInventory().addItem(i, 20);

			// add money
			player.addMoney(100000);

			inputDisplayMachine.displayMainMenu(player);
			System.out.println("You've received x20 per each item & 100,000 PokeCoin🪙");
			InputHelper.waitForEnter(scan);

		}

	}

}
