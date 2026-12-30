/**
 * Project: PokeMelon
 * Date: June 2026
 * Description: Manages health-restoring items (e.g., Potions). It maps specific item IDs to fixed HP restoration values and handles the application of health to a target Pokémon, including validation to ensure items are not used on fainted Pokémon or those already at full health

 * Method Descriptions:
 * HealingItem: Constructor that initializes the item's HP restoration value based on the Item ID
 * getHealAmount: Returns the constant HP restoration amount provided by this item
 * use: Executes the healing logic, checking for fainted or full-health status, applying the HP gain (clamped to Max HP), and providing feedback to the user
 **/


package Inventory.Item_Types;

import Inventory.*;

import java.util.Scanner;

import Engine.*;
import Pokemon.*;


public class HealingItem extends Item
{
    
    // -------------------- FIELDS -------------------- //
    

    private final int healAmount; // amount of HP that will be healed when item is used


    // -------------------- CONSTRUCTORS -------------------- //


    // default constructor
    public HealingItem (int inputId, String inputName, String inputDescription, int inputCategory)
    {

        super (inputId, inputName, inputDescription, inputCategory);
        
        if (inputId == 1) this.healAmount = 20; // Potion
        else if (inputId == 2) this.healAmount = 50; // Super Potion
        else if (inputId == 3) this.healAmount = 200; // Hyper Potion
        else if (inputId == 4) this.healAmount = 9999; // Max Potion
        else this.healAmount = -1; // error value

    }

    public HealingItem (HealingItem inpuItem)
    {

        super(inpuItem);
        this.healAmount = inpuItem.getHealAmount();

    }


    // -------------------- GETTERS -------------------- //


    public int getHealAmount ()
    {
        return this.healAmount;
    }


    // -------------------- OPERATIONS -------------------- //


    // using item
    @Override
    public boolean use (Battle battle, Pokemon playerPokemon, GameUI ui)
    {

        // if pokemon is fainted, cannot use healing item on it
        if (playerPokemon.getHp() == 0)
        {
            ui.itemRefused(this, playerPokemon, "Cannot use " + super.getName() + " on " + playerPokemon.getName() + " because it is fainted!");
            return false;
        }

        // if pokemon's hp is fulled, cannot use healing item on it
        if (playerPokemon.getHp() >= playerPokemon.getMaxHp())
        {
            ui.itemRefused(this, playerPokemon, "Cannot use " + super.getName() + " on " + playerPokemon.getName() + " because its HP is full!");
            return false;
        }

        // heal for pokemon
        int hpBeforeHeal = playerPokemon.getHp();
        playerPokemon.addHp (this.healAmount); // addHp adds this to the current HP, and stops at max HP
        int hpAfterHeal = playerPokemon.getHp();

        // display message
        ui.hpChanged(playerPokemon, true, hpBeforeHeal, hpAfterHeal, false);
        ui.itemUsed(this, playerPokemon, "Used " + super.getName() + " on " + playerPokemon.getName() + " and healed " + (hpAfterHeal - hpBeforeHeal) + " HP!");
        return true;

    }

}
