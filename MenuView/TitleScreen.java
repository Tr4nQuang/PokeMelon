/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: PLACEHOLDER. Title
 **/


package MenuView;

import java.awt.Graphics2D;
import Screen.*;

public class TitleScreen extends GameScreen
{
    public TitleScreen (GameContext game) { super(game); }
    @Override public void update (Keys keys)
    {
        if (!keys.isPressed(Button.A)) return;
        if (game.loadGame()) game.enterWorld(); else game.screens.open(new NewGameScreen(game));
    }
    @Override public void draw (Graphics2D g) { UiBox.drawBackground(g, WIDTH, HEIGHT); PixelFont.drawBig(g, "PokeMelon", 90, 80, 3, UiBox.TEXT); }
}
