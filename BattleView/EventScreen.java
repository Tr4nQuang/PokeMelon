/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: PLACEHOLDER. Shows a list of events outside of battle
 **/


package BattleView;

import java.awt.Graphics2D;
import java.util.ArrayList;
import Engine.GameEvent;
import Screen.*;
import MenuView.*;

public class EventScreen extends GameScreen
{
    private ArrayList<GameEvent> events; private Runnable whenDone;
    public EventScreen (GameContext game, ArrayList<GameEvent> events, Runnable whenDone) { super(game); this.events = events; this.whenDone = whenDone; }
    @Override public boolean isOverlay () { return true; }
    @Override public void update (Keys keys)
    {
        while (!events.isEmpty()) { GameEvent e = events.remove(0); if (!e.text.isEmpty()) { game.openDialog(PixelFont.clean(e.text)); return; } }
        game.screens.close(); if (whenDone != null) whenDone.run();
    }
    @Override public void draw (Graphics2D g) {}
}
