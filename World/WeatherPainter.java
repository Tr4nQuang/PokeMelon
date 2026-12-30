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
import java.awt.image.BufferedImage;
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

    private static final int MIST_SIZE = 256;          // size of the mist picture, it is repeated over the whole screen
    private static final int MIST_SPEED = 6;           // updates until the mist moves by 1 pixel
    private static final int[] MIST_ALPHA = {0, 12, 22}; // how strong the 3 steps of the mist are (0 -> 255)
    private static BufferedImage mistPicture = null;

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

        }

    }

    // the particles belong to the map, not to the screen => they move away when the camera moves
    public void draw (Graphics2D g, String kind, int cameraX, int cameraY)
    {

        if (kind == null) return;

        if (kind.equals("mist"))
        {
            drawMist(g, cameraX, cameraY);
            return;
        }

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

        }

    }

    // -------------------- MIST -------------------- //


    // two layers of the same picture move in different directions, so that the mist seems to change its shape
    private void drawMist (Graphics2D g, int cameraX, int cameraY)
    {

        if (mistPicture == null) mistPicture = createMist();

        int move = (int) (this.time / MIST_SPEED);
        drawRepeated(g, mistPicture, -cameraX + move, -cameraY);
        drawRepeated(g, mistPicture, -cameraX - move / 2 + MIST_SIZE / 3, -cameraY + MIST_SIZE / 2);

    }

    private static void drawRepeated (Graphics2D g, BufferedImage picture, int x, int y)
    {
        for (int drawY = Math.floorMod(y, MIST_SIZE) - MIST_SIZE; drawY < GameScreen.HEIGHT; drawY += MIST_SIZE)
        {
            for (int drawX = Math.floorMod(x, MIST_SIZE) - MIST_SIZE; drawX < GameScreen.WIDTH; drawX += MIST_SIZE) g.drawImage(picture, drawX, drawY, null);
        }
    }

    // waves of different sizes are added together => soft clouds. Whole numbers of waves fit into the picture, so it can be repeated without a border
    private static BufferedImage createMist ()
    {

        BufferedImage picture = new BufferedImage(MIST_SIZE, MIST_SIZE, BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < MIST_SIZE; y++)
        {
            for (int x = 0; x < MIST_SIZE; x++)
            {
                double angleX = 2 * Math.PI * (x / 2) * 2 / MIST_SIZE; // blocks of 2 x 2 pixels
                double angleY = 2 * Math.PI * (y / 2) * 2 / MIST_SIZE;

                double cloud = Math.sin(angleX + 2 * Math.sin(angleY * 2)) + Math.sin(angleY * 3 + 1.5 * Math.sin(angleX * 2)) + 0.5 * Math.sin(angleX * 3 - angleY * 4);
                int step = cloud > 1.3 ? 2 : cloud > 0.5 ? 1 : 0;
                picture.setRGB(x, y, new Color(226, 222, 248, MIST_ALPHA[step]).getRGB());
            }
        }

        return picture;

    }

}
