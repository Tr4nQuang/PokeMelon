/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: PLACEHOLDER. Bag
 **/


package MenuView;

import java.awt.Graphics2D;
import java.util.function.BiConsumer;
import Engine.Battle;
import Pokemon.Pokemon;
import Screen.*;

public class BagScreen extends GameScreen
{
    private BiConsumer<Integer, Pokemon> whenDone;
    public BagScreen (GameContext game, Battle battle, BiConsumer<Integer, Pokemon> whenDone) { super(game); this.whenDone = whenDone; }
    @Override public void update (Keys keys) { if (keys.isPressed(Button.B)) { game.screens.close(); if (whenDone != null) whenDone.accept(0, null); } }
    @Override public void draw (Graphics2D g) { UiBox.drawBackground(g, WIDTH, HEIGHT); PixelFont.draw(g, "BagScreen", 20, 20, UiBox.TEXT); }
}
