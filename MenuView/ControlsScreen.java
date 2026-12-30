/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class shows which keys the game uses
 **/


package MenuView;

import java.awt.Graphics2D;

import Screen.Button;
import Screen.GameContext;
import Screen.GameScreen;
import Screen.Keys;
import Screen.PixelFont;


public class ControlsScreen extends GameScreen
{

    private static final String[][] CONTROLS = {
        {"Arrow keys or WASD", "Walk, choose"},
        {"Shift", "Run"},
        {"Z, Enter or Space", "Talk, read, select"},
        {"X, Backspace or Esc", "Back"},
        {"M, Tab or Esc", "Open the menu"},
    };

    private static final String[] TIPS = {
        "Walk through tall grass to meet wild Pokémon.",
        "Trainers fight you when they see you.",
        "The nurse in a Pokémon Centre heals your party.",
        "A bus stop takes you to the other areas.",
    };


    public ControlsScreen (GameContext game)
    {
        super(game);
    }

    @Override
    public void update (Keys keys)
    {
        if (keys.isPressed(Button.A) || keys.isPressed(Button.B)) game.screens.close();
    }

    @Override
    public void draw (Graphics2D g)
    {

        UiBox.drawBackground(g, 320, 240);
        UiBox.drawHeader(g, 320, "CONTROLS");
        UiBox.drawBox(g, 6, 26, 308, 108);

        for (int i = 0; i < CONTROLS.length; i++)
        {
            int y = 34 + i * 19;
            UiBox.drawPanel(g, 14, y, 138, 16, UiBox.CARD, UiBox.CARD_EDGE);
            PixelFont.drawCenter(g, CONTROLS[i][0], 83, y + 4, UiBox.TEXT, UiBox.TEXT_SHADOW);
            PixelFont.drawShadow(g, CONTROLS[i][1], 164, y + 4, UiBox.TEXT, UiBox.TEXT_SHADOW);
        }

        UiBox.drawBox(g, 6, 138, 308, 84);

        for (int i = 0; i < TIPS.length; i++)
        {
            PixelFont.draw(g, "•", 18, 150 + i * 16, UiBox.TEXT_RED);
            PixelFont.drawShadow(g, TIPS[i], 28, 150 + i * 16, UiBox.TEXT, UiBox.TEXT_SHADOW);
        }

        UiBox.drawFooter(g, 320, 240, "X: Back");

    }

}
