/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class handles option 8 of the main menu (gift codes)

 * Method Descriptions:
 * giftCode: Reads a code and shows the gift
 * redeem: Validates a code and grants rewards like money and items to the player
 **/


package Menu;

import java.util.Scanner;

import Engine.DisplayMachine;
import Player.Player;


public class GiftCodeMenu
{

	public static void giftCode (Player player, DisplayMachine inputDisplayMachine, Scanner scan)
	{

		System.out.print ("Enter giftcode: ");
		String giftcode = scan.nextLine();

		if (redeem(player, giftcode))
		{

			inputDisplayMachine.displayMainMenu(player);
			System.out.println("You've received x20 per each item & 100,000 PokeCoin🪙");
			InputHelper.waitForEnter(scan);

		}

	}

	// give the gift if the code is right (the 2D version uses this too). Return false if the code does not exist
	public static boolean redeem (Player player, String giftcode)
	{

		/*
		* GOITANTHUVIP: x20 of each items & 100,000 money
		*/

		if (!giftcode.equals("GOITANTHUVIP")) return false;

		// add items
		for (int i = 1; i <= 15; i++) player.getInventory().addItem(i, 20);

		// add money
		player.addMoney(100000);

		return true;

	}

}
