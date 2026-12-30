/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Makes the small icon of a Pokémon out of its big picture

 * Method Descriptions:
 * shrink: Returns the 32 x 32 version of a picture (empty borders are cut off first, so the Pokémon is as large as possible)
 * findBounds: Finds the part of the picture that is not empty
 * averageColor: Mixes the colours of all pixels that become one pixel of the icon
 **/


package BattleView;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;


public class IconMaker
{

    private static final double MIN_COVER = 0.43; // a pixel of the icon is only drawn if this part of it is covered by the pokemon


    public static BufferedImage shrink (BufferedImage picture)
    {

        int size = PokemonSprites.ICON_SIZE;
        BufferedImage icon = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Rectangle bounds = findBounds(picture);

        // how many pixels of the picture become one pixel of the icon (never less than 1, so small pokemon are not blown up)
        double step = Math.max(1.0, Math.max(bounds.width, bounds.height) / (double) size);
        int width = (int) Math.round(bounds.width / step);
        int height = (int) Math.round(bounds.height / step);

        for (int y = 0; y < height; y++)
        {
            for (int x = 0; x < width; x++)
            {
                int color = averageColor(picture, bounds.x + x * step, bounds.y + y * step, step);
                icon.setRGB((size - width) / 2 + x, size - height + y, color); // in the middle, standing at the bottom
            }
        }

        return icon;

    }

    private static Rectangle findBounds (BufferedImage picture)
    {

        Rectangle bounds = null;

        for (int y = 0; y < picture.getHeight(); y++)
        {
            for (int x = 0; x < picture.getWidth(); x++)
            {
                if ((picture.getRGB(x, y) >>> 24) == 0) continue;

                if (bounds == null) bounds = new Rectangle(x, y, 1, 1);
                else bounds.add(new Rectangle(x, y, 1, 1));
            }
        }

        if (bounds == null) return new Rectangle(0, 0, picture.getWidth(), picture.getHeight());
        return bounds;

    }

    private static int averageColor (BufferedImage picture, double left, double top, double step)
    {

        double red = 0, green = 0, blue = 0, covered = 0;

        for (int y = (int) top; y < Math.min(top + step, picture.getHeight()); y++)
        {
            for (int x = (int) left; x < Math.min(left + step, picture.getWidth()); x++)
            {

                int color = picture.getRGB(x, y);
                if ((color >>> 24) == 0) continue;

                // the part of this pixel that is inside of the square
                double part = (Math.min(x + 1, left + step) - Math.max(x, left)) * (Math.min(y + 1, top + step) - Math.max(y, top));

                red += part * ((color >> 16) & 255);
                green += part * ((color >> 8) & 255);
                blue += part * (color & 255);
                covered += part;

            }
        }

        if (covered < MIN_COVER * step * step) return 0; // mostly empty
        return 255 << 24 | (int) (red / covered) << 16 | (int) (green / covered) << 8 | (int) (blue / covered);

    }

}
