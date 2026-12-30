/**
 * Project: PokeMelon
 * Date: June 2026
 * Description: Serves as the central database for all items in the game by loading item definitions from a JSON file

 * Method Descriptions:
 * Itemdex: Constructor that reads item_dataBase.json and populates the itemdex array based on item categories
 * getSize: Returns the total number of items loaded into the database
 * getItem: Retrieves a specific Item object by its unique ID
 * getItemdex: Returns the full array of all loaded items
 **/


package Inventory;

import Engine.JsonLoader;
import Inventory.Item_Types.CaptureItem;
import Inventory.Item_Types.ExpItem;
import Inventory.Item_Types.HealingItem;
import Inventory.Item_Types.RevivingItem;


public class Itemdex 
{
    
    // -------------------- FIELDS -------------------- //


    private Item[] itemdex = new Item[16]; // dictionary of all items in the game (index = id of item)
    private int size = 0;                  // number of real items in the itemdex


    // -------------------- JSON DATA -------------------- //


    // one entry of item_dataBase.json (field names must be the same as the names in the file)
    private static class ItemData
    {
        int id;
        String name;
        String description;
        int category;
    }


    // -------------------- CONSTRUCTORS -------------------- //


    public Itemdex ()
    {

        // read every item from the data base file
        ItemData[] items = JsonLoader.load("Data_Base_files/item_dataBase.json", ItemData[].class);

        if (items == null) return; // file is missing or broken

        for (ItemData data : items)
        {

            Item item = null;

            // create item (using its category to identify which class should be used)
            // 1: HealingItem
            // 2: RevivingItem
            // 3: CaptureItem
            // 4: ExpItem
            if (data.category == 1) item = new HealingItem (data.id, data.name, data.description, data.category);
            if (data.category == 2) item = new RevivingItem (data.id, data.name, data.description, data.category);
            if (data.category == 3) item = new CaptureItem (data.id, data.name, data.description, data.category);
            if (data.category == 4) item = new ExpItem (data.id, data.name, data.description, data.category);

            // add to itemdex
            if (item != null)
            {
                itemdex[data.id] = item;
                size++;
            }

        }

    }


    // -------------------- GETTERS -------------------- //


    // get number of item in itemdex
    public int getSize ()
    {
        return this.size;
    }

    // get a specific item (using id)
    public Item getItem (int inputId)
    {
        return this.itemdex[inputId];
    }

    // get the list of item
    public Item[] getItemdex ()
    {
        return this.itemdex;
    }

}
