/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: PLACEHOLDER. Party
 **/


package MenuView;

import java.awt.Graphics2D;
import java.util.function.IntConsumer;
import Screen.*;

public class PartyScreen extends GameScreen
{
    public static final int MANAGE = 0;
    public static final int CHOOSE_ANY = 1;
    public static final int CHOOSE_FIGHTER = 2;
    private IntConsumer whenDone;
    public PartyScreen (GameContext game, int mode, IntConsumer whenDone) { super(game); this.whenDone = whenDone; }
    @Override public void update (Keys keys) { if (keys.isPressed(Button.B)) { game.screens.close(); whenDone.accept(-1); } }
    @Override public void draw (Graphics2D g) { UiBox.drawBackground(g, WIDTH, HEIGHT); PixelFont.draw(g, "PartyScreen", 20, 20, UiBox.TEXT); }
}
