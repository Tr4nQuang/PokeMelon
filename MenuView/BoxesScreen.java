/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: PLACEHOLDER. BoxesScreen
 **/


package MenuView;

import java.awt.Graphics2D;
import Screen.*;

public class BoxesScreen extends GameScreen
{
    public BoxesScreen (GameContext game) { super(game); }
    @Override public void update (Keys keys) { if (keys.isPressed(Button.B)) game.screens.close(); }
    @Override public void draw (Graphics2D g) { UiBox.drawBackground(g, WIDTH, HEIGHT); PixelFont.draw(g, "BoxesScreen", 20, 20, UiBox.TEXT); }
}
