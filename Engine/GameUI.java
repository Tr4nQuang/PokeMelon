/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: The list of everything that the rules of the game can tell the player. The rules (Battle, Pokemon, Item) only call these methods, they do not know how the message will be shown

 * There are two classes that show the messages:
 * TextUI:        prints them in the terminal (text version)
 * EventRecorder: writes them down as a list of GameEvent, so the 2D version can play them as animations

 * "default" means: a class that does not write its own version of the method uses the empty one below
 **/


package Engine;

import Inventory.Item;
import Move.Move;
import Pokemon.Pokemon;


public interface GameUI
{

    // -------------------- BATTLE -------------------- //


    // a pokemon uses a move
    default void moveUsed (Pokemon user, boolean isPlayer, Move move) {}

    // the HP of a pokemon has changed
    default void hpChanged (Pokemon pokemon, boolean isPlayer, int hpBefore, int hpAfter, boolean isCritical) {}

    // how strong the move was against the type of the target
    default void effectivenessShown (String text, double effectiveness) {}

    // a pokemon has no HP left
    default void fainted (Pokemon pokemon, boolean isPlayer) {}

    // a pokemon joins the battle
    default void sentOut (Pokemon pokemon, boolean isPlayer) {}

    // a ball was thrown. shakes: 0 -> 4 | isGuaranteed: the ball can not fail, so it does not need to shake | isInParty: false if it went to the boxes
    default void ballThrown (Item ball, Pokemon target, int shakes, boolean isCaught, boolean isGuaranteed, boolean isInParty) {}


    // -------------------- GROWING -------------------- //


    // a pokemon earned EXP by winning
    default void expGained (Battle battle, Pokemon pokemon, int amount) {}

    // a pokemon is about to evolve
    default void evolutionStarted (Pokemon pokemon) {}

    // a pokemon has evolved (pokemon is already the new form)
    default void evolved (Pokemon pokemon, int oldId, String oldName) {}

    // a pokemon has reached a new level (statsBefore: max HP, attack, defense, speed)
    default void levelGained (Pokemon pokemon, int oldLevel, int[] statsBefore) {}

    // a pokemon learned a new move (it had an empty place for it)
    default void moveLearned (Pokemon pokemon, Move move) {}

    // a pokemon wants to learn a move, but it already has 4 moves => ask the player
    default void chooseMoveToReplace (Pokemon pokemon, Move newMove) {}


    // -------------------- ITEMS -------------------- //


    // an item was used successfully
    default void itemUsed (Item item, Pokemon target, String text) {}

    // an item cannot be used right now
    default void itemRefused (Item item, Pokemon target, String text) {}

}
