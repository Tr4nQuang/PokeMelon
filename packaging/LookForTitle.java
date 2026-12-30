import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;


// looks at a picture of the whole screen, and checks if the title of the game (with the big watermelon) is on it
// How to use it: java packaging/LookForTitle.java <picture>
class LookForTitle
{

    private static final double SMALLEST_SHARE = 0.01; // the title screen has a lot of melon red, a normal desktop does not

    public static void main (String[] args) throws Exception
    {

        BufferedImage screen = ImageIO.read(new File(args[0]));
        int melonPixels = 0;

        for (int y = 0; y < screen.getHeight(); y++)
        {
            for (int x = 0; x < screen.getWidth(); x++)
            {
                int color = screen.getRGB(x, y);
                int red = (color >> 16) & 255;
                int green = (color >> 8) & 255;
                int blue = color & 255;
                if (red > 200 && green > 50 && green < 140 && blue > 60 && blue < 160) melonPixels++;
            }
        }

        double share = (double) melonPixels / (screen.getWidth() * screen.getHeight());
        System.out.printf("%s: %.1f%% of the %d x %d screen is melon red%n", share > SMALLEST_SHARE ? "OK, the title is visible" : "THE TITLE IS NOT VISIBLE", share * 100, screen.getWidth(), screen.getHeight());

    }

}
