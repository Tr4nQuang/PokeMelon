/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: The menu for choosing a move, with the type, power and PP of the selected move

 * Method Descriptions:
 * update: Moves the red arrow. Returns the index of the chosen move (0 to 3), BACK, or NOTHING
 * draw: Draws the 4 moves on the left and the details on the right
 **/


package BattleView;

import java.awt.Color;
import java.awt.Graphics2D;

import Engine.TypeChart;
import MenuView.UiBox;
import Move.Move;
import Pokemon.Pokemon;
import Screen.Button;
import Screen.Keys;
import Screen.PixelFont;


public class MoveMenu
{

    // -------------------- CONSTANTS -------------------- //


    public static final int NOTHING = -1;
    public static final int BACK = -2;

    private static final int Y = BattleScene.HEIGHT;
    private static final int LIST_WIDTH = 232;
    private static final int DETAILS_WIDTH = BattleScene.WIDTH - LIST_WIDTH;
    private static final int BUTTON_WIDTH = 109, BUTTON_HEIGHT = 25;

    private static final Color GOOD = new Color(0x2c9048);


    // -------------------- FIELDS -------------------- //


    private int selected = 0;
    private TypeChart typeChart = new TypeChart();


    // -------------------- UPDATE & DRAW -------------------- //


    public int update (Keys keys, Pokemon pokemon)
    {

        Move[] moves = pokemon.getMoveActivated();
        if (moves[this.selected] == null) this.selected = 0; // the pokemon was changed

        int next = this.selected;
        if (keys.isRepeated(Button.LEFT) && this.selected % 2 == 1) next--;
        else if (keys.isRepeated(Button.RIGHT) && this.selected % 2 == 0) next++;
        else if (keys.isRepeated(Button.UP) && this.selected >= 2) next -= 2;
        else if (keys.isRepeated(Button.DOWN) && this.selected < 2) next += 2;

        if (moves[next] != null) this.selected = next;

        if (keys.isPressed(Button.B)) return BACK;
        if (keys.isPressed(Button.A) && moves[this.selected] != null && moves[this.selected].getCurrentPP() > 0) return this.selected;
        return NOTHING;

    }

    public void draw (Graphics2D g, Pokemon pokemon, Pokemon enemy)
    {

        Move[] moves = pokemon.getMoveActivated();
        UiBox.drawBox(g, 0, Y, LIST_WIDTH, BattleScene.MESSAGE_HEIGHT);

        for (int i = 0; i < moves.length; i++)
        {

            int x = 6 + (i % 2) * (BUTTON_WIDTH + 2);
            int y = Y + 6 + (i / 2) * (BUTTON_HEIGHT + 2);
            boolean isSelected = i == this.selected;

            UiBox.drawCard(g, x, y, BUTTON_WIDTH, BUTTON_HEIGHT, isSelected && moves[i] != null);

            if (moves[i] == null)
            {
                PixelFont.draw(g, "-", x + BUTTON_WIDTH / 2, y + 9, UiBox.TEXT_GREY);
                continue;
            }

            // coloured stripe of the type
            g.setColor(UiBox.typeColor(moves[i].getType()));
            g.fillRect(x + 2, y + 2, 4, BUTTON_HEIGHT - 4);

            Color color = moves[i].getCurrentPP() > 0 ? UiBox.TEXT : UiBox.TEXT_GREY;
            PixelFont.draw(g, PixelFont.fit(PokemonNames.ofMove(moves[i]), BUTTON_WIDTH - 20), x + 16, y + 9, color);
            if (isSelected) UiBox.drawCursor(g, x + 9, y + 9);

        }

        drawDetails(g, moves[this.selected], enemy);

    }

    private void drawDetails (Graphics2D g, Move move, Pokemon enemy)
    {

        UiBox.drawBox(g, LIST_WIDTH, Y, DETAILS_WIDTH, BattleScene.MESSAGE_HEIGHT);
        if (move == null) return;

        int x = LIST_WIDTH + 9;
        int right = BattleScene.WIDTH - 9;

        UiBox.drawType(g, move.getType(), LIST_WIDTH + (DETAILS_WIDTH - UiBox.TYPE_WIDTH) / 2, Y + 8);

        PixelFont.draw(g, "PP", x, Y + 23, UiBox.TEXT);
        Color ppColor = move.getCurrentPP() * 4 <= move.getMaxPP() ? UiBox.TEXT_RED : UiBox.TEXT;
        PixelFont.drawRight(g, move.getCurrentPP() + "/" + move.getMaxPP(), right, Y + 23, ppColor, UiBox.TEXT_SHADOW);

        PixelFont.draw(g, "Power", x, Y + 35, UiBox.TEXT);
        PixelFont.drawRight(g, "" + move.getPower(), right, Y + 35, UiBox.TEXT, UiBox.TEXT_SHADOW);

        // how well does this type work against the enemy?
        double effectiveness = this.typeChart.calculateEffectiveness(this.typeChart.translateType(move.getType()), enemy);
        if (effectiveness == 0) PixelFont.draw(g, "No effect", x, Y + 48, UiBox.TEXT_GREY);
        else if (effectiveness < 1) PixelFont.draw(g, "Weak hit", x, Y + 48, UiBox.TEXT_RED);
        else if (effectiveness > 1) PixelFont.draw(g, "Strong hit", x, Y + 48, GOOD);
        else PixelFont.draw(g, "Normal hit", x, Y + 48, UiBox.TEXT);

    }

}
