/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Draws small flying things over the map: snow, ash, leaves, sparks and mist

 * Method Descriptions:
 * update: Moves every particle a little bit
 * draw: Draws the particles
 **/


package World;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Random;

import Screen.GameScreen;


public class WeatherPainter
{

    // -------------------- FIELDS -------------------- //


    private static final int PARTICLES = 60;
    private static final Color SNOW = new Color(255, 255, 255, 230);
    private static final Color SNOW_SMALL = new Color(225, 238, 250, 200);
    private static final Color ASH = new Color(120, 112, 116, 200);
    private static final Color EMBER = new Color(255, 140, 50, 220);
    private static final Color LEAF_LIGHT = new Color(160, 200, 80, 230);
    private static final Color LEAF_DARK = new Color(96, 152, 56, 230);
    private static final Color SPARK = new Color(255, 236, 110);
    private static final Color MIST = new Color(255, 255, 255, 26);

    private final double[] x = new double[PARTICLES];
    private final double[] y = new double[PARTICLES];
    private long time = 0;


    // -------------------- CONSTRUCTORS -------------------- //


    public WeatherPainter ()
    {
        Random random = new Random();
        for (int i = 0; i < PARTICLES; i++)
        {
            this.x[i] = random.nextInt(GameScreen.WIDTH);
            this.y[i] = random.nextInt(GameScreen.HEIGHT);
        }
    }


    // -------------------- OPERATIONS -------------------- //


    public void update (String kind)
    {

        this.time++;
        if (kind == null) return;

        for (int i = 0; i < PARTICLES; i++)
        {

            double sway = Math.sin((this.time + i * 37) / 40.0);

            if (kind.equals("snow"))   { this.x[i] += sway * 0.4 - 0.2;  this.y[i] += 0.5 + i % 3 * 0.25; }
            if (kind.equals("ash"))    { this.x[i] += sway * 0.3 + 0.25; this.y[i] += (i % 6 == 0 ? -0.6 : 0.35 + i % 3 * 0.12); } // every 6th one is an ember that flies up
            if (kind.equals("leaves")) { this.x[i] += 0.5 + sway * 0.6;  this.y[i] += 0.35 + i % 3 * 0.1; }
            if (kind.equals("mist"))   { this.x[i] += 0.15 + i % 3 * 0.08; }

        }

    }

    // the particles belong to the map, not to the screen => they move away when the camera moves
    public void draw (Graphics2D g, String kind, int cameraX, int cameraY)
    {

        if (kind == null) return;

        for (int i = 0; i < PARTICLES; i++)
        {

            int drawX = Math.floorMod((int) this.x[i] - cameraX, GameScreen.WIDTH + 16) - 8;
            int drawY = Math.floorMod((int) this.y[i] - cameraY, GameScreen.HEIGHT + 16) - 8;

            if (kind.equals("snow"))
            {
                g.setColor(i % 3 == 0 ? SNOW : SNOW_SMALL);
                int size = i % 3 == 0 ? 2 : 1;
                g.fillRect(drawX, drawY, size, size);
            }

            if (kind.equals("ash"))
            {
                g.setColor(i % 6 == 0 ? EMBER : ASH);
                g.fillRect(drawX, drawY, 1 + i % 2, 1);
            }

            if (kind.equals("leaves") && i % 4 == 0)
            {
                g.setColor(i % 8 == 0 ? LEAF_LIGHT : LEAF_DARK);
                boolean isFlat = (this.time / 12 + i) % 2 == 0; // the leaf turns while falling
                g.fillRect(drawX, drawY, isFlat ? 3 : 2, isFlat ? 1 : 2);
            }

            // a spark is only visible for a moment
            if (kind.equals("sparks") && i % 3 == 0 && (this.time + i * 29) % 90 < 8)
            {
                g.setColor(SPARK);
                g.fillRect(drawX, drawY - 1, 1, 3);
                g.fillRect(drawX - 1, drawY, 3, 1);
            }

            if (kind.equals("mist") && i % 5 == 0)
            {
                g.setColor(MIST);
                int width = 70 + i;
                int mistX = Math.floorMod((int) this.x[i] - cameraX, GameScreen.WIDTH + width) - width;
                g.fillRect(mistX, drawY, width, 9);
                g.fillRect(mistX + 8, drawY - 4, width - 16, 17);
            }

        }

    }

}
