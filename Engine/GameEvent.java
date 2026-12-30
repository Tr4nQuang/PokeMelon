/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: One thing that happened in the rules, for example "Pikachu lost 12 HP". The 2D version plays a list of these one after another

 * The numbers are a photo of the moment when the event happened: the Pokémon itself may already have changed again (for example, it already evolved)

 * Method Descriptions:
 * GameEvent: Saves the type, the text, and a photo of the Pokémon
 **/


package Engine;

import Move.Move;
import Pokemon.Pokemon;


public class GameEvent
{

    // -------------------- FIELDS -------------------- //


    public final EventType type;
    public final String text;       // ready to be shown to the player (can be empty)
    public final Pokemon pokemon;   // who it is about (can be null)
    public final boolean isPlayer;  // is it a pokemon of the player?

    // photo of the pokemon
    public int newId;
    public int level;
    public int hpBefore;
    public int hpAfter;
    public int maxHp;
    public int attack;
    public int defense;
    public int speed;

    // only used by some types (EventType says which ones)
    public Move move;
    public double effectiveness = 1.0;
    public int amount;
    public int itemId;
    public boolean isCritical;
    public int expBefore;
    public int expAfter;
    public int oldLevel;
    public int[] statsBefore;       // max HP, attack, defense, speed
    public int[] statsAfter;
    public int oldId;
    public String oldName;


    // -------------------- CONSTRUCTORS -------------------- //


    public GameEvent (EventType inputType, String inputText, Pokemon inputPokemon, boolean inputIsPlayer)
    {

        this.type = inputType;
        this.text = inputText;
        this.pokemon = inputPokemon;
        this.isPlayer = inputIsPlayer;

        if (inputPokemon == null) return;

        this.newId = this.oldId = inputPokemon.getId();
        this.oldName = inputPokemon.getName();
        this.level = inputPokemon.getLevel();
        this.hpBefore = this.hpAfter = inputPokemon.getHp();
        this.maxHp = inputPokemon.getMaxHp();
        this.attack = inputPokemon.getAtk();
        this.defense = inputPokemon.getDfs();
        this.speed = inputPokemon.getSpd();

    }

}
