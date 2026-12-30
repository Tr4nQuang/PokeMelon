/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Shows the messages of the rules in the terminal (text version of the game)

 * The moves, HP and effectiveness of a battle are not printed here, because BattleMenu already prints them after each turn

 * Method Descriptions:
 * waitForEnter: Pauses execution and waits for player input to proceed
 * The other methods are described in GameUI
 **/


package Engine;

import java.util.Scanner;

import Inventory.Item;
import Move.Move;
import Pokemon.Pokemon;


public class TextUI implements GameUI
{

    // -------------------- FIELDS -------------------- //


    private static final String[] BALL_ICONS = {"🔴", "🔵", "🟡", "🟣"};  // Poke Ball, Great Ball, Ultra Ball, Master Ball
    private static final int FIRST_BALL_ID = 7;                           // item id of the Poke Ball

    private Scanner scan;
    private DisplayMachine displayMachine = new DisplayMachine();


    // -------------------- CONSTRUCTORS -------------------- //


    public TextUI (Scanner inputScan)
    {
        this.scan = inputScan;
    }


    // -------------------- HELPERS -------------------- //


    private void waitForEnter ()
    {
        System.out.print("\nPress Enter to continue...");
        this.scan.nextLine();
    }


    // -------------------- GROWING -------------------- //


    @Override
    public void expGained (Battle battle, Pokemon pokemon, int amount)
    {
        this.displayMachine.displayFightingMenu(battle);
        System.out.printf ("\n%s gained %d EXP\n", pokemon.getName().toUpperCase(), amount);
        waitForEnter();
    }

    @Override
    public void evolutionStarted (Pokemon pokemon)
    {
        System.out.printf ("What? %s is evolving!\n", pokemon.getName().toUpperCase());
        System.out.println ("...");
        waitForEnter();
    }

    @Override
    public void evolved (Pokemon pokemon, int oldId, String oldName)
    {
        System.out.printf ("Congratulations! Your %s evolved into %s!\n", oldName.toUpperCase(), pokemon.getName().toUpperCase());
        waitForEnter();
    }

    @Override
    public void levelGained (Pokemon pokemon, int oldLevel, int[] statsBefore)
    {
        System.out.printf ("\n%s grew to level %d!\n\n", pokemon.getName().toUpperCase(), pokemon.getLevel()); // display level up message
        pokemon.displayStats(); // display new stats
        waitForEnter();
    }

    @Override
    public void moveLearned (Pokemon pokemon, Move move)
    {
        System.out.printf ("\n%s learned %s!\n", pokemon.getName().toUpperCase(), move.getName().toUpperCase());
        waitForEnter();
    }

    @Override
    public void chooseMoveToReplace (Pokemon pokemon, Move newMove)
    {
        pokemon.replaceMove(newMove, this.scan); // prints the moves and asks the player
    }


    // -------------------- ITEMS -------------------- //


    @Override
    public void itemUsed (Item item, Pokemon target, String text)
    {
        System.out.println ("\n" + text);
        item.waitForEnter(this.scan);
    }

    @Override
    public void itemRefused (Item item, Pokemon target, String text)
    {
        System.out.println ("\n⚠️ " + text);
        item.waitForEnter(this.scan);
    }

    @Override
    public void ballThrown (Item ball, Pokemon target, int shakes, boolean isCaught, boolean isGuaranteed, boolean isInParty)
    {

        // display each shake
        if (!isGuaranteed)
        {
            for (int test = 1; test <= shakes; test++)
            {
                System.out.printf (" %s *shake* (Check %d: PASS)\n", BALL_ICONS[ball.getId() - FIRST_BALL_ID], test);
            }
        }

        if (isCaught) System.out.printf("\n 🌟 CLICK! 🌟\n Gotcha! %s was successfully caught! 🎉\n\n", target.getName().toUpperCase());

        else
        {
            System.out.println (" 💨 " + BallMessage.getBreakFree(shakes));
            System.out.printf (" (Check %d: FAIL)\n", shakes + 1);
        }

        ball.waitForEnter(this.scan);

    }

}
