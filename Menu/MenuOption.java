/**
 * Project: PokeMelon
 * Date: December 2026

 * Description: This class stores the number of every menu option in the game, so the rest of the code can use a name instead of a number
 
 * How to read "public static final int BACK = 0;":
 * public: every other class can use it
 * static: it belongs to the class itself, so no object is needed. Just write MenuOption.BACK
 * final:  its value can never be changed while the game is running

 * How to add a new menu:
 * 1. Add a new group below, with one line for each option
 * 2. Print the same numbers in the menu (most menus are printed in DisplayMachine)
 * 3. Compare the player's choice to the names, for example: if (choice == MenuOption.BATTLE_FIGHT)
 **/


package Menu;


public class MenuOption {

    // -------------------- SHARED -------------------- //


    // leave the current menu (is used by every menu that has a "Back", "Leave" or "Cancel" option)
    public static final int BACK = 0;


    // -------------------- STARTING THE GAME -------------------- //


    // starter pokemon menu
    public static final int STARTER_BULBASAUR = 1;
    public static final int STARTER_CHARMANDER = 2;
    public static final int STARTER_SQUIRTLE = 3;

    // damaged save file menu
    public static final int DAMAGED_SAVE_EXIT = 0;
    public static final int DAMAGED_SAVE_NEW_GAME = 1;


    // -------------------- MAIN MENU -------------------- //


    public static final int MAIN_EXIT_GAME = 0;
    public static final int MAIN_CATCH_WILD_POKEMON = 1;
    public static final int MAIN_FIGHT_NPCS = 2;
    public static final int MAIN_ENTER_BUILDING = 3;
    public static final int MAIN_TAKE_BUS = 4;
    public static final int MAIN_MANAGE_PARTY = 5;
    public static final int MAIN_INVENTORY = 6;
    public static final int MAIN_SAVE_GAME = 7;
    public static final int MAIN_GIFT_CODE = 8;

    // exit menu (save before leaving?)
    public static final int EXIT_SAVE = 1;
    public static final int EXIT_WITHOUT_SAVING = 2;


    // -------------------- BATTLE -------------------- //


    // battle menu
    public static final int BATTLE_FIGHT = 1;
    public static final int BATTLE_BAG = 2;
    public static final int BATTLE_POKEMON = 3;
    public static final int BATTLE_RUN = 4;

    // fight menu (choosing a move)
    public static final int FIGHT_MOVE_1 = 1;
    public static final int FIGHT_MOVE_2 = 2;
    public static final int FIGHT_MOVE_3 = 3;
    public static final int FIGHT_MOVE_4 = 4;


    // -------------------- BUS -------------------- //


    public static final int BUS_NORTH = 1;
    public static final int BUS_SOUTH = 2;
    public static final int BUS_WEST = 3;
    public static final int BUS_EAST = 4;


    // -------------------- PARTY -------------------- //


    // manage party menu
    public static final int PARTY_VIEW_DETAILS = 1;
    public static final int PARTY_MOVE_POKEMON = 2;
    public static final int PARTY_CHANGE_MOVES = 3;

    // replacing a move (when pokemon wants to learn a new move, but it already has 4 moves)
    public static final int REPLACE_KEEP_CURRENT_MOVES = 0;
    public static final int REPLACE_MOVE_1 = 1;
    public static final int REPLACE_MOVE_2 = 2;
    public static final int REPLACE_MOVE_3 = 3;
    public static final int REPLACE_MOVE_4 = 4;


    // -------------------- BUILDINGS -------------------- //


    // building menu
    public static final int BUILDING_POKEMON_CENTRE = 1;
    public static final int BUILDING_GYM_TOWER = 2;

    // pokemon centre menu
    public static final int CENTRE_HEAL_POKEMON = 1;
    public static final int CENTRE_OPEN_BOXES = 2;

    // boxes menu
    public static final int BOXES_MOVE_TO_PARTY = 1;
    public static final int BOXES_STORE_POKEMON = 2;

    // ways to sort the boxes
    public static final int SORT_BY_ID = 1;
    public static final int SORT_BY_NAME = 2;
    public static final int SORT_BY_GEN = 3;
    public static final int SORT_BY_RARITY = 4;
    public static final int SORT_BY_LEVEL = 5;
    public static final int SORT_BY_HP = 6;
    public static final int SORT_BY_ATTACK = 7;
    public static final int SORT_BY_DEFENSE = 8;
    public static final int SORT_BY_SPEED = 9;

}
