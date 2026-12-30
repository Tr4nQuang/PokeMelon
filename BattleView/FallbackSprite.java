/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Draws a simple creature in the colour of a type. It takes the place of a Pokémon until its real picture is downloaded, or when there is no internet

 * Method Descriptions:
 * draw: Creates the picture (the id decides the shape of the ears, so that not every creature looks the same)
 * drawBody & drawEars & drawFace: Draw the parts of the creature
 **/


package BattleView;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import MenuView.UiBox;


public class FallbackSprite
{

    // -------------------- CONSTANTS -------------------- //


    private static final int GRID = PokemonSprites.SIZE / 2; // the creature is drawn small (48 x 48), then every pixel becomes 2 x 2
    private static final int CENTER = GRID / 2;
    private static final Color OUTLINE = new Color(0x2c2c3c);


    // -------------------- DRAWING -------------------- //


    public static BufferedImage draw (int pokemonId, String type, boolean isBack)
    {

        Color color = UiBox.typeColor(type);
        Color light = mix(color, Color.WHITE, 0.35);
        Color dark = mix(color, Color.BLACK, 0.25);

        BufferedImage small = new BufferedImage(GRID, GRID, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = small.createGraphics();

        drawEars(g, pokemonId % 4, color, dark);
        drawBody(g, color, light, dark);
        if (!isBack) drawFace(g, light);

        g.dispose();

        BufferedImage picture = new BufferedImage(PokemonSprites.SIZE, PokemonSprites.SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D big = picture.createGraphics();
        big.drawImage(small, 0, 0, PokemonSprites.SIZE, PokemonSprites.SIZE, null);
        big.dispose();

        return picture;

    }

    private static void drawBody (Graphics2D g, Color color, Color light, Color dark)
    {

        // feet
        fillCircle(g, CENTER - 6, 43, 4, 3, dark);
        fillCircle(g, CENTER + 6, 43, 4, 3, dark);

        // round body with a light spot
        fillCircle(g, CENTER, 31, 13, 12, color);
        g.setColor(light);
        g.fillOval(CENTER - 9, 21, 8, 6);

        // arms
        fillCircle(g, CENTER - 13, 32, 3, 4, dark);
        fillCircle(g, CENTER + 13, 32, 3, 4, dark);

    }

    private static void drawEars (Graphics2D g, int shape, Color color, Color dark)
    {

        for (int side = -1; side <= 1; side += 2)
        {
            if (shape == 0) fillCircle(g, CENTER + side * 9, 19, 4, 5, color);  // round ears
            if (shape == 1) fillCircle(g, CENTER + side * 6, 15, 3, 9, color);  // long ears
            if (shape == 2) fillSpike(g, CENTER + side * 8, 10, dark);          // horns
        }

        if (shape == 3) fillSpike(g, CENTER, 8, dark);                          // one horn

    }

    private static void drawFace (Graphics2D g, Color light)
    {

        // belly
        g.setColor(light);
        g.fillOval(CENTER - 6, 33, 12, 9);

        // eyes and mouth
        for (int side = -1; side <= 1; side += 2)
        {
            int x = CENTER + side * 5 - 1;
            g.setColor(OUTLINE);
            g.fillRect(x, 26, 3, 4);
            g.setColor(Color.WHITE);
            g.fillRect(x, 26, 1, 2);
        }

        g.setColor(OUTLINE);
        g.fillRect(CENTER - 1, 31, 3, 1);

    }


    // -------------------- HELPERS -------------------- //


    // a filled circle with a dark outline (x, y: centre | rx, ry: half of the width and height)
    private static void fillCircle (Graphics2D g, int x, int y, int rx, int ry, Color color)
    {
        g.setColor(OUTLINE);
        g.fillOval(x - rx - 1, y - ry - 1, 2 * rx + 3, 2 * ry + 3);
        g.setColor(color);
        g.fillOval(x - rx, y - ry, 2 * rx + 1, 2 * ry + 1);
    }

    // a triangle with a dark outline (x, y: its top)
    private static void fillSpike (Graphics2D g, int x, int y, Color color)
    {
        for (int row = 0; row < 14; row++)
        {
            g.setColor(OUTLINE);
            g.fillRect(x - row / 3 - 1, y + row, 2 * (row / 3) + 3, 1);
            g.setColor(color);
            if (row > 0) g.fillRect(x - row / 3, y + row, 2 * (row / 3) + 1, 1);
        }
    }

    private static Color mix (Color a, Color b, double part)
    {
        return new Color((int) (a.getRed() * (1 - part) + b.getRed() * part), (int) (a.getGreen() * (1 - part) + b.getGreen() * part), (int) (a.getBlue() * (1 - part) + b.getBlue() * part));
    }

}
