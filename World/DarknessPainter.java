/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Makes a cave dark, except for circles of light around the player, the lamps, the fires and the crystals

 * Method Descriptions:
 * draw: Covers the screen with darkness, and leaves out the light around the player (playerX, playerY) and around the objects of the map
 * addLight: Makes the darkness weaker inside of a circle
 * getLightRadius: Returns how far an object shines (0: it does not shine)
 **/


package World;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.Arrays;

import Screen.GameScreen;


public class DarknessPainter
{

    // -------------------- FIELDS -------------------- //


    private static final int TILE = Walker.TILE;
    private static final int BLOCK = 2;                       // the darkness is made of blocks of 2 x 2 pixels, so that the edge looks like pixel art
    private static final int COLS = GameScreen.WIDTH / BLOCK + 1;
    private static final int ROWS = GameScreen.HEIGHT / BLOCK + 1;

    private static final int PLAYER_LIGHT = 90;               // how far (in pixels) the light reaches
    private static final int CAMPFIRE_LIGHT = 60;
    private static final int LAMP_LIGHT = 52;
    private static final int DOOR_LIGHT = 48;
    private static final int TORCH_LIGHT = 44;
    private static final int BIG_CRYSTAL_LIGHT = 34;
    private static final int CRYSTAL_LIGHT = 22;

    private static final double[] STEPS = {0.64, 0.82, 1.0};  // the light gets weaker in 3 steps
    private static final int[] DARKNESS = {0, 70, 130, 185};  // how dark it is inside of each step, and outside (0 -> 255)
    private static final int DARK_COLOR = new Color(8, 6, 24).getRGB() & 0xFFFFFF;

    private final BufferedImage image = new BufferedImage(COLS, ROWS, BufferedImage.TYPE_INT_ARGB);
    private final int[] pixels = ((DataBufferInt) this.image.getRaster().getDataBuffer()).getData();


    // -------------------- OPERATIONS -------------------- //


    public void draw (Graphics2D g, AreaMap map, int cameraX, int cameraY, int playerX, int playerY)
    {

        // the blocks move together with the map, otherwise the edge of a lamp light would shake while walking
        int left = Math.floorDiv(cameraX, BLOCK) * BLOCK;
        int top = Math.floorDiv(cameraY, BLOCK) * BLOCK;

        Arrays.fill(this.pixels, getColor(STEPS.length));
        addLight(playerX - left, playerY - top, PLAYER_LIGHT);

        for (AreaMap.PlacedObject object : map.objects)
        {

            int radius = getLightRadius(object.name);
            if (radius == 0) continue;

            ObjectArt art = ObjectArt.get(object.name);
            int x = object.x * TILE + art.getCols() * TILE / 2;
            int y = (object.y + 1) * TILE - art.getHeight() * 2 / 3; // the flame or the lamp is in the upper part of the picture

            // a building only shines at its door
            if (art.getDoor() != null)
            {
                x = (object.x + art.getDoor()[0]) * TILE + TILE / 2;
                y = (object.y - art.getRows() + 1 + art.getDoor()[1]) * TILE + TILE / 2;
            }

            addLight(x - left, y - top, radius);

        }

        g.drawImage(this.image, left - cameraX, top - cameraY, COLS * BLOCK, ROWS * BLOCK, null);

    }

    private void addLight (int x, int y, int radius)
    {

        // only look at the blocks around the light
        int firstCol = Math.max(0, (x - radius) / BLOCK);
        int lastCol = Math.min(COLS - 1, (x + radius) / BLOCK);
        int firstRow = Math.max(0, (y - radius) / BLOCK);
        int lastRow = Math.min(ROWS - 1, (y + radius) / BLOCK);

        for (int row = firstRow; row <= lastRow; row++)
        {
            for (int col = firstCol; col <= lastCol; col++)
            {

                double distance = Math.hypot(col * BLOCK - x, row * BLOCK - y);

                int step = 0;
                while (step < STEPS.length && distance > radius * STEPS[step]) step++;

                // where two lights meet, the brighter one counts
                int place = row * COLS + col;
                if (DARKNESS[step] < this.pixels[place] >>> 24) this.pixels[place] = getColor(step);

            }
        }

    }

    private static int getColor (int step)
    {
        return DARKNESS[step] << 24 | DARK_COLOR;
    }

    private static int getLightRadius (String objectName)
    {
        switch (objectName)
        {
            case "campfire": return CAMPFIRE_LIGHT;
            case "lamp_post": return LAMP_LIGHT;
            case "pokemon_centre": return DOOR_LIGHT;
            case "torch": return TORCH_LIGHT;
            case "crystal_blue_big": case "crystal_purple_big": return BIG_CRYSTAL_LIGHT;
            case "crystal_blue": case "crystal_purple": return CRYSTAL_LIGHT;
            default: return 0;
        }
    }

}
