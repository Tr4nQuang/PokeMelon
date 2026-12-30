/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Shows level ups, evolutions and new moves OUTSIDE of a battle (after using an Exp Candy), with the same animations as in a battle

 * Method Descriptions:
 * EventScreen: Receives the events that Battle.playItemOutside returned
 * update: Plays the events, then closes the screen
 * draw: Draws the Pokémon in the area of the player, looking at the player
 **/


package BattleView;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import Engine.GameEvent;
import Inventory.Item;
import Inventory.Item_Types.ExpItem;
import Map.Area;
import Pokemon.Pokemon;
import Screen.GameContext;
import Screen.GameScreen;
import Screen.Keys;


public class EventScreen extends GameScreen
{

    // -------------------- CONSTANTS -------------------- //


    private static final Color SHADOW = new Color(0, 0, 0, 60);
    private static final int SHADOW_EDGE = 4; // the shadow is a little wider than the pokemon


    // -------------------- FIELDS -------------------- //


    private Runnable whenDone;
    private BattleScene scene;
    private EventPlayer eventPlayer;
    private boolean isClosed = false;


    // -------------------- CONSTRUCTORS -------------------- //


    public EventScreen (GameContext game, ArrayList<GameEvent> events, Runnable whenDone)
    {

        super(game);
        this.whenDone = whenDone;

        Area area = game.player.getCurrentArea();
        this.scene = new BattleScene(area == null ? null : area.getName(), area == null ? -1 : area.getType(), null);
        this.eventPlayer = new EventPlayer(game, this.scene);

        Pokemon pokemon = findPokemon(events);

        if (pokemon != null)
        {
            showPokemonBefore(pokemon, events);
            this.scene.getBattler(true).isInfoVisible = true;
        }

        this.eventPlayer.play(events);

    }

    private static Pokemon findPokemon (ArrayList<GameEvent> events)
    {
        for (GameEvent event : events)
        {
            if (event.pokemon != null) return event.pokemon;
        }
        return null;
    }

    // how much EXP the used item gave (0: it was not an Exp Candy)
    private int getCandyExp (ArrayList<GameEvent> events)
    {

        for (GameEvent event : events)
        {
            if (event.type != Engine.EventType.ITEM_USED) continue;
            Item item = this.game.player.getInventory().getItem(event.itemId);
            if (item instanceof ExpItem) return ((ExpItem) item).getExpAmount();
        }

        return 0;

    }

    // the pokemon object is already changed by the rules => go back to how it looked before
    private void showPokemonBefore (Pokemon pokemon, ArrayList<GameEvent> events)
    {

        BattlerView battler = this.scene.getBattler(true);
        battler.show(pokemon, pokemon.getHp(), pokemon.getMaxHp());
        boolean isFirstLevelUp = true;
        int oldExp = pokemon.getExp() - getCandyExp(events);
        battler.expPart = BattlerView.expPart(pokemon, pokemon.getLevel(), oldExp);

        for (GameEvent event : events)
        {
            if (event.type == Engine.EventType.EVOLVED) battler.setPicture(event.oldId, event.oldName);

            if (event.type == Engine.EventType.EXP_GAINED)
            {
                battler.level = event.level;
                battler.expPart = BattlerView.expPart(pokemon, event.level, event.expBefore);
            }

            if (event.type == Engine.EventType.LEVEL_UP && isFirstLevelUp)
            {
                isFirstLevelUp = false;
                battler.level = event.oldLevel;
                battler.expPart = BattlerView.expPart(pokemon, event.oldLevel, oldExp);
                battler.maxHp = event.statsBefore[0];
                battler.hp = Math.min(event.hpBefore, event.statsBefore[0]);
            }

            if (event.type == Engine.EventType.HP_CHANGED)
            {
                battler.maxHp = event.maxHp;
                battler.hp = event.hpBefore;
            }
        }

    }


    // -------------------- UPDATE & DRAW -------------------- //


    @Override
    public void update (Keys keys)
    {

        if (this.isClosed) return;
        this.scene.update();

        if (this.eventPlayer.isBusy())
        {
            this.eventPlayer.update(keys);
            return;
        }

        this.isClosed = true;
        this.game.screens.close(this);
        if (this.whenDone != null) this.whenDone.run();

    }

    @Override
    public void draw (Graphics2D g)
    {

        this.scene.draw(g);
        BattlerView battler = this.scene.getBattler(true);

        if (battler.getPokemon() != null)
        {
            BufferedImage picture = PokemonSprites.getFront(battler.getPictureId());
            int[] stand = PokemonSprites.getStand(picture);
            int x = battler.groundX() - picture.getWidth() / 2;

            g.setColor(SHADOW);
            g.fillOval(x + stand[0] - SHADOW_EDGE, battler.groundY() - 5, stand[1] - stand[0] + 1 + SHADOW_EDGE * 2, 9);
            g.drawImage(picture, x, battler.groundY() - PokemonSprites.getFeet(picture) - 1, null);
        }

        this.eventPlayer.draw(g);
        this.scene.drawBoxes(g);
        this.eventPlayer.drawOnTop(g);

    }

}
