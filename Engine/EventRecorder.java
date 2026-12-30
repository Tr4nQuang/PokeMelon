/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Writes down everything that the rules say as a list of GameEvent. The 2D version uses it instead of TextUI

 * Method Descriptions:
 * add: Creates a new event and puts it at the end of the list
 * addMessage: Adds an event that is only a text
 * getEvents: Returns the list
 * The other methods are described in GameUI
 **/


package Engine;

import java.util.ArrayList;

import Inventory.Item;
import Move.Move;
import Pokemon.Pokemon;


public class EventRecorder implements GameUI
{

    // -------------------- FIELDS -------------------- //


    private ArrayList<GameEvent> events = new ArrayList<GameEvent>();


    // -------------------- HELPERS -------------------- //


    public GameEvent add (EventType type, String text, Pokemon pokemon, boolean isPlayer)
    {
        GameEvent event = new GameEvent(type, text, pokemon, isPlayer);
        this.events.add(event);
        return event;
    }

    public void addMessage (String text)
    {
        add(EventType.MESSAGE, text, null, false);
    }

    public ArrayList<GameEvent> getEvents ()
    {
        return this.events;
    }

    private static String upperName (Pokemon pokemon)
    {
        return pokemon.getName().toUpperCase();
    }


    // the item messages use the name as it is in the data base ("charmander"), but the 2D version always shows "CHARMANDER"
    private static String writeNameBig (String text, Pokemon pokemon)
    {
        return pokemon == null ? text : text.replace(" " + pokemon.getName() + " ", " " + upperName(pokemon) + " ");
    }


    // -------------------- BATTLE -------------------- //


    @Override
    public void moveUsed (Pokemon user, boolean isPlayer, Move move)
    {
        String text = upperName(user) + " used " + move.getName().toUpperCase() + "!";
        add(EventType.MOVE_USED, isPlayer ? text : "Enemy " + text, user, isPlayer).move = move;
    }

    @Override
    public void hpChanged (Pokemon pokemon, boolean isPlayer, int hpBefore, int hpAfter, boolean isCritical)
    {
        GameEvent event = add(EventType.HP_CHANGED, "", pokemon, isPlayer);
        event.hpBefore = hpBefore;
        event.hpAfter = hpAfter;
        event.isCritical = isCritical;
    }

    @Override
    public void effectivenessShown (String text, double effectiveness)
    {
        if (!text.isEmpty()) add(EventType.EFFECTIVENESS, text, null, false).effectiveness = effectiveness;
    }

    @Override
    public void fainted (Pokemon pokemon, boolean isPlayer)
    {
        add(EventType.FAINTED, (isPlayer ? "" : "Enemy ") + upperName(pokemon) + " fainted!", pokemon, isPlayer);
    }

    @Override
    public void sentOut (Pokemon pokemon, boolean isPlayer)
    {
        add(EventType.SENT_OUT, isPlayer ? "I choose you, " + upperName(pokemon) + "!" : upperName(pokemon) + " was sent out!", pokemon, isPlayer);
    }

    @Override
    public void ballThrown (Item ball, Pokemon target, int shakes, boolean isCaught, boolean isGuaranteed, boolean isInParty)
    {

        GameEvent event = add(EventType.BALL_THROWN, "You threw a " + ball.getName() + "!", target, false);
        event.itemId = ball.getId();
        event.amount = shakes;

        if (isCaught) add(EventType.CAUGHT, "Gotcha! " + upperName(target) + " was caught!", target, false).amount = isInParty ? 1 : 0;
        else add(EventType.BROKE_FREE, BallMessage.getBreakFree(shakes), target, false);

    }


    // -------------------- GROWING -------------------- //


    @Override
    public void expGained (Battle battle, Pokemon pokemon, int amount)
    {
        GameEvent event = add(EventType.EXP_GAINED, upperName(pokemon) + " gained " + amount + " EXP!", pokemon, true);
        event.amount = amount;
        event.expBefore = pokemon.getExp();
        event.expAfter = pokemon.getExp() + amount;
    }

    @Override
    public void evolved (Pokemon pokemon, int oldId, String oldName)
    {
        GameEvent event = add(EventType.EVOLVED, "Your " + oldName.toUpperCase() + " evolved into " + upperName(pokemon) + "!", pokemon, true);
        event.oldId = oldId;
        event.oldName = oldName;
    }

    @Override
    public void levelGained (Pokemon pokemon, int oldLevel, int[] statsBefore)
    {

        GameEvent levelUp;
        GameEvent evolution = this.events.isEmpty() ? null : this.events.get(this.events.size() - 1);

        // the rules evolve first and then talk about the level. On the screen it looks better the other way around
        if (evolution != null && evolution.type == EventType.EVOLVED && evolution.pokemon == pokemon)
        {
            this.events.remove(evolution);

            levelUp = add(EventType.LEVEL_UP, evolution.oldName.toUpperCase() + " grew to level " + pokemon.getLevel() + "!", pokemon, true);
            levelUp.oldName = evolution.oldName;
            levelUp.oldId = levelUp.newId = evolution.oldId;

            this.events.add(evolution);
        }

        else levelUp = add(EventType.LEVEL_UP, upperName(pokemon) + " grew to level " + pokemon.getLevel() + "!", pokemon, true);

        levelUp.oldLevel = oldLevel;
        levelUp.statsBefore = statsBefore;
        levelUp.statsAfter = new int[] {pokemon.getMaxHp(), pokemon.getAtk(), pokemon.getDfs(), pokemon.getSpd()};

    }

    @Override
    public void moveLearned (Pokemon pokemon, Move move)
    {
        add(EventType.MOVE_LEARNED, upperName(pokemon) + " learned " + move.getName().toUpperCase() + "!", pokemon, true).move = move;
    }

    @Override
    public void chooseMoveToReplace (Pokemon pokemon, Move newMove)
    {
        add(EventType.CHOOSE_MOVE_TO_REPLACE, upperName(pokemon) + " wants to learn " + newMove.getName().toUpperCase() + ", but it already has 4 moves!", pokemon, true).move = newMove;
    }


    // -------------------- ITEMS -------------------- //


    @Override
    public void itemUsed (Item item, Pokemon target, String text)
    {

        GameEvent event = new GameEvent(EventType.ITEM_USED, writeNameBig(text, target), target, true);
        event.itemId = item.getId();

        this.events.add(0, event); // the item comes first, then what it did (HP, level up, ...)

    }

    @Override
    public void itemRefused (Item item, Pokemon target, String text)
    {
        addMessage(writeNameBig(text, target));
    }

}
