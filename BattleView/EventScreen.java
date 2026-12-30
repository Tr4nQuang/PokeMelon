/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Shows level ups, evolutions and new moves OUTSIDE of a battle (after using an Exp Candy), with the same animations as in a battle

 * Method Descriptions:
 * EventScreen: Receives the events that Battle.playItemOutside returned
 * update: Plays the events, then closes the screen
 * draw: Draws the Pokémon on a quiet background
 **/


package BattleView;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import Engine.GameEvent;
import MenuView.UiBox;
import Pokemon.Pokemon;
import Screen.GameContext;
import Screen.GameScreen;
import Screen.Keys;


public class EventScreen extends GameScreen
{

    // -------------------- CONSTANTS -------------------- //


    private static final int CENTER_X = 92;
    private static final int GROUND = 128;


    // -------------------- FIELDS -------------------- //


    private Runnable whenDone;
    private BattleScene scene = new BattleScene(null, -1, null);
    private EventPlayer eventPlayer;
    private boolean isClosed = false;


    // -------------------- CONSTRUCTORS -------------------- //


    public EventScreen (GameContext game, ArrayList<GameEvent> events, Runnable whenDone)
    {

        super(game);
        this.whenDone = whenDone;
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

    // the pokemon object is already changed by the rules => go back to how it looked before
    private void showPokemonBefore (Pokemon pokemon, ArrayList<GameEvent> events)
    {

        BattlerView battler = this.scene.getBattler(true);
        battler.show(pokemon, pokemon.getHp(), pokemon.getMaxHp());
        boolean isFirstLevelUp = true;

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
                battler.expPart = 0;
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
        this.game.screens.close();
        if (this.whenDone != null) this.whenDone.run();

    }

    @Override
    public void draw (Graphics2D g)
    {

        UiBox.drawBackground(g, BattleScene.WIDTH, BattleScene.HEIGHT);
        BattlerView battler = this.scene.getBattler(true);

        if (battler.getPokemon() != null)
        {
            UiBox.drawPanel(g, 24, 20, 136, 124, UiBox.PAPER, UiBox.FRAME_DARK);
            g.setColor(UiBox.FRAME_LIGHT);
            g.fillOval(CENTER_X - 50, GROUND - 9, 100, 18);

            BufferedImage picture = PokemonSprites.getFront(battler.getPictureId());
            g.drawImage(picture, CENTER_X - picture.getWidth() / 2, GROUND - PokemonSprites.getFeet(picture) - 1, null);
        }

        this.eventPlayer.draw(g);
        this.scene.drawBoxes(g);
        this.eventPlayer.drawOnTop(g);

    }

}
