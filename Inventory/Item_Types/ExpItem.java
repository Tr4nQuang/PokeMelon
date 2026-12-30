/**
 * Project: PokeMelon
 * Date: June 2026
 * Description: Manages experience-granting items (Exp. Candy). It maps specific item IDs to fixed experience values and handles the logic for applying EXP to a target Pokémon, including validation checks to ensure the item is not used on fainted Pokémon or during active battles
 
 * Method Descriptions:
 * ExpItem: Constructor that initializes the item's experience value based on the Item ID
 * getExpAmount: Returns the constant experience value provided by this item
 * use: Executes the item usage logic, applying the EXP to the target Pokémon, updating their growth, and enforcing battle/status restrictions
 **/


package Inventory.Item_Types;

import java.util.*;

import Inventory.Item;
import Inventory.Itemdex;
import Pokemon.*;
import Engine.Battle;


public class ExpItem extends Item
{
    
    // -------------------- FIELDS -------------------- //
    

    private final int expAmount; // amount of EXP that will be gained when item is used


    // -------------------- CONSTRUCTORS -------------------- //


    public ExpItem (int inputId, String inputName, String inputDescription, int inputCategory)
    {

        super (inputId, inputName, inputDescription, inputCategory);
        
        if (inputId == 11) this.expAmount = 100;        // Exp. Candy XS
        else if (inputId == 12) this.expAmount = 800;   // Exp. Candy S
        else if (inputId == 13) this.expAmount = 3000;  // Exp. Candy M
        else if (inputId == 14) this.expAmount = 10000; // Exp. Candy L
        else if (inputId == 15) this.expAmount = 30000; // Exp. Candy XL
        else this.expAmount = -1; // error value

    }

    public ExpItem (ExpItem inpuItem)
    {

        super(inpuItem);
        this.expAmount = inpuItem.getExpAmount();

    }


    // -------------------- GETTERS -------------------- //


    public int getExpAmount ()
    {
        return this.expAmount;
    }


    // -------------------- OPERATIONS -------------------- //

    // using item
    public boolean use (Battle battle, Pokemon playerPokemon, Scanner scan)
    {

        // if pokemon is fainted, cannot use exp item
        if (playerPokemon.getHp() == 0)
        {
            System.out.println ("\n⚠️ Cannot use " + super.getName() + " on " + playerPokemon.getName() + " because it is fainted!");
            waitForEnter(scan);
            return false;
        }

        // if pokemon is in battle, cannot use exp item
        if (battle.checkBattleStatus())
        {
            System.out.println ("\n⚠️ Cannot use " + super.getName() + " on " + playerPokemon.getName() + " because it is in battle!");
            waitForEnter(scan);
            return false;
        }

        // add exp to pokemon
        int expBefore = playerPokemon.getExp();
        playerPokemon.addExp(this.expAmount, scan);
        int expAfter = playerPokemon.getExp();

        // display message
        System.out.println ("\nUsed " + super.getName() + " on " + playerPokemon.getName() + " and gained " + (expAfter - expBefore) + " EXP!");
        waitForEnter(scan);
        return true;

    }

}
