/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: The menu of a battle: FIGHT, BAG, POKÉMON and RUN

 * Method Descriptions:
 * update: Moves the red arrow. Returns the chosen option (see MenuOption), or NOTHING
 * draw: Draws the menu on the right side of the message box
 **/


package BattleView;

import java.awt.Color;
import java.awt.Graphics2D;

import Menu.MenuOption;
import MenuView.UiBox;
import Screen.Button;
import Screen.Keys;
import Screen.PixelFont;


public class ActionMenu
{

    // -------------------- CONSTANTS -------------------- //


    public static final int NOTHING = -1;

    private static final int[] OPTIONS = {MenuOption.BATTLE_FIGHT, MenuOption.BATTLE_BAG, MenuOption.BATTLE_POKEMON, MenuOption.BATTLE_RUN};
    private static final String[] NAMES = {"FIGHT", "BAG", "POKÉMON", "RUN"};
    private static final Color[] COLORS = {new Color(0xd8485a), new Color(0xd89030), new Color(0x4fa36b), new Color(0x4a7fc8)};

    private static final int X = 146, Y = BattleScene.HEIGHT, WIDTH = 174;
    private static final int BUTTON_WIDTH = 80, BUTTON_HEIGHT = 25;


    // -------------------- FIELDS -------------------- //


    private int selected = 0; // 0: top left | 1: top right | 2: bottom left | 3: bottom right


    // -------------------- UPDATE & DRAW -------------------- //


    public int update (Keys keys)
    {

        if (keys.isRepeated(Button.LEFT) && this.selected % 2 == 1) this.selected--;
        else if (keys.isRepeated(Button.RIGHT) && this.selected % 2 == 0) this.selected++;
        else if (keys.isRepeated(Button.UP) && this.selected >= 2) this.selected -= 2;
        else if (keys.isRepeated(Button.DOWN) && this.selected < 2) this.selected += 2;

        if (keys.isPressed(Button.A)) return OPTIONS[this.selected];

        // B jumps to RUN, like in the real games
        if (keys.isPressed(Button.B)) this.selected = OPTIONS.length - 1;
        return NOTHING;

    }

    public void draw (Graphics2D g)
    {

        UiBox.drawBox(g, X, Y, WIDTH, BattleScene.MESSAGE_HEIGHT);

        for (int i = 0; i < OPTIONS.length; i++)
        {

            int x = X + 6 + (i % 2) * (BUTTON_WIDTH + 2);
            int y = Y + 6 + (i / 2) * (BUTTON_HEIGHT + 2);
            boolean isSelected = i == this.selected;

            UiBox.drawPanel(g, x, y, BUTTON_WIDTH, BUTTON_HEIGHT, isSelected ? COLORS[i] : UiBox.CARD, isSelected ? COLORS[i].darker() : UiBox.CARD_EDGE);
            PixelFont.drawShadow(g, NAMES[i], x + 20, y + 9, isSelected ? UiBox.WHITE : UiBox.TEXT, isSelected ? COLORS[i].darker() : UiBox.TEXT_SHADOW);
            if (isSelected) PixelFont.draw(g, "▶", x + 8, y + 9, UiBox.WHITE);

        }

    }

}
