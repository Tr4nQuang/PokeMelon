/**
 * Project: PokeMelon
 * Date: June 2026
 * Description: Manages the player's item storage system. It maintains an array of item counts indexed by Item ID, providing a centralized system for adding, consuming, and tracking the quantity of every item available in the game's database (Itemdex)

 * Method Descriptions:
 * Inventory: Default constructor and copy constructor for object duplication
 * getInventory: Returns the raw array of item counts
 * getItemAmount: Retrieves the current count of a specific item by its ID
 * getItem: Fetches an Item object definition from the Itemdex using an ID
 * addItem: Increments the count of a specific item by a given amount
 * useItem: Decrements the count of an item by one if the player has at least one in stock
 **/


package Inventory;

public class Inventory 
{
    
    // -------------------- FIELDS -------------------- //


    private int[] inventory = new int[new Itemdex().getItemdex().length]; // contains the amount of each item in the inventory (using index as itemId in itemdex)
    private Itemdex itemdex = new Itemdex();                              // dictionary of items


    // -------------------- CONSTRUCTORS -------------------- //


    // default constructor
    public Inventory ()
    {
        return;
    }

    // copying constructor
    public Inventory (Inventory inpuInventory)
    {  
        for (int i = 0; i < this.inventory.length; i++) this.inventory[i] = inpuInventory.getInventory()[i];
    }


    // -------------------- GETTERS -------------------- //


    public int[] getInventory ()
    {
        return this.inventory;
    }

    public int getItemAmount (int inputId)
    {
        return this.inventory[inputId];
    }

    public Item getItem (int inputId)
    {
        return this.itemdex.getItem(inputId);
    }


    // -------------------- OPERATIONS -------------------- //


    public void addItem (int inputId, int amount)
    {
        this.inventory[inputId] += amount;
    }

    public void useItem (int inputId)
    {

        // if player doesn't have any of that item => do nothing
        if (this.inventory[inputId] <= 0)
        {
            //System.out.println("You don't have any of this item");
            return;
        }

        this.inventory[inputId]--; // decrease amount by 1

    }

}
