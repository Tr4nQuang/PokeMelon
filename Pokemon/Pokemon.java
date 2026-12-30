/**
 * Project: PokeMelon
 * Date: June 2026
 * Description: Defines the core attributes and behaviors of a Pokémon, including stats calculation, combat interaction, and experience-based leveling and evolution

 * Method Descriptions:
 * Pokemon: Constructors for initializing new Pokémon, loading base stats from the Pokedex, or restoring state from saved data
 * getId: Returns the unique identifier for the Pokémon species
 * getName: Returns the display name of the Pokémon
 * getLevel: Returns the current level of the Pokémon
 * getExp: Returns the cumulative experience points of the Pokémon
 * getGen: Returns the generation index of the Pokémon
 * getRarity: Returns the classification of the Pokémon's rarity
 * getType1: Returns the primary elemental type
 * getType2: Returns the secondary elemental type or null
 * getMoveActivated: Returns the array of four currently equipped combat moves
 * getMoveList: Returns the complete ArrayList of moves the Pokémon is capable of learning
 * getMaxHp: Returns the maximum health points based on level and IVs
 * getHp: Returns the current health points
 * getAtk: Returns the current attack stat based on level and IVs
 * getDfs: Returns the current defense stat based on level and IVs
 * getSpd: Returns the current speed stat based on level and IVs
 * getIvHp/Atk/Dfs/Spd: Returns the individual value for each specific stat
 * getCatchRate: Returns the species-specific capture multiplier
 * getBaseExp: Returns the base experience yield for defeating this Pokémon
 * getGrowthRate: Returns the growth rate object used to calculate leveling requirements
 * getEvolutionLevel: Returns the level at which the Pokémon evolves
 * getEvolutionName: Returns the name of the evolved form
 * setLevel: Updates the Pokémon's level and recalculates stats
 * addExp: Adds experience points and triggers the level-up sequence
 * addHp: Heals the Pokémon for a specific amount up to its maximum HP
 * setHp: Directly sets the current HP within valid bounds
 * setActivatedMove: Automatically populates the active move slots based on current level
 * displayStats: Prints the current battle statistics to the console
 * displayMoveActivated: Prints the currently equipped moves to the console
 * displayMoveList: Prints all learnable moves to the console
 * displayMiniHPBar: Displays a compact HP bar for menu interfaces
 * displayHPBar: Displays a full-width HP bar for battle interfaces
 * displayGeneral: Prints a summary of the Pokémon, including name, level, and HP bar
 * waitForEnter: Pauses execution to wait for player interaction
 * toString: Returns a detailed string summary of the Pokémon's state and stats
 * pileUp: Shifts null slots in the activated moves array to maintain list contiguity
 * addMoveActivated: Assigns a move to the active combat list if level requirements are met
 * removeMoveActivated: Removes an active move and adds it back to the learnable move list
 * hasMove: Returns true if the Pokémon already has a move, either equipped or in the move list
 * hasFreeMoveSlot: Returns true if at least one of the four active move slots is empty
 * updateMoveList: Makes the move list match the Pokémon's current form (used after evolving and after loading a save)
 * replaceMove: Asks the player which active move to replace with a new move
 * learnNewMoves: Teaches the moves that were unlocked by levelling up or evolving
 * addMoveList: Adds a new move to the learnable move list
 * removeMoveList: Removes a move from the learnable move list
 * calculateStats: Computes base stats using the official series formula based on level and IVs
 * takeDamage: Reduces current HP by a specified amount and returns true if the Pokémon faints
 * takeExp: Calculates and grants experience points after a battle victory
 * evolveUp: Transitions the Pokémon to its next evolution form when requirements are met
 * checkLevelUp: Determines if the Pokémon has enough EXP to advance to the next level
 * levelUp: Manages the recursive leveling process and triggers evolution and stat updates
 **/


package Pokemon;
import java.util.*;

import Engine.*;
import Menu.MenuOption;
import Move.*;


public class Pokemon {
    
    // -------------------- FIELDS -------------------- //

    // objects
    SortingMachine sortingMachine = new SortingMachine();
    DisplayMachine displayMachine = new DisplayMachine();

    // general information
    private int id;         // e.g, "001" for Bulbasaur
    private String name;    // e.g, "Bulbasaur"
    private int level;
    private int exp;

    // pokemon types
    private int gen;        // e.g, "1" for bulbasaur
    private String rarity;  // e.g, "common", "uncommon", "rare", "super_rare", "legendary"
    private String type1;   // e.g, "grass" for bulbasaur
    private String type2;   // e.g, "poison" for bulbasaur (if no type2 => "null")

    // moves
    private Move[] moveActivated = new Move [4]; // moves that pokemon will use in combat
    private ArrayList<Move> moveList = new ArrayList<Move> (); // possible moves that a pokemon can use/learn

    // stats
    private int maxHp;
    private int hp;
    private int atk;
    private int dfs;
    private int spd;

    // iv (individual value): 0 -> 31
    private final int ivHp;
    private final int ivAtk;
    private final int ivDfs;
    private final int ivSpd;

    // system information
    private double catchRate;
    private double baseExp;
    private GrowthRate growthRate;  // e.g, "slow", "medium_slow", "medium_fast", "fast", "fluctuating", "erratic" (more details in GrowthRate class)

    // evolution information
    private int evolutionLevel;
    private String evolutionName;


    // -------------------- CONSTRUCTORS -------------------- //


    // default constructor
    public Pokemon ()
    {

        this.name = this.rarity = this.type1 = this.type2 = this.evolutionName = "undefined";
        this.id = this.level = this.exp = this.gen = this.maxHp = this.hp = this.atk = this.dfs = this.spd = -1;
        this.ivHp = this.ivAtk = this.ivDfs = this.ivSpd = -1;
        this.catchRate = this.baseExp = this.evolutionLevel = -1;
        this.growthRate = null;

    }

    // constructor for data base pokemon
    public Pokemon (int inputId, String inputName, int inputGen, String inputRarity, String inputType1, String inputType2, int inputHp, int inputAtk, int inputDfs, int inputSpd, double inputCatchRate, double inputBaseExp, String inputGrowthRate, int inputEvolutionLevel, String inputEvolutionName)
    {

        // generate random iv for pokemon
        Random ran = new Random(); // random generator for iv
        this.ivHp = ran.nextInt(32);
        this.ivAtk = ran.nextInt(32);
        this.ivDfs = ran.nextInt(32);
        this.ivSpd = ran.nextInt(32);


        // inputs for pokemon information
        this.id = inputId;
        this.name = inputName;
        this.level = 1;

        this.gen = inputGen;
        this.rarity = inputRarity;

        this.type1 = inputType1;
        this.type2 = inputType2;

        this.maxHp = this.hp = inputHp;
        this.atk = inputAtk;
        this.dfs = inputDfs;
        this.spd = inputSpd;

        this.catchRate = inputCatchRate;
        this.baseExp = inputBaseExp;
        
        this.growthRate = new GrowthRate (inputGrowthRate);
        this.exp = growthRate.nextLevelCalculator(0); // currentLevel set as 0 to calculate exp that a level 1 pokemon will have

        this.evolutionLevel = inputEvolutionLevel;
        this.evolutionName = inputEvolutionName;

    }

    // normal pokemon (have specific level)
    public Pokemon (Pokedex pokedex, int inputId, int inputLevel)
    {
        
        // generate random iv for pokemon
        Random ran = new Random(); // random generator for iv
        this.ivHp = ran.nextInt(32);
        this.ivAtk = ran.nextInt(32);
        this.ivDfs = ran.nextInt(32);
        this.ivSpd = ran.nextInt(32);


        // inputs for pokemon information
        this.id = inputId;
        this.level = inputLevel;

        Pokemon defaultPokemon = pokedex.getPokedex()[this.id];

        this.name = defaultPokemon.getName();
        this.gen = defaultPokemon.getGen();;
        this.rarity = defaultPokemon.getRarity();;

        this.type1 = defaultPokemon.getType1();;
        this.type2 = defaultPokemon.getType2();;

        // set the move list (copy each move, so that every pokemon has its own PP)
        for (Move m : defaultPokemon.getMoveList()) addMoveList(new Move(m, m.getUnlockedLevel()));

        setActivatedMove();                                                         // set the activated move list
        calculateStats(pokedex);                                                    // calculate stats for pokemon

        this.catchRate = defaultPokemon.getCatchRate();
        this.baseExp = defaultPokemon.getBaseExp();
        
        this.growthRate = defaultPokemon.getGrowthRate();
        this.exp = growthRate.nextLevelCalculator(level - 1); // currentLevel set as (level - 1) to calculate exp that a currentLevel pokemon will have

        this.evolutionLevel = defaultPokemon.getEvolutionLevel();
        this.evolutionName = defaultPokemon.getEvolutionName();

    }

    // restore pokemon with full saved state
    public Pokemon (Pokedex pokedex, int inputId, int inputLevel, int inputExp, int inputHp, int inputIvHp, int inputIvAtk, int inputIvDfs, int inputIvSpd)
    {

        // set IVs from save data
        this.ivHp = inputIvHp;
        this.ivAtk = inputIvAtk;
        this.ivDfs = inputIvDfs;
        this.ivSpd = inputIvSpd;

        // inputs for pokemon information
        this.id = inputId;
        this.level = inputLevel;

        Pokemon defaultPokemon = pokedex.getPokedex()[this.id];

        this.name = defaultPokemon.getName();
        this.gen = defaultPokemon.getGen();
        this.rarity = defaultPokemon.getRarity();

        this.type1 = defaultPokemon.getType1();
        this.type2 = defaultPokemon.getType2();

        this.moveList = new ArrayList<Move>();
        this.moveActivated = new Move[4];

        calculateStats(pokedex);
        this.hp = Math.max(0, Math.min(inputHp, this.maxHp));

        this.catchRate = defaultPokemon.getCatchRate();
        this.baseExp = defaultPokemon.getBaseExp();
        this.growthRate = defaultPokemon.getGrowthRate();
        this.exp = inputExp;

        this.evolutionLevel = defaultPokemon.getEvolutionLevel();
        this.evolutionName = defaultPokemon.getEvolutionName();
        
    }


    // -------------------- GETTERS -------------------- //


    public int getId ()
    {
        return this.id;
    }
    
    public String getName ()
    {
        return this.name;
    }

    public int getLevel ()
    {
        return this.level;
    }

    public int getExp ()
    {
        return this.exp;
    }

    public int getGen ()
    {
        return this.gen;
    }

    public String getRarity ()
    {
        return this.rarity;
    }

    public String getType1 ()
    {
        return this.type1;
    }

    public String getType2 ()
    {
        return this.type2;
    }

    public Move[] getMoveActivated ()
    {
        return this.moveActivated;
    }

    public ArrayList<Move> getMoveList ()
    {
        return this.moveList;
    }

    public int getMaxHp ()
    {
        return this.maxHp;
    }

    public int getHp ()
    {
        return this.hp;
    }

    public int getAtk ()
    {
        return this.atk;
    }

    public int getDfs ()
    {
        return this.dfs;
    }

    public int getSpd ()
    {
        return this.spd;
    }

    public int getIvHp ()
    {
        return this.ivHp;
    }

    public int getIvAtk ()
    {
        return this.ivAtk;
    }

    public int getIvDfs ()
    {
        return this.ivDfs;
    }

    public int getIvSpd ()
    {
        return this.ivSpd;
    }

    public double getCatchRate ()
    {
        return this.catchRate;
    }

    public double getBaseExp ()
    {
        return this.baseExp;
    }

    public GrowthRate getGrowthRate ()
    {
        return this.growthRate;
    }

    public int getEvolutionLevel ()
    {
        return this.evolutionLevel;
    }

    public String getEvolutionName ()
    {
        return this.evolutionName;
    }


    // -------------------- SETTERS / ADDERS -------------------- //


    public void setLevel (int inputLevel)
    {
        this.level = inputLevel;
        calculateStats (new Pokedex()); // calculate new stats for pokemon after setting new level for it
    }

    public void addExp (int inputExp, Scanner scan)
    {
        this.exp += inputExp;
        levelUp (new Pokedex(), scan); // after adding exp, check for level up and evolve up
    }

    public void addHp (int inputHp)
    {
        this.hp = Math.min (this.maxHp, this.hp + inputHp);
    }

    public void setHp (int inputHp)
    {
        this.hp = Math.max(0, Math.min(inputHp, this.maxHp));
    }
    
    // automatically assign move into activated move list (is used by system to assign skill to pokemon that the activated move list is empty, not player)
    public void setActivatedMove ()
    {

        int size = this.moveList.size();

        // count number of moves that pokemon at this level can activate
        int count = 0;

        for (int i = 0; i < size; i++)
        {
            if (this.moveList.get(i).getUnlockedLevel () <= this.level) count++;
        }

        // assign the 4 available lastest moves for pokemon
        for (int i = count - 1; i >= Math.max (0, count - 4); i--) addMoveActivated (this.moveList.get(i));

    }


    // -------------------- DISPLAY METHODS -------------------- //


    // display stats
    public void displayStats ()
    {
        System.out.printf("Max HP: %d\n", this.maxHp);
        System.out.printf("Attack:  %d\n", this.atk);
        System.out.printf("Defense: %d\n", this.dfs);
        System.out.printf("Speed:   %d\n", this.spd);
    }

    // display list of activated move
    public void displayMoveActivated ()
    {

        System.out.println("Activated Moves:");

        for (int i = 0; i < 4; i++)
        {
            if (this.moveActivated[i] != null) System.out.printf ("%d. %s\n", (i + 1), this.moveActivated[i]);
            else System.out.printf ("%d. None\n", (i + 1));
        }

    }

    // display moves list
    public void displayMoveList ()
    {

        System.out.println ("Move List:");
        int count = 0;

        for (Move m : this.moveList)
        {
            ++count;
            System.out.printf ("%d. %s | Unlock Level: %d\n", count, m, m.getUnlockedLevel());
        }

    }

    // display Mini version of HP bar (this version is display in the menu of pokemon)
    public void displayMiniHPBar ()
    {

        int barLength = 10;
        double hpPercent = (double) this.hp / this.maxHp;
        int filledLength = (int) (barLength * hpPercent);
        
        String bar = "[";

        for (int i = 0; i < barLength; i++) {
            if (i < filledLength) bar += "█";
            else bar += "-";
        }

        bar += "]";

        System.out.printf ("%s %3d/%3d HP", bar, this.hp, this.maxHp);

    }

    // display HP bar of pokemon
    public void displayHPBar ()
    {

        int barLength = 20; // How long the bar looks on screen
        
        // Calculate the percentage of HP remaining
        double hpPercent = (double) this.hp / this.maxHp;
        
        // Calculate how many blocks of the bar need to be filled
        int filledLength = (int) (barLength * hpPercent);
        
        // create the bar String
        String bar = "[";
        
        for (int i = 0; i < barLength; i++) {
            if (i < filledLength) bar += "█"; // Filled HP
            else bar += "-";                  // Missing HP
        }

        bar += "]";

        System.out.printf ("%s %3d/%3d HP\n", bar, this.hp, this.maxHp);

    }

    // display general information of pokemon 
    public void displayGeneral ()
    {
        // display
        System.out.printf ("%s (Lv.%3d)\n", (this.name.substring(0, 1).toUpperCase() + this.name.substring(1)), this.level);
        displayHPBar();
    }

    private void waitForEnter(Scanner scan)
	{
		System.out.print("\nPress Enter to continue...");
		scan.nextLine();
	}

    @Override
    public String toString ()
    {
        return String.format("%s (Lv. %d) - Rarity: %s\nType: %s / %s\n\nIVs:\t\t\tStats:\nHP: %d\t\t\tMax HP: %d\nAtk: %d\t\t\tAtk: %d\nDfs: %d\t\t\tDfs: %d\nSpd: %d\t\t\tSpd: %d", this.name, this.level, this.rarity, this.type1, this.type2, this.ivHp, this.hp, this.ivAtk, this.atk, this.ivDfs, this.dfs, this.ivSpd, this.spd);
    }


    // -------------------- SYSTEM METHODS -------------------- //


     // is used to pile up the array to the front
    public void pileUp ()
    {

        // there are 4 slots => compare each slot with the next one, 3 times
        for (int i = 1; i <= 3; i++)
        {
            for (int j = 0; j < 4 - i; j++)
            {
                if (this.moveActivated[j] == null)
                {
                    this.moveActivated[j] = this.moveActivated[j + 1];
                    this.moveActivated[j + 1] = null; 
                }
            }
        }
            
    }

    // add move into the activated move list
    public void addMoveActivated (Move inputMove)
    {

        // if pokemon's level is not enough => do nothing
        if (this.level < inputMove.getUnlockedLevel ())
        {
            System.out.printf ("Cannot activate %s because %s's level is insufficient!\n", inputMove.getName(), this.name);
            return;
        }

        for (int i = 0; i < this.moveActivated.length; i++)
        {
            // if there is an empty place => add
            if (this.moveActivated[i] == null)
            {
                this.moveActivated[i] = inputMove; // add move into the moveActivated list
                removeMoveList(inputMove);         // remove move from the moveList
                return;
            }
        }

        // if the moveActivated is fulled => display message
        System.out.printf("Cannot activate %s as the Activated Move list is fulled. Need to remove a move first!\n", inputMove.getName());

    }

    // remove move from the activated move list
    public void removeMoveActivated (int inputIndex)
    {

        // if the element is already empty => don't need to do anything
        if (this.moveActivated[inputIndex] == null) return;

        // else => set the element to null
        addMoveList(this.moveActivated[inputIndex]); // add move back to the moveList before delete it from the moveActivated
        sortingMachine.sortUnlockedLevel (this.moveList, true); // sort the moveList again
        this.moveActivated[inputIndex] = null; // delete move from the moveActivated list
        pileUp(); // pile up the moveActivated list to the front

    }

    // add move into the move list of pokemon
    public void addMoveList (Move inputMove)
    {
        // put move into the move list (name of move, move)
        this.moveList.add (inputMove);
    }

    public void removeMoveList (Move inpuMove)
    {
        // remove move from the move list
        this.moveList.remove (inpuMove);
    }

    // check if pokemon already has this move (in the activated moves or in the move list)
    public boolean hasMove (Move inputMove)
    {

        for (Move m : this.moveActivated)
        {
            if (m != null && m.getId() == inputMove.getId()) return true;
        }

        for (Move m : this.moveList)
        {
            if (m.getId() == inputMove.getId()) return true;
        }

        return false;

    }

    // check if there is an empty place in the activated moves
    public boolean hasFreeMoveSlot ()
    {

        for (Move m : this.moveActivated)
        {
            if (m == null) return true;
        }

        return false;

    }

    // make the move list match the current form of pokemon (is used after evolving, and after loading a save file)
    public void updateMoveList (Pokedex pokedex)
    {

        // 1. remove the moves that are still locked, because they may belong to the old form (go backward, so that removing does not skip any move)
        for (int i = this.moveList.size() - 1; i >= 0; i--)
        {
            if (this.moveList.get(i).getUnlockedLevel() > this.level) this.moveList.remove(i);
        }

        // 2. add every move of the current form that pokemon does not have yet
        for (Move m : pokedex.getPokemon(this.id).getMoveList())
        {
            if (!hasMove(m)) addMoveList(new Move(m, m.getUnlockedLevel()));
        }

        // 3. sort the move list again
        sortingMachine.sortUnlockedLevel(this.moveList, true);

    }


    // -------------------- GAMEPLAY METHODS -------------------- //


    // calculate new stats of pokemon (often uses after pokemon level up or evolve up)
    public void calculateStats (Pokedex pokedex)
    {

        Pokemon databasePokemon = pokedex.getPokemon(this.id);

        // using formula:
        // Max HP (current lv) = (((2 * BaseHP + IV_HP) * Level) / 100) + Level + 10
        // Stat (current lv) = (((2 * BaseStat + IV_Stat) * Level) / 100) + 5

        this.maxHp = this.hp = (((2 * databasePokemon.getHp() + this.ivHp) * this.level) / 100) + this.level + 10; // baseHp is the hp of pokemon in pokedex
        this.atk = (((2 * databasePokemon.getAtk() + this.ivAtk) * this.level) / 100) + 5;
        this.dfs = (((2 * databasePokemon.getDfs() + this.ivDfs) * this.level) / 100) + 5;
        this.spd = (((2 * databasePokemon.getSpd() + this.ivSpd) * this.level) / 100) + 5;

    }

    // decrease pokemon HP when it takes damage (uses in battle)
    public boolean takeDamage (int inputTakenDamage)
    {

        // calculate the current hp
        this.hp = Math.max (0, this.hp - inputTakenDamage);

        // return true if pokemon is dead
        // return false if pokemon is still alive
        return this.hp == 0;

    }

    // earns exp after defeat a pokemon
    public void takeExp (Battle inputBattle, Pokemon inputEnemy, Scanner scan)
    {

        // if level is not max yet => Can earn EXP
        if (this.level < 100)
        {
            int earnedExp = (int) inputEnemy.getBaseExp () * inputEnemy.getLevel () / 7;

            this.displayMachine.displayFightingMenu(inputBattle);
            System.out.printf ("\n%s gained %d EXP\n", this.name.toUpperCase(), earnedExp);
            this.waitForEnter(scan);

            // earn exp
            this.exp += earnedExp;

            // check for level up
            this.levelUp(new Pokedex(), scan);
        }

    }

    // ask player which activated move will be replaced by the new move (the old move goes back to the move list, so it is not lost)
    public void replaceMove (Move newMove, Scanner scan)
    {

        while (true) // loop until player enters a valid input
        {

            System.out.printf ("\n%s wants to learn %s, but it already has 4 moves!\n", this.name.toUpperCase(), newMove.getName().toUpperCase());
            System.out.printf ("New move: %s\n\n", newMove);
            displayMoveActivated();
            System.out.print ("\nChoose a move to replace (1-4), or 0 to keep the current moves: ");
            String choice = scan.nextLine().trim();

            if (choice.equals(String.valueOf(MenuOption.REPLACE_KEEP_CURRENT_MOVES)))
            {
                System.out.printf ("\n%s did not learn %s. You can still teach it in MANAGE PARTY.\n", this.name.toUpperCase(), newMove.getName().toUpperCase());
                this.waitForEnter(scan);
                return;
            }

            if (choice.equals(String.valueOf(MenuOption.REPLACE_MOVE_1)) || choice.equals(String.valueOf(MenuOption.REPLACE_MOVE_2))
                || choice.equals(String.valueOf(MenuOption.REPLACE_MOVE_3)) || choice.equals(String.valueOf(MenuOption.REPLACE_MOVE_4)))
            {
                int index = Integer.parseInt(choice) - 1;
                String oldMoveName = this.moveActivated[index].getName();

                removeMoveActivated(index);
                addMoveActivated(newMove);

                System.out.printf ("\n%s put away %s and learned %s!\n", this.name.toUpperCase(), oldMoveName.toUpperCase(), newMove.getName().toUpperCase());
                this.waitForEnter(scan);
                return;
            }

        }

    }

    // learn the moves that are unlocked after level up (oldLevel is the level before, isEvolved is true if pokemon has just evolved)
    public void learnNewMoves (int oldLevel, boolean isEvolved, Scanner scan)
    {

        // 1. fill the empty places first, starting from the latest unlocked move (go backward, because addMoveActivated removes the move from the moveList)
        for (int i = this.moveList.size() - 1; i >= 0 && hasFreeMoveSlot(); i--)
        {

            Move move = this.moveList.get(i);
            if (move.getUnlockedLevel() > this.level) continue; // is not unlocked yet => skip

            addMoveActivated(move);
            System.out.printf ("\n%s learned %s!\n", this.name.toUpperCase(), move.getName().toUpperCase());
            this.waitForEnter(scan);

        }

        // 2. there is no empty place anymore => collect the other new moves
        // (a move with unlock level 0 is a move that pokemon learns when it evolves)
        ArrayList<Move> newMoves = new ArrayList<Move>();

        for (Move m : this.moveList)
        {
            boolean isUnlockedNow = m.getUnlockedLevel() > oldLevel && m.getUnlockedLevel() <= this.level;
            boolean isEvolutionMove = isEvolved && m.getUnlockedLevel() == 0;

            if (isUnlockedNow || isEvolutionMove) newMoves.add(m);
        }

        // 3. ask player about each of them (newMoves is a separate list, because replaceMove changes the moveList)
        for (Move m : newMoves) replaceMove(m, scan);

    }

    // evolve pokemon if possible
    public void evolveUp (Pokedex pokedex, Scanner scan)
    {

        // if pokemon has next evolution (evolution level is -1 when there is none) & it satisfies the required level => Pokemon will evolute
        if (this.evolutionLevel > 0 && this.level >= this.evolutionLevel)
        {

            Pokemon tmpPokemon = pokedex.getPokemon(this.evolutionName); // get the evolution form by its name
            if (tmpPokemon == null) return;                              // evolution form is not in the data base => cannot evolve

            String oldName = this.name; // for displaying message

            // display messages
            System.out.printf ("What? %s is evolving!\n", this.name.toUpperCase());
            System.out.println ("...");
            this.waitForEnter(scan);

            // -------------------- Operate the Evolution -------------------- //

            // operate the evolution by update all the information of pokemon (except level and exp)
            // 1. update pokemon general informations
            // 2. update base stats
            // 3. update system information
            // 4. update evolution information
            this.id = tmpPokemon.getId();
            this.name = tmpPokemon.getName();
            this.gen = tmpPokemon.getGen();
            this.rarity = tmpPokemon.getRarity();
            this.type1 = tmpPokemon.getType1();
            this.type2 = tmpPokemon.getType2();
 
            calculateStats(pokedex); // calculate new stats
            
            this.catchRate = tmpPokemon.getCatchRate();
            this.baseExp = tmpPokemon.getBaseExp();
            this.growthRate = tmpPokemon.getGrowthRate();

            this.evolutionLevel = tmpPokemon.getEvolutionLevel();
            this.evolutionName = tmpPokemon.getEvolutionName();

            updateMoveList(pokedex); // the new form can learn different moves

            // -------------------- ---------------------- -------------------- //

            // displat congratulation message
            System.out.printf ("Congratulations! Your %s evolved into %s!\n", oldName.toUpperCase(), this.name.toUpperCase());
            this.waitForEnter(scan);

        }

    }

    // check if pokemon is able to level up or not
    public boolean checkLevelUp ()
    {

        // if level < 100 => Not reach to the max level yet => Can level up
        // nextLevelCalculator already adds 1 to the level it receives, so give it the current level
        if (this.level < 100) return this.exp >= this.growthRate.nextLevelCalculator(this.level);

        // if level >= 100 => Cannot level up anymore
        return false;

    }

    // level up pokemon if possible (include checkLevelUp () && evolveUp (Pokedex pokedex))
    public void levelUp (Pokedex pokedex, Scanner scan)
    {

        // if pokemon can level up
        if (checkLevelUp ())
        {

            // remember the level and the id before level up => to know which moves are new
            int oldLevel = this.level;
            int oldId = this.id;

            // level up until cannot anymore
            while (checkLevelUp ())
            {
                this.level++; // increase level by 1
                calculateStats (pokedex);
            }

            // then, check for evolution and display message
            evolveUp(pokedex, scan); // after level up, check for the evolution
            System.out.printf ("\n%s grew to level %d!\n\n", this.name.toUpperCase(), this.level); // display level up message
            displayStats(); // display new stats
            this.waitForEnter(scan);

            // finally, learn the new moves
            learnNewMoves(oldLevel, this.id != oldId, scan);
        }
        
    }


}
