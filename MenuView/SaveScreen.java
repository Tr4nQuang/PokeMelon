/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: PLACEHOLDER. SaveScreen
 **/


package MenuView;

import java.awt.Graphics2D;
import Screen.*;

public class SaveScreen extends GameScreen
{
    public SaveScreen (GameContext game) { super(game); }
    @Override public void update (Keys keys) { if (keys.isPressed(Button.B)) game.screens.close(); }
    @Override public void draw (Graphics2D g) { UiBox.drawBackground(g, WIDTH, HEIGHT); PixelFont.draw(g, "SaveScreen", 20, 20, UiBox.TEXT); }
}
