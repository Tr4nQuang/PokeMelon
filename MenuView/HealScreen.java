/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class shows the short healing animation of the Pokémon Centre: one Poké Ball per Pokémon, then they all blink

 * Method Descriptions:
 * update: Counts the time (faster while A or B is held), and calls whenDone at the end
 * drawBall: Draws a small Poké Ball
 **/


package MenuView;

import java.awt.Color;
import java.awt.Graphics2D;

import Screen.Button;
import Screen.GameContext;
import Screen.GameScreen;
import Screen.Keys;


public class HealScreen extends GameScreen
{

    // -------------------- FIELDS -------------------- //


    private static final int BALL_TIME = 18;   // updates between 2 balls
    private static final int BLINK_TIME = 80;  // updates of blinking at the end
    private static final int FAST_SPEED = 4;   // holding A or B makes it 4 times faster, as in a battle

    private static final Color BALL_RED = new Color(0xd8485a);
    private static final Color BALL_LIGHT = new Color(0xffd0d0);

    private final Runnable whenDone;
    private int time = 0;


    // -------------------- CONSTRUCTORS -------------------- //


    public HealScreen (GameContext game, Runnable whenDone)
    {
        super(game);
        this.whenDone = whenDone;
    }


    // -------------------- GAME LOOP -------------------- //


    @Override
    public boolean isOverlay ()
    {
        return true;
    }

    private int blinkStart ()
    {
        return game.player.getParty().getSize() * BALL_TIME + 10;
    }

    @Override
    public void update (Keys keys)
    {

        this.time += keys.isHeld(Button.A) || keys.isHeld(Button.B) ? FAST_SPEED : 1;

        if (this.time > blinkStart() + BLINK_TIME)
        {
            game.screens.close();
            this.whenDone.run();
        }

    }


    // -------------------- DRAWING -------------------- //


    @Override
    public void draw (Graphics2D g)
    {

        int size = game.player.getParty().getSize();
        boolean isBlinking = this.time > blinkStart();
        boolean isBright = isBlinking && (this.time - blinkStart()) / 10 % 2 == 0;

        UiBox.drawBox(g, 90, 176, 140, 50);

        for (int i = 0; i < 6; i++)
        {

            int x = 101 + i * 20;

            // empty place of the machine
            g.setColor(UiBox.CARD_EDGE);
            g.fillRect(x + 1, 208, 14, 3);

            // the ball falls into its place
            int age = this.time - i * BALL_TIME;
            if (i < size && age > 0) drawBall(g, x + 1, 193 - Math.max(0, 6 - age), isBright);

        }

    }

    private static void drawBall (Graphics2D g, int x, int y, boolean isBright)
    {

        for (int row = 0; row < 14; row++)
        {

            // half of the width of this row of the circle
            int half = (int) Math.round(Math.sqrt(49 - (row - 6.5) * (row - 6.5)));

            g.setColor(UiBox.TEXT);
            g.fillRect(x + 7 - half, y + row, half * 2, 1);

            if (row == 0 || row == 13 || row == 6 || row == 7) continue;
            g.setColor(row < 6 ? (isBright ? BALL_LIGHT : BALL_RED) : UiBox.WHITE);
            g.fillRect(x + 8 - half, y + row, half * 2 - 2, 1);

        }

        g.setColor(isBright ? BALL_LIGHT : UiBox.WHITE);
        g.fillRect(x + 6, y + 6, 2, 2);

    }

}
