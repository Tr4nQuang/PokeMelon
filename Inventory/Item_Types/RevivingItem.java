/**
 * Project: PokeMelon
 * Date: June 2026
 * Description: Manages item-based reviving mechanics (e.g., Revive, Max Revive). It maps item IDs to a percentage of Max HP restored upon revival and ensures that these items can only be used on fainted Pokémon

 * Method Descriptions:
 * RevivingItem: Constructor that sets the percentage of HP restoration based on the Item ID
 * getPercentHeal: Returns the percentage multiplier used for HP restoration upon revival
 * use: Executes the revival logic by verifying the Pokémon is fainted, restoring the calculated amount of HP, and providing user feedback
 **/


package Inventory.Item_Types;

import java.util.*;

import Inventory.*;
import Pokemon.*;
import Engine.*;


public class RevivingItem extends Item
{
    
    // -------------------- FIELDS -------------------- //


    private final int percentHeal; // percent of HP that revived pokemon will receive


    // -------------------- CONSTRUCTORS -------------------- //


    public RevivingItem (int inputId, String inputName, String inputDescription, int inputCategory)
    {

        super (inputId, inputName, inputDescription, inputCategory);

        if (inputId == 5) percentHeal = 50; // Revive
        else if (inputId == 6) percentHeal = 100; // Max Revive
        else percentHeal = -1; // error value

    }

    public RevivingItem (RevivingItem inpuItem)
    {

        super(inpuItem);
        this.percentHeal = inpuItem.getPercentHeal();

    }


    // -------------------- GETTERS -------------------- //


    public int getPercentHeal ()
    {
        return this.percentHeal;
    }


    // -------------------- OPERATIONS -------------------- //


    // using item
    @Override
    public boolean use (Battle battle, Pokemon playerPokemon, GameUI ui)
    {

        // if pokemon have not been fainted yet, cannot use revive item
        if (playerPokemon.getHp() > 0)
        {
            ui.itemRefused(this, playerPokemon, "Cannot use " + super.getName() + " on " + playerPokemon.getName() + " because it is not fainted!");
            return false;
        }

        // revive and heal pokemon
        playerPokemon.addHp (playerPokemon.getMaxHp() * percentHeal / 100);

        // display message
        ui.hpChanged(playerPokemon, true, 0, playerPokemon.getHp(), false);
        ui.itemUsed(this, playerPokemon, "Used " + super.getName() + " on " + playerPokemon.getName() + " to revive it and healed " + playerPokemon.getHp() + " HP!");
        return true;

    }

}
