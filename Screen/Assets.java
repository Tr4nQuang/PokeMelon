/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Loads the pictures of the game. Every picture is only read once, then it is remembered

 * Method Descriptions:
 * getImage: Returns a picture from the Assets folder (null if the file does not exist)
 * getIcon: Returns a small picture from icons.png, by its name in icons.json (for example "item_1")
 * hasIcon: Checks if there is an icon with this name
 * makePlaceholder: Creates a pink square, so that a missing picture is easy to notice and never stops the game
 **/


package Screen;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

import javax.imageio.ImageIO;

import com.google.gson.*;

import Engine.GameFiles;


public class Assets
{

    // -------------------- FIELDS -------------------- //


    private static final String ICON_FILE = "Assets/icons/icons";

    private static HashMap<String, BufferedImage> images = new HashMap<String, BufferedImage>();

    private HashMap<String, BufferedImage> icons = new HashMap<String, BufferedImage>();


    // -------------------- CONSTRUCTORS -------------------- //


    public Assets ()
    {

        BufferedImage sheet = getImage(ICON_FILE + ".png");
        JsonObject list = readJson(ICON_FILE + ".json");

        if (sheet == null || list == null) return;

        // cut every icon out of the big picture
        for (String name : list.keySet())
        {
            if (!list.get(name).isJsonObject()) continue;
            JsonObject icon = list.getAsJsonObject(name);
            if (!icon.has("x")) continue;

            this.icons.put(name, sheet.getSubimage(icon.get("x").getAsInt(), icon.get("y").getAsInt(), icon.get("w").getAsInt(), icon.get("h").getAsInt()));
        }

    }


    // -------------------- OPERATIONS -------------------- //


    // path: for example "Assets/effects/shadow.png"
    public static BufferedImage getImage (String path)
    {

        if (images.containsKey(path)) return images.get(path);

        BufferedImage image = null;

        try
        {
            BufferedImage file = GameFiles.getGameFile(path).exists() ? ImageIO.read(GameFiles.getGameFile(path)) : null;

            // copy it into the format that Java draws the fastest
            if (file != null)
            {
                image = new BufferedImage(file.getWidth(), file.getHeight(), BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = image.createGraphics();
                g.drawImage(file, 0, 0, null);
                g.dispose();
            }
        }

        catch (IOException e)
        {
            System.out.println(path + " cannot be read!");
        }

        images.put(path, image);
        return image;

    }

    // read a JSON file whose names are not known before (null if it is missing or broken)
    public static JsonObject readJson (String path)
    {

        if (!GameFiles.getGameFile(path).exists()) return null;

        try (Reader reader = new InputStreamReader(new FileInputStream(GameFiles.getGameFile(path)), StandardCharsets.UTF_8))
        {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }

        catch (IOException | RuntimeException e)
        {
            System.out.println(path + " cannot be read! " + e.getMessage());
            return null;
        }

    }

    public boolean hasIcon (String name)
    {
        return this.icons.containsKey(name);
    }

    public BufferedImage getIcon (String name)
    {
        BufferedImage icon = this.icons.get(name);
        return icon != null ? icon : makePlaceholder(16, 16);
    }

    public static BufferedImage makePlaceholder (int width, int height)
    {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.MAGENTA);
        g.fillRect(0, 0, width, height);
        g.setColor(Color.BLACK);
        g.drawRect(0, 0, width - 1, height - 1);
        g.dispose();
        return image;
    }

}
