/**
 * Project: PokeMelon
 * Date: June 2026
 * Description: Manages the player's active team of up to six Pokémon, handling addition, removal, and maintenance of array order

 * Method Descriptions:
 * Party: Constructors for initializing an empty party, importing a list, or duplicating an existing party
 * getParty: Returns the raw array of Pokémon objects in the party
 * getPokemon: Retrieves a specific Pokémon by its array index
 * getSize: Returns the current number of Pokémon in the party
 * isFull: Returns a boolean indicating if the party has reached the six-member limit
 * display: Iterates through the party slots and prints summary details for all non-null Pokémon
 * pileUp: Reorganizes the party array to ensure all non-null slots are contiguous at the front
 * addPokemon: Appends a Pokémon to the first available slot in the party
 * removePokemon: Removes a Pokémon at a specific index and shifts the remaining array to maintain contiguity
 **/


package Player;

import java.util.*;

import Pokemon.*;


public class Party {
    
    // -------------------- FIELDS -------------------- //


    private Pokemon[] party;
    private int size;


    // -------------------- CONSTRUCTORS -------------------- //


    public Party ()
    {
        this.party = new Pokemon [6];
        this.size = 0;
    }

    // default constructor
    public Party (ArrayList<Pokemon> inputList)
    {

        // initialize its fields
        this.party = new Pokemon [6];
        this.size = 0;

        // assign pokemon to the party && increase the size by 1
        for (Pokemon p : inputList) party[size++] = p;

    }

    // constructor for copying
    public Party (Party inpuParty)
    {

        this.party = inpuParty.getParty();
        this.size = inpuParty.getSize();

    }


    // -------------------- GETTERS -------------------- //


    public Pokemon[] getParty ()
    {
        return this.party;
    }

    public Pokemon getPokemon (int inputIndex)
    {
        return this.party[inputIndex];
    }

    public int getSize ()
    {
        return this.size;
    }

    public boolean isFull ()
    {
        return this.size >= 6;
    }


    // -------------------- DISPLAY METHODS -------------------- //


    // display the entire party (general form)
    public void display ()
    {

        for (int i = 0; i < 6; i++)
        {
            if (party[i] != null) // if slot [i] is not empty => display it
            {
                System.out.print (i + 1 + ". ");
                party[i].displayGeneral();
            }
        }

    }


    // -------------------- OPERATIONS -------------------- //


    // is used to pile up the array to the front
    public void pileUp ()
    {

        for (int i = 1; i <= 5; i++)
        {
            for (int j = 0; j < 6 - i; j++)
            {
                if (party[j] == null)
                {
                    party[j] = party[j + 1];
                    party[j + 1] = null; 
                }
            }
        }
            
    }

    // is used to add pokemon to the party
    public void addPokemon (Pokemon inputPokemon)
    {

        // if the party is not full yet => add pokemon into it
        if (!isFull()) this.party[size++] = inputPokemon;

    }

    // is used to remove pokemon from the party
    public void removePokemon (int inputIndex)
    {

        // invalid index (index < 0 || index >= current size)
        if (inputIndex < 0 || inputIndex >= size) return;

        this.party[inputIndex] = null; // remove pokemon
        --this.size;
        pileUp(); // pile up the array to the front

    }

}
