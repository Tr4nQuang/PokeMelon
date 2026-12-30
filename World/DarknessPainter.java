/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Makes a cave dark, except for a circle of light around the player

 * Method Descriptions:
 * draw: Covers the screen with darkness. x, y is the middle of the light
 **/


package World;

import java.awt.*;
import java.awt.image.BufferedImage;

import Screen.GameScreen;


public class DarknessPainter
{

    // -------------------- FIELDS -------------------- //


    private static final int[] RADIUS = {58, 74, 90};       // the light gets weaker in 3 steps
    private static final int[] DARKNESS = {0, 70, 130, 185}; // how dark it is inside of each step, and outside (0 -> 255)

    private final BufferedImage light; // twice as big as the screen, so that it can be moved around


    // -------------------- CONSTRUCTORS -------------------- //


    public DarknessPainter ()
    {

        int width = GameScreen.WIDTH * 2;
        int height = GameScreen.HEIGHT * 2;
        this.light = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < height; y++)
        {
            for (int x = 0; x < width; x++)
            {
                // blocks of 2 x 2 pixels, so that the edge looks like pixel art
                double distance = Math.hypot(x / 2 * 2 - width / 2, y / 2 * 2 - height / 2);

                int step = 0;
                while (step < RADIUS.length && distance > RADIUS[step]) step++;

                this.light.setRGB(x, y, new Color(8, 6, 24, DARKNESS[step]).getRGB());
            }
        }

    }


    // -------------------- OPERATIONS -------------------- //


    public void draw (Graphics2D g, int x, int y)
    {
        g.drawImage(this.light, x - GameScreen.WIDTH, y - GameScreen.HEIGHT, null);
    }

}
