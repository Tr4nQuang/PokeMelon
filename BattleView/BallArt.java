/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Draws the balls that are thrown to catch a Pokémon

 * Method Descriptions:
 * draw: Draws a ball that is turned to the left or right, closed or open
 * drawSmall: Draws the tiny ball that stands for one Pokémon of an enemy trainer
 **/


package BattleView;

import java.awt.Color;
import java.awt.Graphics2D;


public class BallArt
{

    // -------------------- CONSTANTS -------------------- //


    // ids of the balls in item_dataBase.json
    public static final int POKE_BALL = 7;
    public static final int GREAT_BALL = 8;
    public static final int ULTRA_BALL = 9;
    public static final int MASTER_BALL = 10;

    public static final int RADIUS = 6;

    private static final Color OUTLINE = new Color(0x24242e);
    private static final Color BOTTOM = new Color(0xf6f6f6);
    private static final Color BOTTOM_SHADE = new Color(0xc4c8d4);


    // -------------------- DRAWING -------------------- //


    private static Color topColor (int itemId)
    {
        if (itemId == GREAT_BALL) return new Color(0x3c7ce0);
        if (itemId == ULTRA_BALL) return new Color(0x3a3a44);
        if (itemId == MASTER_BALL) return new Color(0x8c48c0);
        return new Color(0xe03c3c);
    }

    // colour of the 2 spots on the top
    private static Color markColor (int itemId)
    {
        if (itemId == GREAT_BALL) return new Color(0xe84848);
        if (itemId == ULTRA_BALL) return new Color(0xf4c830);
        if (itemId == MASTER_BALL) return new Color(0xf078c0);
        return new Color(0xf49090);
    }

    // x, y: centre of the ball | angle: how far it is turned (in radians)
    public static void draw (Graphics2D g, int itemId, int x, int y, double angle, boolean isDark)
    {

        double sin = Math.sin(angle);
        double cos = Math.cos(angle);

        for (int dy = -RADIUS; dy <= RADIUS; dy++)
        {
            for (int dx = -RADIUS; dx <= RADIUS; dx++)
            {

                double distance = Math.sqrt(dx * dx + dy * dy);
                if (distance > RADIUS + 0.4) continue;

                // turn the pixel back => find out which part of the ball it belongs to
                double ballX = dx * cos + dy * sin;
                double ballY = -dx * sin + dy * cos;

                Color color;
                if (distance > RADIUS - 0.7) color = OUTLINE;
                else if (Math.abs(ballX) < 1.6 && Math.abs(ballY) < 1.6) color = BOTTOM;                               // button
                else if (Math.abs(ballY) < 0.8 || (Math.abs(ballX) < 2.6 && Math.abs(ballY) < 2.6)) color = OUTLINE;   // belt
                else if (ballY < 0) color = Math.abs(ballX) > 1.8 && ballY < -2.4 ? markColor(itemId) : topColor(itemId);
                else color = dx + dy > 4 ? BOTTOM_SHADE : BOTTOM;

                g.setColor(isDark ? color.darker() : color);
                g.fillRect(x + dx, y + dy, 1, 1);

            }
        }

    }

    // the 2 halves of an open ball
    public static void drawOpen (Graphics2D g, int itemId, int x, int y)
    {
        g.setColor(OUTLINE);
        g.fillRect(x - 6, y + 1, 13, 4);
        g.fillRect(x - 4, y + 5, 9, 2);
        g.fillRect(x - 6, y - 9, 13, 4);
        g.fillRect(x - 4, y - 11, 9, 2);
        g.setColor(BOTTOM);
        g.fillRect(x - 5, y + 2, 11, 2);
        g.fillRect(x - 3, y + 4, 7, 2);
        g.setColor(topColor(itemId));
        g.fillRect(x - 5, y - 8, 11, 2);
        g.fillRect(x - 3, y - 10, 7, 2);
    }

    // x, y: top left corner
    public static void drawSmall (Graphics2D g, int x, int y, boolean isAlive)
    {
        g.setColor(OUTLINE);
        g.fillRect(x + 2, y, 5, 9);
        g.fillRect(x, y + 2, 9, 5);
        g.fillRect(x + 1, y + 1, 7, 7);
        g.setColor(isAlive ? topColor(POKE_BALL) : new Color(0x6c7078));
        g.fillRect(x + 2, y + 1, 5, 3);
        g.fillRect(x + 1, y + 2, 7, 2);
        g.setColor(isAlive ? BOTTOM : new Color(0x9a9ea8));
        g.fillRect(x + 1, y + 5, 7, 2);
        g.fillRect(x + 2, y + 5, 5, 3);
        g.fillRect(x + 4, y + 4, 1, 1);
    }

}
