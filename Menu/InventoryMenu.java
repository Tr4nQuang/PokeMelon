/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class handles option 6 of the main menu (using items outside of battle)

 * Method Descriptions:
 * displayInventory: Handles item selection and usage on party Pokémon outside of combat
 **/


package Menu;

import java.util.Scanner;

import Engine.Battle;
import Engine.DisplayMachine;
import Player.*;
import Pokemon.Pokemon;


public class InventoryMenu
{

	public static void displayInventory (Player player, DisplayMachine inputDisplayMachine, Scanner scan)
	{

		int choice = -1;

		while (true)
		{

			inputDisplayMachine.displayInventoryMenu(player);
			choice = InputHelper.parseInt(scan.nextLine());

			if (choice > 0 && choice <= 15 && player.getInventory().getItemAmount(choice) > 0)
			{

				System.out.print("\n  Select Pokemon (1-" + player.getParty().getSize() + ") or 0 to cancel: ");
				int pokemonId = InputHelper.parseInt(scan.nextLine());

				if (pokemonId == MenuOption.BACK) continue; // Do nothing, go back to item selection

				else if (pokemonId > 0 && pokemonId <= player.getParty().getSize())
				{

					Pokemon p = player.getParty().getPokemon(pokemonId - 1);

					// if pokemon != null && successfully using item
					if (p != null && player.getInventory().getItem(choice).use(new Battle(player, new Trainer(null), false), p, scan))
					{
						player.getInventory().useItem(choice); // decrease amount of item by 1
					}

				}

			}

			else if (choice == MenuOption.BACK) break;

		}

	}

}
