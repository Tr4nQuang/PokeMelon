/**
 * Project: PokeMelon
 * Date: June 2026
 * Description: Manages the state of the player, extending the base Trainer class to include personal inventory, PC storage, badge progress, currency, and geographical location

 * Method Descriptions:
 * Player: Constructors for initializing a new journey or loading an existing player profile from a save file
 * getMoney: Returns the current amount of money held by the player
 * getBadgeCount: Returns an array representing the player's collection of gym badges
 * getBoxes: Returns the PC storage system containing non-active Pokémon
 * getInventory: Returns the player's item inventory
 * getHighestLevel: Scans all party and PC Pokémon and returns the player's peak level
 * getCurrentArea: Returns the current Area object where the player is located
 * setCurrentArea: Updates the player's current location in the game world
 * setMoney: Updates the player's current money balance
 * getPositionX: Returns the player's X-coordinate on the current map
 * getPositionY: Returns the player's Y-coordinate on the current map
 * setPosition & getMapPosition: The position on the map of the 2D version
 * getFlags: Returns the names of the things that can only happen once and already happened
 * addMoney: Increments the player's money balance by a specified amount
 **/


package Player;

import java.util.*;

import Inventory.Inventory;
import Map.Area;
import Pokemon.Pokemon;

public class Player extends Trainer {
    
    // -------------------- FIELDS -------------------- //


    private int money;
    private boolean[] badgeCount = new boolean[9];   // 8 badges (not use index 0)
    private Boxes boxes = new Boxes();               // storage for pokemon that are not in the party
    private Inventory inventory = new Inventory();   // inventory for storing items that player has

    private Area currentArea;     // current area of player
    private int positionX;        // X position of player on the map
    private int positionY;        // Y position of player on the map
    private String mapPosition = "";                      // the rest of the position (map, direction, ...). Only the 2D version uses it, see World/MapState
    private TreeSet<String> flags = new TreeSet<String>(); // names of things that can only happen once (for example, an item on the ground that was picked up)


    // -------------------- CONSTRUCTORS -------------------- //


    // create new player (new game)
    public Player (String inputName)
    {

        super(inputName);

    }

    // continuing player
    public Player (String inputName, Party inputParty, int inputMoney, boolean[] inputBadgeCount, Boxes inputBoxes, Inventory inpuInventory, Area inputCurrentArea, int inputPositionX, int inputPositionY)
    {

        // general informations
        super(inputName, inputParty);

        // player's properties
        this.money = inputMoney;
        this.badgeCount = inputBadgeCount;
        this.boxes = new Boxes(inputBoxes);
        this.inventory = new Inventory(inpuInventory);

        // position in the map
        this.currentArea = new Area(inputCurrentArea);
        this.positionX = inputPositionX;
        this.positionY = inputPositionY;

    }


    // -------------------- GETTERS -------------------- //


    public int getMoney ()
    {
        return this.money;
    }

    public boolean[] getBadgeCount ()
    {
        return this.badgeCount;
    }

    public Boxes getBoxes ()
    {
        return this.boxes;
    }

    public Inventory getInventory ()
    {
        return this.inventory;
    }

    public Area getCurrentArea ()
    {
        return this.currentArea;
    }

    public void setCurrentArea (Area inputCurrentArea)
    {
        this.currentArea = inputCurrentArea;
    }

    public void setMoney (int inputMoney)
    {
        this.money = inputMoney;
    }

    public int getPositionX ()
    {
        return this.positionX;
    }

    public int getPositionY ()
    {
        return this.positionY;
    }

    public String getMapPosition ()
    {
        return this.mapPosition;
    }

    public void setPosition (int inputPositionX, int inputPositionY, String inputMapPosition)
    {
        this.positionX = inputPositionX;
        this.positionY = inputPositionY;
        this.mapPosition = inputMapPosition;
    }

    public TreeSet<String> getFlags ()
    {
        return this.flags;
    }


    // -------------------- SYSTEM METHODS -------------------- //


    // add money
    public void addMoney (int inputMoney)
    {
        this.money += inputMoney;
    }

    // get the highest level of pokemon that player has (both in party and boxes) | this value is used to set level for pokemon that is spawned
    // it is calculated every time it is needed, so it is always up to date after level ups, catches and party or boxes changes
    public int getHighestLevel ()
    {

        int highestLevel = 1; // default highest level is 1

        for (Pokemon p : super.getParty().getParty())
        {
            if (p != null) highestLevel = Math.max(highestLevel, p.getLevel());
        }

        for (Pokemon p : this.boxes.getBoxes())
        {
            if (p != null) highestLevel = Math.max(highestLevel, p.getLevel());
        }

        return highestLevel;

    }

}
