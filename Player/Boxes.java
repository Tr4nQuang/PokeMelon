/**
 * Project: PokeMelon
 * Date: June 2026
 * Description: Manages the storage of caught Pokémon using an ArrayList and provides functionality for sorting the collection based on various attributes

 * Method Descriptions:
 * Boxes: Default constructor and copy constructor for object duplication
 * getBoxes: Returns the ArrayList of all stored Pokémon
 * getSize: Returns the total number of Pokémon in the storage
 * getPokemon: Retrieves a specific Pokémon by its index in the storage list
 * addPokemon: Appends a Pokémon object to the storage
 * removePokemon: Removes a specified Pokémon from the storage
 * sortList: Organizes the storage list based on a selected attribute such as ID, name, or stats, in either ascending or descending order
 **/


package Player;

import java.util.ArrayList;

import Menu.MenuOption;
import Engine.SortingMachine;
import Pokemon.Pokemon;

public class Boxes {
    
    // -------------------- FIELDS -------------------- //


    private ArrayList <Pokemon> boxes;                            // for storing pokemon that player catched
    private SortingMachine sortingMachine = new SortingMachine(); // create the SortingMachine object


    // -------------------- CONSTRUCTORS -------------------- //


    // default constructor
    public Boxes ()
    {
        boxes = new ArrayList<Pokemon>();
    }

    // copying constructor
    public Boxes (Boxes inputBoxes)
    {
        this.boxes = new ArrayList<>(inputBoxes.getBoxes());
    }


    // -------------------- GETTERS -------------------- //


    public ArrayList <Pokemon> getBoxes ()
    {
        return this.boxes;
    }

    public int getSize ()
    {
        return this.boxes.size();
    }

    public Pokemon getPokemon (int inputIndex)
    {
        return this.boxes.get(inputIndex);
    }


    // -------------------- OPERATION FEATURES -------------------- //


    // add pokemon into the storage
    public void addPokemon (Pokemon inputPokemon)
    {
        this.boxes.add(inputPokemon);
    }

    // remove pokemon from the storage
    public void removePokemon (Pokemon inputPokemon)
    {
        this.boxes.remove(inputPokemon);
    }

    // sort the list of pokemon
    public void sortList (int inputChoice, boolean isIncrease)
    {

        /*
        inputChoice
        1: Id
        2: Name
        3: Gen
        4: Rarity
        5: Level
        6: Hp
        7: Attack
        8: Defense
        9: Speed
        */

        if (inputChoice == MenuOption.SORT_BY_ID) sortingMachine.sortId(this.boxes, isIncrease);
        if (inputChoice == MenuOption.SORT_BY_NAME) sortingMachine.sortName(this.boxes, isIncrease);
        if (inputChoice == MenuOption.SORT_BY_GEN) sortingMachine.sortGen(this.boxes, isIncrease);
        if (inputChoice == MenuOption.SORT_BY_RARITY) sortingMachine.sortRarity(this.boxes, isIncrease);
        if (inputChoice == MenuOption.SORT_BY_LEVEL) sortingMachine.sortLevel(this.boxes, isIncrease);
        if (inputChoice == MenuOption.SORT_BY_HP) sortingMachine.sortHp(this.boxes, isIncrease);
        if (inputChoice == MenuOption.SORT_BY_ATTACK) sortingMachine.sortAtk(this.boxes, isIncrease);
        if (inputChoice == MenuOption.SORT_BY_DEFENSE) sortingMachine.sortDfs(this.boxes, isIncrease);
        if (inputChoice == MenuOption.SORT_BY_SPEED) sortingMachine.sortSpd(this.boxes, isIncrease);

    }

}
