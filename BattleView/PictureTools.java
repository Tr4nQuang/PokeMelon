/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Small helpers that change a picture for an animation, or load one of the battle pictures

 * Method Descriptions:
 * tint: Returns the shape of a picture in one colour (a half transparent colour keeps a part of the picture visible)
 * load: Loads a picture from Assets/battle (every picture is read only once)
 **/


package BattleView;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;

import javax.imageio.ImageIO;

import Engine.GameFiles;


public class PictureTools
{

    private static final String FOLDER = "Assets/battle/";
    private static final BufferedImage EMPTY = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);

    private static HashMap<String, BufferedImage> pictures = new HashMap<String, BufferedImage>();


    public static BufferedImage tint (BufferedImage picture, Color color)
    {

        BufferedImage result = new BufferedImage(picture.getWidth(), picture.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = result.createGraphics();

        g.drawImage(picture, 0, 0, null);
        g.setComposite(AlphaComposite.SrcAtop); // only paint where the picture is
        g.setColor(color);
        g.fillRect(0, 0, picture.getWidth(), picture.getHeight());
        g.dispose();

        return result;

    }

    // name: e.g. "kiwi_village". A missing file never stops the game, it is just not drawn
    public static BufferedImage load (String name)
    {

        if (pictures.containsKey(name)) return pictures.get(name);

        BufferedImage picture = null;

        try
        {
            picture = ImageIO.read(GameFiles.getGameFile(FOLDER + name + ".png"));
        }
        catch (IOException e)
        {
            System.out.println (FOLDER + name + ".png cannot be read!");
        }

        if (picture == null) picture = EMPTY;
        pictures.put(name, picture);
        return picture;

    }

}
