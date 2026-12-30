/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class handles option 5 of the main menu (managing the party)

 * Method Descriptions:
 * manageParty: Provides an interface for viewing Pokémon stats and reordering the party sequence
 * changeMoves: Lets the player teach a Pokémon any move that it has unlocked
 **/


package Menu;

import java.util.Scanner;

import Engine.DisplayMachine;
import Move.Move;
import Player.Player;
import Pokemon.Pokemon;


public class PartyMenu
{

	public static void manageParty (Player player, DisplayMachine inputDisplayMachine, Scanner scan)
	{

		int choice = -1;

		while (true)
		{

			inputDisplayMachine.displayManagePartyMenu(player);
			choice = InputHelper.parseInt(scan.nextLine());

			if (choice == MenuOption.PARTY_VIEW_DETAILS) // Display full detail of pokemon
			{

				// view Pokemon details
				System.out.print("\n  Select Pokemon (1-" + player.getParty().getSize() + "): ");
				int pokemonId = InputHelper.parseInt(scan.nextLine());

				if (pokemonId > 0 && pokemonId <= player.getParty().getSize())
				{

					Pokemon p = player.getParty().getPokemon(pokemonId - 1);
					if (p != null)
					{

						inputDisplayMachine.clearScreen();
						String detailBorder = "==========================================================";
						System.out.println(detailBorder);
						System.out.println("           " + p);  // display pokemon's information
						System.out.println();
						System.out.println(detailBorder);
						System.out.println();
						p.displayMoveActivated();               // display activated moves
						System.out.println();
						System.out.println(detailBorder);
						System.out.println();
						p.displayMoveList();                    // display possible moves
						System.out.println();
						System.out.println(detailBorder);
						InputHelper.waitForEnter(scan);

					}

				}

			}

			else if (choice == MenuOption.PARTY_MOVE_POKEMON) // Move pokemon
			{

				// Move Pokemon in party
				System.out.print("\n  Select Pokemon to move (1-" + player.getParty().getSize() + "): ");
				int fromId = InputHelper.parseInt(scan.nextLine());

				if (fromId > 0 && fromId <= player.getParty().getSize()) // only move when fromId is valid
				{

					System.out.print("  Select new position (1-6): ");
					int toId = InputHelper.parseInt(scan.nextLine());

					if (toId > 0 && toId <= 6)
					{

						Pokemon[] party = player.getParty().getParty();
						Pokemon temp = party[fromId - 1];
						party[fromId - 1] = party[toId - 1];
						party[toId - 1] = temp;

						System.out.println("  Pokemon moved successfully!");
						player.getParty().pileUp (); // pile up the party to the front
						InputHelper.waitForEnter(scan);

					}

				}

			}

			else if (choice == MenuOption.PARTY_CHANGE_MOVES) // Change the moves of pokemon
			{

				System.out.print("\n  Select Pokemon (1-" + player.getParty().getSize() + "): ");
				int pokemonId = InputHelper.parseInt(scan.nextLine());

				if (pokemonId > 0 && pokemonId <= player.getParty().getSize())
				{
					changeMoves(player.getParty().getPokemon(pokemonId - 1), inputDisplayMachine, scan);
				}

			}

			else if (choice == MenuOption.BACK) break;

		}

	}


	// choose a move from the move list and put it into the activated moves
	public static void changeMoves (Pokemon pokemon, DisplayMachine inputDisplayMachine, Scanner scan)
	{

		while (true)
		{

			inputDisplayMachine.clearScreen();
			System.out.println("  " + pokemon.getName().toUpperCase() + " (Lv. " + pokemon.getLevel() + ")\n");
			pokemon.displayMoveActivated();
			System.out.println();
			pokemon.displayMoveList();

			System.out.print("\n  Select a move from the Move List to learn, or 0 to go back: ");
			int moveId = InputHelper.parseInt(scan.nextLine());

			if (moveId == MenuOption.BACK) return;
			if (moveId < 0 || moveId > pokemon.getMoveList().size()) continue; // invalid choice => ask again

			Move move = pokemon.getMoveList().get(moveId - 1);

			// all 4 places are used && the move is unlocked => ask which move will be replaced
			if (!pokemon.hasFreeMoveSlot() && move.getUnlockedLevel() <= pokemon.getLevel()) pokemon.replaceMove(move, scan);

			// otherwise => put it into an empty place (addMoveActivated displays a message if the level is not enough)
			else
			{
				pokemon.addMoveActivated(move);
				if (!pokemon.getMoveList().contains(move)) System.out.println("\n  " + pokemon.getName().toUpperCase() + " learned " + move.getName().toUpperCase() + "!");
				InputHelper.waitForEnter(scan);
			}

		}

	}

}
