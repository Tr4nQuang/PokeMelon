/**
 * Project: PokeMelon
 * Date: June 2026

 * Description: This class stores information of a battle & handle operations of a battle

 * Method Descriptions: 
 * Battle(): Default constructor initializing an empty battle state
 * Battle(Player, Trainer, boolean): Main constructor that sets up the participants, determines the turn order based on speed, and sets the battle type (Wild vs. Trainer)
 * Getters (getPlayer, getEnemy, etc.): Standard methods to retrieve the current state of the players, Pokémon, turn count, and battle conditions
 * Setters (setPlayer, setEnemy, etc.): Methods to update the participants or their current active Pokémon during the battle
 * checkBattleStatus(): Returns true if both the player and the enemy have an active Pokémon available
 * nextTurn(): Increments the turn counter to progress the battle
 * endBattle(): Clears the enemy Pokémon reference to conclude the encounter and returns the victory or loss message
 * calculateDamage(Pokemon, Pokemon, Move): Executes the official damage formula, factoring in stats, STAB, type effectiveness, critical hits, and random variation
 * createStruggle(): Creates Struggle, the weak backup move of a Pokémon that has no usable move
 * hasUsableMove(Pokemon): Returns true if the Pokémon has at least one move with PP left
 * findHighestDamageMove(int, int): Recursive helper that returns the index of the enemy's move with the highest damage, skipping empty moves and moves without PP
 * enemyAttack(): Automated AI logic that selects the move with the highest damage potential for the enemy, handles PP consumption, and triggers damage calculation
 * parseInt(String): Safely converts string input to an integer, returning -1 if the input is invalid
 * fightOption(Scanner): Manages the "Fight" menu, processing user move selection and calculating the resulting attack sequence and effectiveness
 * bagOption(Scanner): Opens the inventory, handles item category logic (healing, reviving, capturing, or EXP candy), and applies the item usage effects
 * pokemonOption(Scanner): Displays the party menu and allows the player to swap the active Pokémon with a healthy one from the party
 * playerAttack & enemyAttack: Do one attack, and tell the GameUI what happened
 * playMove, playEnemyTurn, playItem, playSwitch, playRun: Play one turn for the 2D version, and return the list of events
 * getResult(): Returns how the battle ended, or null while it is still going on
 * runOption(): Determines if the player can successfully escape based on a speed comparison between the active Pokémon
 **/


package Engine;

import java.util.*;

import Inventory.Inventory;
import Inventory.Itemdex;
import Menu.MenuOption;
import Player.*;
import Pokemon.*;
import Move.*;


public class Battle {
    
    // -------------------- FIELDS -------------------- //


    // trainers information
    private Player player;  // player
    private Trainer enemy;  // enemy

    // pokemons information
    private Pokemon playerPokemon;
    private Pokemon enemyPokemon;

    // battle system
    private TypeChart typeChart = new TypeChart();
    private Itemdex itemdex = new Itemdex();
    private DisplayMachine displayMachine = new DisplayMachine();

    private int turn;
    private boolean isPlayerFirst = false; // determine will player move first or not
    private boolean isWildPokemon = false; // determine whether battle is against wild pokemon or trainer

    private boolean isCritical = false;    // was the last calculated damage critical?
    private boolean isCaught = false;      // the wild pokemon was caught
    private boolean isRanAway = false;     // the player escaped

    private int choice = 0; // 1: Fight | 2: Bag (Using bag) | 3: Pokemon (Change pokemon) | 4: Run


    // -------------------- CONSTRUCTORS -------------------- //


    // default constructor
    public Battle ()
    {
        this.player = null;
        this.enemy = null;
        this.playerPokemon = this.enemyPokemon = null;
    }

    // normal constructor
    public Battle (Player inputPlayer, Trainer inputEnemy, boolean isWild)
    {
        // assgin trainers
        this.player = inputPlayer;
        this.enemy = inputEnemy;

        // assign in-combat pokemon of trainers
        this.playerPokemon = this.player.getLeadPokemon();
        this.enemyPokemon = this.enemy.getLeadPokemon();

        // assign battle fields
        this.turn = 1;        
        if (!(this.playerPokemon == null || this.enemyPokemon == null) && this.playerPokemon.getSpd() >= this.enemyPokemon.getSpd()) this.isPlayerFirst = true; // assign who move first
        this.isWildPokemon = isWild;
    }


    // -------------------- GETTERS -------------------- //


    public Player getPlayer ()
    {
        return this.player;
    }

    public Trainer getEnemy ()
    {
        return this.enemy;
    }

    public Pokemon getPlayerPokemon ()
    {
        return this.playerPokemon;
    }

    public Pokemon getEnemyPokemon ()
    {
        return this.enemyPokemon;
    }

    public int getTurn ()
    {
        return this.turn;
    }

    public boolean getIsPlayerFirst ()
    {
        return this.isPlayerFirst;
    }

    public boolean getIsWildPokemon ()
    {
        return this.isWildPokemon;
    }


    // -------------------- SETTERS -------------------- //


    public void setPlayer (Player inputPlayer)
    {
        this.player = inputPlayer;
        this.playerPokemon = this.player.getLeadPokemon();
    }

    public void setEnemy (Trainer inputEnemy)
    {
        this.enemy = inputEnemy;
        this.enemyPokemon = this.enemy.getLeadPokemon();
    }

    public void setPlayerPokemon (Pokemon pokemon)
    {
        this.playerPokemon = pokemon;
    }

    public void setEnemyPokemon (Pokemon pokemon)
    {
        this.enemyPokemon = pokemon;
    }


    public void setCaught (boolean inputIsCaught)
    {
        this.isCaught = inputIsCaught;
    }


    // -------------------- BATTLE SYSTEM METHODS -------------------- //

    
    // is used to determine whether battle is happening or not
    public boolean checkBattleStatus ()
    {
        return !(this.playerPokemon == null || this.enemyPokemon == null);
    }

    // next turn of battle
    public void nextTurn ()
    {
        this.turn++;
    }

    // end the battle immediately & display the message
    public String endBattle ()
    {

        // if battle is not end yet => end it and make player win (is used when successfully catch pokemon)
        if (!(this.playerPokemon == null || this.enemyPokemon == null)) this.enemyPokemon = null;

        // enemy run out of available pokemon => win
        if (this.enemyPokemon == null) return ("🥳You won the battle!");
        
        // player run out of available pokemon => lose
        return ("🤕You lost the battle!");

    }

    // calculate damage a pokemon will take when it is attacked
    public int calculateDamage (Pokemon attacker, Pokemon defender, Move move)
    {

        // needed objects and variables
        Random ran = new Random (); // for random

        double damage;        // got from calculation
        double motifier;      // extra coeficience for calculating damage

        // motifier's variables
        double random;        // picks a random floating-point scale multiplier between 0.85 and 1.00
        double stab;          // If the elemental type of the chosen move matches one of the user’s inherent types, STAB = 1.5. If the types do not match, STAB = 1.0
        double effectiveness; // effectiveness between types
        int critChance;       // is used to determine whether the attack is critical or not
        double critical;      // is used to calculate damage


        // calculations
        // calculate damage
        damage = (((2.0 * attacker.getLevel() / 5.0) + 2.0) * move.getPower() * (1.0 * attacker.getAtk() / defender.getDfs()) / 50) + 2;

        // calculate motifier's variables
        random = 1.0 * (ran.nextInt (100 - 85 + 1) + 85) / 100;

        if (attacker.getType1().equals(move.getType()) || (attacker.getType2() != null && attacker.getType2().equals(move.getType()))) stab = 1.5;
        else stab = 1.0;

        effectiveness = typeChart.calculateEffectiveness(typeChart.translateType(move.getType()), defender);

        if (move.getName().contains("slash") || move.getName().contains("cutter") || move.getName().contains("claw") || move.getName().contains("blade")) critChance = 15; // if move is a specific type of move (its critical chance is higher than others) => set critChance to 15%
        else critChance = 5; // else => set critChance to 5%

        if (ran.nextInt(100) < critChance) critical = 1.5; // random 0 -> 99: if randomNumber < critChance => critical!! => set critical to 1.5
        else critical = 1.0; // if not critical => critical = 1.0

        this.isCritical = critical > 1.0; // remember it for the message

        // calculate motifier
        motifier = random * stab * effectiveness * critical;

        // calculate & return final damage (a move that has an effect always deals at least 1 damage)
        if (effectiveness == 0.0) return 0;
        return Math.max(1, (int) (damage * motifier));

    }

    // create the backup move for a pokemon that has no usable move (its type is "none", so it can hit every type)
    private Move createStruggle ()
    {
        return new Move(0, "struggle", "none", 30, 1, 100.0);
    }

    // check if pokemon has at least 1 move that still has PP
    public boolean hasUsableMove (Pokemon pokemon)
    {

        for (Move m : pokemon.getMoveActivated())
        {
            if (m != null && m.getCurrentPP() > 0) return true;
        }

        return false;

    }


    // find the enemy's move that deals the highest damage (moveChoice is the best move so far, -1 if there is none yet)
    public int findHighestDamageMove (int index, int moveChoice)
    {

        // base case
        if (index >= 4) return moveChoice;

        // if move is null or its PP has run out => skip
        if (this.enemyPokemon.getMoveActivated()[index] == null || this.enemyPokemon.getMoveActivated()[index].getCurrentPP() <= 0) return findHighestDamageMove(index + 1, moveChoice);

        // if no move is chosen yet => choose this move
        if (moveChoice == -1) return findHighestDamageMove(index + 1, index);

        // if move is not null => compare 2 moves
        if (calculateDamage(this.enemyPokemon, this.playerPokemon, this.enemyPokemon.getMoveActivated()[index]) > calculateDamage(this.enemyPokemon, this.playerPokemon, this.enemyPokemon.getMoveActivated()[moveChoice])) moveChoice = index;

        return findHighestDamageMove(index + 1, moveChoice);

    }

    // make player do attack
    public String playerAttack (Move move, GameUI ui)
    {

        // decrease currentPP of move by 1 (is used)
        move.setCurrentPP(move.getCurrentPP() - 1);

        // display message data before the enemy may change
        String typeOfMove = move.getType();
        Pokemon targetEnemy = this.enemyPokemon;
        String effectivenessMessage = this.typeChart.getEffectiveness(this.typeChart.translateType(typeOfMove), targetEnemy);

        // enemy's pokemon take damage & check if enemy's pokemon is fainted or not. If pokemon is fainted => get another pokemon
        int hpBefore = targetEnemy.getHp();
        boolean isFainted = targetEnemy.takeDamage(calculateDamage(this.playerPokemon, targetEnemy, move));

        ui.moveUsed(this.playerPokemon, true, move);
        ui.hpChanged(targetEnemy, false, hpBefore, targetEnemy.getHp(), this.isCritical);
        ui.effectivenessShown(effectivenessMessage, this.typeChart.calculateEffectiveness(this.typeChart.translateType(typeOfMove), targetEnemy));

        if (isFainted)
        {
            ui.fainted(targetEnemy, false);
            this.playerPokemon.takeExp(this, targetEnemy, ui);
            this.enemyPokemon = this.enemy.getLeadPokemon(); // get the next pokemon of enemy
            if (this.enemyPokemon != null) ui.sentOut(this.enemyPokemon, false);
        }

        // if next pokemon is null => end battle as enemy run out of pokemon
        if (this.enemyPokemon == null)
        {
            return String.format("%s uses %s\n%s\n\n%s", this.playerPokemon.getName().toUpperCase(), move.getName().toUpperCase(), effectivenessMessage, endBattle());
        }

        else
        {
            // if enemy still have pokemon => turn to next turn
            nextTurn();

            // return message
            return String.format("%s uses %s\n%s\n", this.playerPokemon.getName().toUpperCase(), move.getName().toUpperCase(), effectivenessMessage);
        }

    }

    // make enemy do attack (text version: BattleMenu prints the returned message)
    public String enemyAttack ()
    {
        return enemyAttack(new TextUI(null));
    }

    public String enemyAttack (GameUI ui)
    {

        int moveChoice = findHighestDamageMove(0, -1); // the best move (-1 if there is no usable move)
        Move move;

        // if there is no usable move => use the backup move
        if (moveChoice == -1) move = createStruggle();
        else move = this.enemyPokemon.getMoveActivated()[moveChoice];

        int damage = calculateDamage(this.enemyPokemon, this.playerPokemon, move);

        // decrease the currentPP of pokemon's used move by 1 & player's pokemon take damage
        move.setCurrentPP(move.getCurrentPP() - 1);

        Pokemon targetPlayer = this.playerPokemon;
        String effectivenessMessage = this.typeChart.getEffectiveness(this.typeChart.translateType(move.getType()), targetPlayer);

        // player's pokemon take damage & check if player's pokemon is fainted or not. If pokemon is fainted => get another pokemon
        int hpBefore = targetPlayer.getHp();
        boolean isFainted = targetPlayer.takeDamage(damage);

        ui.moveUsed(this.enemyPokemon, false, move);
        ui.hpChanged(targetPlayer, true, hpBefore, targetPlayer.getHp(), this.isCritical);
        ui.effectivenessShown(effectivenessMessage, this.typeChart.calculateEffectiveness(this.typeChart.translateType(move.getType()), targetPlayer));

        if (isFainted)
        {
            ui.fainted(targetPlayer, true);
            this.playerPokemon = this.player.getLeadPokemon(); // get the next pokemon of player
            if (this.playerPokemon != null) ui.sentOut(this.playerPokemon, true);
        }

        // if next pokemon is null => end battle as player run out of pokemon => player lose
        if (this.playerPokemon == null)
        {
            return String.format ("%s uses %s\n%s\n\n%s", this.enemyPokemon.getName().toUpperCase(), move.getName().toUpperCase(), effectivenessMessage, endBattle());
        }

        else
        {
            // if enemy still have pokemon => turn to next turn
            nextTurn();
            
            // return message
            return String.format ("%s uses %s\n%s\n", this.enemyPokemon.getName().toUpperCase(), move.getName().toUpperCase(), effectivenessMessage);
        }

    }


    // -------------------- HELPERS -------------------- //


    public int parseInt (String inpuString)
    {

        // empty input (just pressing Enter) or a lonely "-" is not a number => invalid
        if (inpuString.isEmpty() || inpuString.equals("-")) return -1;

        int ans = 0;
        int coef = 1;

        for (int i = 0; i < inpuString.length(); i++)
        {

            char c = inpuString.charAt(i);

            if (i == 0 && c == '-') coef *= -1;

            else if ('0' <= c && c <= '9') ans = ans * 10 + (c - '0');

            else
            {
                System.out.println ("parseInt Error: this string does not contain a valid int");
                return -1;
            }

        }

        return ans * coef;

    }


    // -------------------- OPERATIONS -------------------- //


    /*
    Battle has 4 options:
    1. Fight
    2. Bag (using inventory)
    3. Pokemon (changing in-combat pokemon)
    4. Run
    */
    public String fightOption (Scanner scan)
    {

        // variables
        int choice = -1;
        Move move = new Move();

        while (true) // only finish the method once player picks a valid move
        {

            // if there is no usable move => use the backup move
            if (!hasUsableMove(this.playerPokemon)) move = createStruggle();

            else
            {
                //  display the Menu & asks player to pick a move
                displayMachine.displayFightingMenu(this);
                choice = parseInt(scan.nextLine());

                // choice == BACK => exit the fighting option
                if (choice == MenuOption.BACK) return "";
            }

            // assign the input to Move move (check if move is empty or not && if move's currentPP > 0 or not)
            if (choice == MenuOption.FIGHT_MOVE_1 && this.playerPokemon.getMoveActivated()[0] != null && this.playerPokemon.getMoveActivated()[0].getCurrentPP() > 0) move = this.playerPokemon.getMoveActivated()[0];
            if (choice == MenuOption.FIGHT_MOVE_2 && this.playerPokemon.getMoveActivated()[1] != null && this.playerPokemon.getMoveActivated()[1].getCurrentPP() > 0) move = this.playerPokemon.getMoveActivated()[1];
            if (choice == MenuOption.FIGHT_MOVE_3 && this.playerPokemon.getMoveActivated()[2] != null && this.playerPokemon.getMoveActivated()[2].getCurrentPP() > 0) move = this.playerPokemon.getMoveActivated()[2];
            if (choice == MenuOption.FIGHT_MOVE_4 && this.playerPokemon.getMoveActivated()[3] != null && this.playerPokemon.getMoveActivated()[3].getCurrentPP() > 0) move = this.playerPokemon.getMoveActivated()[3];


            // if move is valid (move is defined) => do the attack
            if (!move.getName().equals("undefined"))
            {

                return playerAttack(move, new TextUI(scan));

            }

        }
        
    }

    public void bagOption (Scanner scan)
    {

        // variables
        int choice = -1;
        Inventory tmpInventory = this.player.getInventory();


        while (true) // only finish the method once player picks a valid item
        {    

            // display the bag & asks player to pick an item
            displayMachine.displayInventoryMenu(this);
            choice = parseInt(scan.nextLine());


            // if choice == BACK => Exit the bag option
            if (choice == MenuOption.BACK) return;

            if (choice < 0 || choice > 15) continue;

            // category = 1 => Healing item && Only use when amount > 0
            if (tmpInventory.getItem(choice).getCategory() == 1 && tmpInventory.getItemAmount(choice) > 0)
            {

                Pokemon tmp = null; // pick a pokemon from the party

                while (true) // loop until player enter a valid input
                {

                    this.player.getParty().display(); // display the party of player
                    System.out.print ("\nChoose a pokemon to use item on (Enter 0 to Exit): ");
                    int choosePokemon = parseInt(scan.nextLine());

                    // press 0 to go back (exit the while loop) & go back to the choosing item menu
                    if (choosePokemon == MenuOption.BACK) break;

                    // if choosePokemon is valid (1->6) && pokemon at index [choosePokemon] != null && the item can be used successfully => decrease amount of item by 1 & go to next turn & end the method
                    else if (1 <= choosePokemon && choosePokemon <= 6 && (tmp = this.player.getParty().getPokemon(choosePokemon - 1)) != null && tmpInventory.getItem(choice).use(this, tmp, scan))
                    {
                        this.player.getInventory().useItem(choice);
                        nextTurn();
                        return;
                    }

                    displayMachine.displayInventoryMenu(this);

                }

            }

            // category = 2 => Reviving item && Only use when amount > 0
            if (tmpInventory.getItem(choice).getCategory() == 2 && tmpInventory.getItemAmount(choice) > 0)
            {

                Pokemon tmp = null; // pick a pokemon from the party

                while (true) // loop until player enter a valid input
                {

                    this.player.getParty().display(); // display the party of player
                    System.out.print ("\nChoose a pokemon to use item on (Enter 0 to Exit): ");
                    int choosePokemon = parseInt(scan.nextLine());

                    // press 0 to go back (exit the while loop) & go back to the choosing item menu
                    if (choosePokemon == MenuOption.BACK) break;

                    // if choosePokemon is valid (1->6) && pokemon at index [choosePokemon] != null && the item can be used successfully => decrease amount of item by 1 & go to next turn & end the method
                    else if (1 <= choosePokemon && choosePokemon <= 6 && (tmp = this.player.getParty().getPokemon(choosePokemon - 1)) != null && tmpInventory.getItem(choice).use(this, tmp, scan))
                    {
                        this.player.getInventory().useItem(choice);
                        nextTurn();
                        return;
                    }

                    displayMachine.displayInventoryMenu(this);

                }

            }
            
            // category = 3 => Capturing item && Only use when amount > 0
            if (tmpInventory.getItem(choice).getCategory() == 3 && tmpInventory.getItemAmount(choice) > 0)
            {

                // if pokemon at index [choosePokemon] != null && the item can be used successfully => decrease amount of item by 1 & go to next turn & end the method
                if (tmpInventory.getItem(choice).use(this, this.enemyPokemon, scan))
                {
                    this.player.getInventory().useItem(choice);
                    nextTurn();
                    return;
                }

            }

            // category = 4 => Exp item && Only use when amount > 0
            if (tmpInventory.getItem(choice).getCategory() == 4 && tmpInventory.getItemAmount(choice) > 0)
            {

                Pokemon tmp = null; // pick a pokemon from the party

                while (true) // loop until player enter a valid input
                {

                    this.player.getParty().display(); // display the party of player
                    System.out.print ("\nChoose a pokemon to use item on (Enter 0 to Exit): ");
                    int choosePokemon = parseInt(scan.nextLine());

                    // press 0 to go back (exit the while loop) & go back to the choosing item menu
                    if (choosePokemon == MenuOption.BACK) break;

                    // if choosePokemon is valid (1->6) && pokemon at index [choosePokemon] != null && the item can be used successfully => decrease amount of item by 1 & go to next turn & end the method
                    else if (1 <= choosePokemon && choosePokemon <= 6 && (tmp = this.player.getParty().getPokemon(choosePokemon - 1)) != null && tmpInventory.getItem(choice).use(this, tmp, scan))
                    {
                        this.player.getInventory().useItem(choice);
                        nextTurn();
                        return;
                    }

                    displayMachine.displayInventoryMenu(this);

                }

            }

        }

    }

    public void pokemonOption (Scanner scan)
    {

        Pokemon tmp = null; // pick a pokemon from the party

        while (true) // loop until player input a valid pokemon
        {

            displayMachine.displayChangingPokemonMenu(this);
            int choosePokemon = parseInt(scan.nextLine());

            // press 0 to go back (exit the while loop) & go back to the choosing item menu
            if (choosePokemon == MenuOption.BACK) return;

            // if choosePokemon is valid (1->6) && pokemon at index [choosePokemon] != null && pokemon's hp > 0 => change playerPokemon to tmp & skip turn
            else if (1 <= choosePokemon && choosePokemon <= 6 && (tmp = this.player.getParty().getPokemon(choosePokemon - 1)) != null && tmp.getHp() > 0)
            {
                this.playerPokemon = tmp;

                System.out.println("I choose you, " + this.playerPokemon.getName().toUpperCase());

                nextTurn();
                return;
            }

        }

    }

    public String runOption ()
    {

        // if player's pokemon is faster than or equal to enemy's pokemon => run successfully (Loss the battle)
        if (this.playerPokemon.getSpd() >= this.enemyPokemon.getSpd())
        {
            this.playerPokemon = null; // make player lose
            this.isRanAway = true;
            endBattle();
            return ("Ran away safely!");
        }

        // otherwise => player cannot escape the battle and also loss their turn
        else
        {
            nextTurn();
            return ("Can't escape!");
        }

    }


    // -------------------- 2D VERSION -------------------- //


    /*
    The 2D version cannot stop and wait for a Scanner, because it has to draw the screen 60 times a second.
    So each method below plays one whole turn at once, and returns a list of everything that happened.
    The battle screen then shows the list step by step.
    */


    public static final int STRUGGLE = -1; // the slot for playMove when pokemon has no usable move


    // is it the player's turn? (see the table in BattleMenu)
    public boolean isPlayerTurn ()
    {
        return this.isPlayerFirst == (this.turn % 2 != 0);
    }

    // how the battle ended (null if it is still going on)
    public BattleResult getResult ()
    {
        if (this.isRanAway) return BattleResult.RAN_AWAY;
        if (this.isCaught) return BattleResult.CAUGHT;
        if (this.enemyPokemon == null) return BattleResult.WON;
        if (this.playerPokemon == null) return BattleResult.LOST;
        return null;
    }

    // add the last event if the battle has ended, and return the list
    private ArrayList<GameEvent> finishTurn (EventRecorder recorder)
    {

        BattleResult result = getResult();

        if (result == BattleResult.WON) recorder.add(EventType.WON, "You won the battle!", null, true);
        if (result == BattleResult.LOST) recorder.add(EventType.LOST, "You lost the battle!", null, true);

        return recorder.getEvents();

    }

    // slot: 0 -> 3 (or STRUGGLE)
    public ArrayList<GameEvent> playMove (int slot)
    {

        EventRecorder recorder = new EventRecorder();
        Move move;

        if (!hasUsableMove(this.playerPokemon)) move = createStruggle();
        else if (slot < 0 || slot > 3 || this.playerPokemon.getMoveActivated()[slot] == null) return recorder.getEvents();
        else move = this.playerPokemon.getMoveActivated()[slot];

        if (move.getCurrentPP() <= 0)
        {
            recorder.addMessage("There is no PP left for this move!");
            return recorder.getEvents();
        }

        playerAttack(move, recorder);
        return finishTurn(recorder);

    }

    public ArrayList<GameEvent> playEnemyTurn ()
    {
        EventRecorder recorder = new EventRecorder();
        enemyAttack(recorder);
        return finishTurn(recorder);
    }

    // use an item in battle. If it cannot be used, the player does not lose the turn
    public ArrayList<GameEvent> playItem (int itemId, Pokemon target)
    {

        EventRecorder recorder = new EventRecorder();
        Inventory inventory = this.player.getInventory();

        if (inventory.getItemAmount(itemId) > 0 && inventory.getItem(itemId).use(this, target, recorder))
        {
            inventory.useItem(itemId);
            nextTurn();
        }

        return finishTurn(recorder);

    }

    // use an item outside of battle
    public static ArrayList<GameEvent> playItemOutside (Player player, int itemId, Pokemon target)
    {

        EventRecorder recorder = new EventRecorder();
        Inventory inventory = player.getInventory();

        if (inventory.getItemAmount(itemId) > 0 && inventory.getItem(itemId).use(new Battle(player, new Trainer(null), false), target, recorder))
        {
            inventory.useItem(itemId);
        }

        return recorder.getEvents();

    }

    // change the pokemon that is fighting
    public ArrayList<GameEvent> playSwitch (Pokemon next)
    {

        EventRecorder recorder = new EventRecorder();

        if (next == this.playerPokemon) recorder.addMessage(next.getName().toUpperCase() + " is already in battle!");
        else if (next.getHp() <= 0) recorder.addMessage(next.getName().toUpperCase() + " has no HP left!");

        else
        {
            this.playerPokemon = next;
            recorder.sentOut(next, true);
            nextTurn();
        }

        return recorder.getEvents();

    }

    public ArrayList<GameEvent> playRun ()
    {

        EventRecorder recorder = new EventRecorder();
        String text = runOption();

        recorder.add(this.isRanAway ? EventType.RAN_AWAY : EventType.RUN_FAILED, text, null, true);
        return recorder.getEvents();

    }

}
