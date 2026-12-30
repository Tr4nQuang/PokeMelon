/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class loads the pictures of the menus from Assets/ui. Every picture is loaded only once

 * Method Descriptions:
 * get: Returns a picture by its file name without ".png" (null if the file is missing)
 * draw: Draws a picture, and does nothing if the file is missing
 **/


package MenuView;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;

import javax.imageio.ImageIO;

import Engine.GameFiles;


public class UiImages
{

    private static final String FOLDER = "Assets/ui/";
    private static final HashMap<String, BufferedImage> images = new HashMap<>();


    public static BufferedImage get (String name)
    {

        if (!images.containsKey(name))
        {

            BufferedImage image = null;

            try
            {
                image = ImageIO.read(GameFiles.getGameFile(FOLDER + name + ".png"));
            }

            catch (Exception e)
            {
                System.out.println("Cannot read the picture " + FOLDER + name + ".png: " + e);
            }

            images.put(name, image);

        }

        return images.get(name);

    }

    public static void draw (Graphics2D g, String name, int x, int y)
    {
        BufferedImage image = get(name);
        if (image != null) g.drawImage(image, x, y, null);
    }

}
