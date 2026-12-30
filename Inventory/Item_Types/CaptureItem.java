/**
 * Project: PokeMelon
 * Date: June 2026
 * Description: Manages the Pokémon capture mechanics. It utilizes the official core series capture formula to calculate success probability based on HP, catch rate, and the type of ball used

 * Method Descriptions:
 * CaptureItem: Constructor that maps Item IDs to their respective capture rate multipliers
 * getCaptureRate: Retrieves the multiplier associated with the item
 * use: Executes the capture process, including safety checks, the mathematical alpha/beta probability calculation, the 4-shake animation sequence, and transferring the Pokémon to the party or PC boxes upon success
**/


package Inventory.Item_Types;

import java.util.*;

import Engine.*;
import Inventory.*;
import Pokemon.*;


public class CaptureItem extends Item
{
    
    // -------------------- FIELDS -------------------- //
    

    private final double captureRate; // catch rate multiplier


    // -------------------- CONSTRUCTORS -------------------- //


    public CaptureItem (int inputId, String inputName, String inputDescription, int inputCategory)
    {

        super(inputId, inputName, inputDescription, inputCategory);
        
        if (inputId == 7) this.captureRate = 1;         // Poke Ball
        else if (inputId == 8) this.captureRate = 1.5;  // Great Ball
        else if (inputId == 9) this.captureRate = 2.0;  // Ultra Ball
        else if (inputId == 10) this.captureRate = 520; // Master Ball
        else this.captureRate = -1; // error value

    }

    public CaptureItem (CaptureItem inpuItem)
    {

        super(inpuItem);
        this.captureRate = inpuItem.getCaptureRate();

    }


    // -------------------- GETTERS -------------------- //


    public double getCaptureRate ()
    {
        return this.captureRate;
    }


    // -------------------- OPERATIONS -------------------- //


    // using item
    public boolean use (Battle battle, Pokemon wildPokemon, GameUI ui)
    {

        // if battle is not against wild pokemon, cannot use capture item
        if (!battle.getIsWildPokemon())
        {
            ui.itemRefused(this, wildPokemon, "Cannot use " + super.getName() + " on trainer's pokemon!");
            return false;
        }

        // if player is NOT in battle, cannot use capture item
        if (!battle.checkBattleStatus())
        {
            ui.itemRefused(this, wildPokemon, "Cannot use " + super.getName() + " because there is no target!");
            return false;
        }

        // if wild pokemon does not exist => cannot use capturing item on it
        if (wildPokemon == null)
        {
            ui.itemRefused(this, wildPokemon, "Wild Pokemon does not exist!");
            return false;
        }

        // if pokemon is fainted, cannot use capturing item on it
        if (wildPokemon.getHp() == 0)
        {
            ui.itemRefused(this, wildPokemon, "Cannot use " + super.getName() + " on " + wildPokemon.getName() + " because it is fainted!");
            return false;
        }

        

        // OTHERWISE => work on the catching process
        double alpha = ((3.0 * wildPokemon.getMaxHp() - 2.0 * wildPokemon.getHp()) * wildPokemon.getCatchRate() * this.captureRate) / (3.0 * wildPokemon.getMaxHp());

        boolean isGuaranteed = alpha >= 255; // the catch is guaranteed => the ball does not need to pass the 4 tests
        int shakes = 0;                      // number of tests that the ball has passed

        if (isGuaranteed) shakes = 4;

        else // the catch is not guaranteed => do the 4 shakes
        {

            Random ran = new Random();
            double beta = 65536 * Math.sqrt(Math.sqrt(alpha / 255.0)); // calculate constant beta

            // random a number 0 -> 65535. If it is < beta: the test passes and the ball shakes => move to the next shake
            // otherwise: the test fails and the ball is broken
            while (shakes < 4 && ran.nextInt(65536) < (int) beta) shakes++;

        }

        boolean isCaught = shakes == 4;

        boolean isInParty = !battle.getPlayer().getParty().isFull(); // is there a free place in the party?

        // PASS all 4 tests => Successfully catch pokemon => Add pokemon
        if (isCaught)
        {

            // if player's party is not full yet => add catched pokemon directly into player's party
            if (isInParty) battle.getPlayer().getParty().addPokemon(wildPokemon);

            // else => add catched pokemon into player's boxes
            else battle.getPlayer().getBoxes().addPokemon(wildPokemon);

            // the wild pokemon leaves the battle after adding it to player's team / boxes
            battle.setEnemyPokemon (null);
            battle.setCaught (true);

        }

        ui.ballThrown(this, wildPokemon, shakes, isCaught, isGuaranteed, isInParty);
        return true;

    }

}
