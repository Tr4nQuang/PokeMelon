/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class lets the player type a gift code

 * Method Descriptions:
 * update: Reads the typed letters. Enter checks the code
 * checkCode: Gives the gift when the code is right (the codes are in Menu/GiftCodeMenu)
 **/


package MenuView;

import java.awt.Graphics2D;

import Menu.GiftCodeMenu;
import Screen.Button;
import Screen.GameContext;
import Screen.GameScreen;
import Screen.Keys;
import Screen.PixelFont;


public class GiftCodeScreen extends GameScreen
{

    // -------------------- FIELDS -------------------- //


    private static final int MAX_LENGTH = 20;

    private String code = "";
    private int time = 0;


    // -------------------- CONSTRUCTORS -------------------- //


    public GiftCodeScreen (GameContext game)
    {
        super(game);
    }


    // -------------------- GAME LOOP -------------------- //


    @Override
    public boolean isOverlay ()
    {
        return true;
    }

    @Override
    public void update (Keys keys)
    {

        this.time++;

        // the codes only have capital letters, so small letters are fine too
        for (char c : keys.getTyped().toUpperCase().toCharArray())
        {
            if (this.code.length() < MAX_LENGTH && c != ' ' && PixelFont.canDraw(c)) this.code += c;
        }

        if (keys.isPressed(Button.ESCAPE)) game.screens.close();

        else if (keys.isRepeated(Button.BACKSPACE))
        {
            if (!this.code.isEmpty()) this.code = this.code.substring(0, this.code.length() - 1);
        }

        else if (keys.isPressed(Button.ENTER)) checkCode();

    }

    private void checkCode ()
    {

        if (this.code.isEmpty()) return;

        if (GiftCodeMenu.redeem(game.player, this.code))
        {
            String[] lines = {"The code is right! You've received 20 of each item and 100,000 PokéCoins!"};
            game.screens.open(new DialogScreen(game, null, lines, () -> game.screens.close()));
        }

        else
        {
            this.code = "";
            game.screens.open(new DialogScreen(game, null, new String[] {"This code does not work. Check the letters and try again."}, null));
        }

    }


    // -------------------- DRAWING -------------------- //


    @Override
    public void draw (Graphics2D g)
    {

        UiBox.drawBox(g, 40, 74, 240, 84);
        PixelFont.drawCenter(g, "GIFT CODE", 160, 85, UiBox.TEXT_BLUE, UiBox.TEXT_SHADOW);

        UiBox.drawPanel(g, 56, 101, 208, 20, UiBox.SELECTED, UiBox.SELECTED_EDGE);
        int end = PixelFont.drawShadow(g, this.code, 64, 107, UiBox.TEXT, UiBox.TEXT_SHADOW);

        if (this.time / 25 % 2 == 0)
        {
            g.setColor(UiBox.TEXT_RED);
            g.fillRect(end + 1, 107, 1, 8);
        }

        PixelFont.drawCenter(g, "Type the code, then press Enter", 160, 129, UiBox.TEXT, UiBox.TEXT_SHADOW);
        PixelFont.drawCenter(g, "Esc: Back", 160, 142, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);

    }

}
