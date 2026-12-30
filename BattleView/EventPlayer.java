/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Turns the events of the battle rules into animations, and plays them one after another

 * The rules (Engine/Battle.java) decide everything at once and return a list of GameEvents, e.g. MOVE_USED, HP_CHANGED, FAINTED
 * This class makes 1 or more BattleSteps out of each event. It never changes the rules or the result

 * Method Descriptions:
 * play: Adds the animations of a list of events to the waiting line
 * add: Adds one animation
 * isBusy: Returns true while there is something to play
 * update & draw & drawOnTop: Update and draw the animation that is running
 * addFirstPokemon: Adds the animation of the Pokémon that starts the battle
 * addEvent: Chooses the animations of one event
 **/


package BattleView;

import java.awt.Graphics2D;
import java.util.ArrayDeque;
import java.util.List;

import Engine.EventType;
import Engine.GameEvent;
import Inventory.Item_Types.ExpItem;
import Pokemon.Pokemon;
import Screen.Button;
import Screen.GameContext;
import Screen.Keys;
import Screen.PixelFont;


public class EventPlayer
{

    // -------------------- FIELDS -------------------- //


    private static final int FAST_SPEED = 4; // how much faster the animations are while A or B is held

    private GameContext game;
    private BattleScene scene;

    private ArrayDeque<BattleStep> waiting = new ArrayDeque<BattleStep>();
    private BattleStep current = null;

    private boolean isPlayerOnField = false; // will the player's pokemon be on the field when all waiting animations are finished?


    // -------------------- CONSTRUCTORS -------------------- //


    public EventPlayer (GameContext game, BattleScene scene)
    {
        this.game = game;
        this.scene = scene;
    }


    // -------------------- PLAYING -------------------- //


    public void add (BattleStep step)
    {
        this.waiting.add(step);
    }

    public boolean isBusy ()
    {
        return this.current != null || !this.waiting.isEmpty();
    }

    public void update (Keys keys)
    {

        if (this.current == null)
        {
            this.current = this.waiting.poll();
            if (this.current == null) return;
            this.current.start(this.scene);
        }

        // hold A or B to make the animations faster
        boolean isFast = this.current.canBeSpedUp() && (keys.isHeld(Button.A) || keys.isHeld(Button.B));
        int updates = isFast ? FAST_SPEED : 1;

        for (int i = 0; i < updates && this.current != null; i++)
        {
            if (this.current.update(this.scene, keys)) this.current = null;
        }

    }

    public void draw (Graphics2D g)
    {
        if (this.current != null) this.current.draw(g, this.scene);
    }

    public void drawOnTop (Graphics2D g)
    {
        if (this.current != null) this.current.drawOnTop(g, this.scene);
    }


    // -------------------- FROM EVENTS TO ANIMATIONS -------------------- //


    public void play (List<GameEvent> events)
    {

        for (int i = 0; i < events.size(); i++) addEvent(events, i);
    }

    private void addEvent (List<GameEvent> events, int index)
    {

        GameEvent event = events.get(index);
        String name = nameOf(events, index);

        switch (event.type)
        {

            case MESSAGE: add(new MessageStep(event.text)); break;

            // attacks
            case MOVE_USED: addMove(events, index); break;
            case HP_CHANGED: addHpChange(event); break;
            case EFFECTIVENESS: addEffectiveness(event); break;

            case FAINTED:
                add(new FaintStep(event.isPlayer));
                add(new MessageStep(fullName(event, name) + " fainted!"));
                if (event.isPlayer) this.isPlayerOnField = false;
                break;

            // changing pokemon
            case SENT_OUT: addSentOut(event, name); break;

            // items
            case ITEM_USED:
                // the text was written after the pokemon evolved => use the old name
                String text = event.text;
                if (event.pokemon != null) text = text.replace(event.pokemon.getName().toUpperCase(), name);
                add(new MessageStep(text));
                if (!hasEvent(events, EventType.LEVEL_UP)) addCandyExp(event);
                break;

            case BALL_THROWN:
                add(new MessageStep("You threw the " + PixelFont.clean(this.game.player.getInventory().getItem(event.itemId).getName()).trim() + "!", MessageStep.SHORT_WAIT, false));
                add(new BallThrowStep(event.itemId, event.amount, hasEvent(events, EventType.CAUGHT)));
                break;

            case CAUGHT:
                add(new MessageStep("Gotcha! " + name + " was caught!", 0, true));
                add(new MessageStep(event.amount > 0 ? name + " joined your party!" : "Your party is full, so " + name + " was sent to the boxes.", 0, true));
                break;

            case BROKE_FREE: add(new MessageStep(event.text)); break;

            // growing
            case EXP_GAINED: addExp(event); break;
            case LEVEL_UP:
                // an Exp Candy has no EXP_GAINED event => fill the bar here
                if (!hasEvent(events, EventType.EXP_GAINED)) add(new ExpStep(event.oldLevel, this.scene.getBattler(true).expPart, 1));
                addLevelUp(event);
                break;
            case EVOLVED: add(new EvolutionStep(event.oldId, event.newId, event.oldName, event.pokemon.getName())); break;

            case MOVE_LEARNED:
                add(new MessageStep(name + " learned " + PokemonNames.ofMove(event.move) + "!", 0, true));
                break;

            case CHOOSE_MOVE_TO_REPLACE:
                add(new MessageStep(name + " wants to learn " + PokemonNames.ofMove(event.move) + ", but it already has 4 moves. Which move should be replaced?", 0, true));
                add(new ReplaceMoveStep(this.game, event.pokemon, event.move));
                break;

            // the end
            case RAN_AWAY: add(new MessageStep("Got away safely!")); break;
            case RUN_FAILED: add(new MessageStep("Can't escape!")); break;
            case WON: addWon(); break;

            case LOST:
                add(new MessageStep("You have no Pokémon left that can fight!"));
                add(new MessageStep("You lost the battle...", 0, true));
                break;

        }

    }


    // -------------------- HELPERS -------------------- //


    // the name of the pokemon at the moment of the event
    // the rules are already finished, so a pokemon that evolves later in the list has its new name by now
    private static String nameOf (List<GameEvent> events, int index)
    {

        Pokemon pokemon = events.get(index).pokemon;
        if (pokemon == null) return "";

        for (int i = index; i < events.size(); i++)
        {
            GameEvent next = events.get(i);
            if (next.type == EventType.EVOLVED && next.pokemon == pokemon) return PokemonNames.ofPokemon(next.oldName);
        }

        return PokemonNames.ofPokemon(pokemon.getName());

    }

    // "PIKIPEK", "The wild PIKIPEK" or "The foe's PIKIPEK"
    private String fullName (GameEvent event, String name)
    {
        if (event.isPlayer) return name;
        return (this.scene.isTrainerBattle() ? "The foe's " : "The wild ") + name;
    }

    private static boolean hasEvent (List<GameEvent> events, EventType type)
    {
        for (GameEvent event : events)
        {
            if (event.type == type) return true;
        }
        return false;
    }

    private void addMove (List<GameEvent> events, int index)
    {

        GameEvent event = events.get(index);
        boolean isHit = false;
        boolean isCritical = false;

        // look at the next events: did the move hit the other side?
        for (int i = index + 1; i < events.size() && events.get(i).type != EventType.MOVE_USED; i++)
        {
            GameEvent next = events.get(i);
            if (next.type == EventType.HP_CHANGED && next.isPlayer != event.isPlayer && next.hpAfter < next.hpBefore) isHit = true;
            if (next.isCritical) isCritical = true;
        }

        add(new MessageStep(fullName(event, nameOf(events, index)) + " used " + PokemonNames.ofMove(event.move) + "!", MessageStep.SHORT_WAIT, false));
        add(new AttackStep(event.isPlayer, event.move.getType(), event.move.getPower(), isHit, isCritical));

    }

    private void addHpChange (GameEvent event)
    {

        // an item was used on a pokemon that is not on the field => there is no bar to move
        if (event.isPlayer && event.pokemon != this.scene.getBattler(true).getPokemon()) return;

        if (event.hpAfter > event.hpBefore) add(new HealStep(event.isPlayer));
        add(new HpStep(event.isPlayer, event.hpBefore, event.hpAfter, event.maxHp));
        if (event.isCritical) add(new MessageStep("A critical hit!"));

    }

    private void addEffectiveness (GameEvent event)
    {
        if (event.effectiveness == 0.0) add(new MessageStep("It has no effect..."));
        else if (event.effectiveness < 1.0) add(new MessageStep("It's not very effective..."));
        else if (event.effectiveness >= 4.0) add(new MessageStep("It's double super effective!"));
        else if (event.effectiveness > 1.0) add(new MessageStep("It's super effective!"));
    }

    private void addSentOut (GameEvent event, String name)
    {

        if (event.isPlayer)
        {
            if (this.isPlayerOnField)
            {
                add(new MessageStep("Come back, " + this.scene.getBattler(true).getName() + "!", MessageStep.SHORT_WAIT, false));
                add(new RecallStep(true));
            }
            add(new MessageStep("I choose you, " + name + "!", MessageStep.SHORT_WAIT, false));
            this.isPlayerOnField = true;
        }

        else add(new MessageStep(this.scene.getEnemyTrainer().getName() + " sent out " + name + "!", MessageStep.SHORT_WAIT, false));

        add(new SendOutStep(event.isPlayer, event.pokemon, event.hpAfter, event.maxHp));

    }

    // the pokemon that starts the battle (is not an event of the rules, because the battle starts with it)
    public void addFirstPokemon (boolean isPlayer, Pokemon pokemon)
    {

        String name = PokemonNames.ofPokemon(pokemon.getName());

        if (isPlayer) add(new MessageStep("I choose you, " + name + "!", MessageStep.SHORT_WAIT, false));
        else add(new MessageStep(this.scene.getEnemyTrainer().getName() + " sent out " + name + "!", MessageStep.SHORT_WAIT, false));

        add(new SendOutStep(isPlayer, pokemon, pokemon.getHp(), pokemon.getMaxHp()));
        if (isPlayer) this.isPlayerOnField = true;

    }

    private void addExp (GameEvent event)
    {

        add(new MessageStep(PokemonNames.ofPokemon(event.oldName) + " gained " + event.amount + " EXP!", 20, false));

        // fill the bar completely if there will be a level up
        double from = BattlerView.expPart(event.pokemon, event.level, event.expBefore);
        double to = BattlerView.expPart(event.pokemon, event.level, event.expAfter);
        add(new ExpStep(event.level, from, to));

    }

    // an Exp Candy without a level up: only the bar moves
    private void addCandyExp (GameEvent event)
    {

        if (!(this.game.player.getInventory().getItem(event.itemId) instanceof ExpItem)) return;

        int level = event.pokemon.getLevel();
        add(new ExpStep(level, this.scene.getBattler(true).expPart, BattlerView.expPart(event.pokemon, level, event.pokemon.getExp())));

    }

    private void addLevelUp (GameEvent event)
    {
        add(new MessageStep(PokemonNames.ofPokemon(event.oldName) + " grew to level " + event.level + "!", 0, false));
        add(new LevelUpStep(event.level, event.statsBefore, event.statsAfter, event.hpAfter));
        add(new ExpStep(event.level, 0, BattlerView.expPart(event.pokemon, event.level, event.pokemon.getExp())));
    }

    private void addWon ()
    {

        if (this.scene.isTrainerBattle())
        {
            add(new PersonLeavesStep(false, true));
            add(new MessageStep("You defeated " + this.scene.getEnemyTrainer().getName() + "!", 0, true));
        }

        else add(new MessageStep("You won the battle!"));

    }

}
