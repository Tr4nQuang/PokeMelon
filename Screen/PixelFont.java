/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class draws text with our own pixel font. The letters are stored in Assets/ui/pixel_font.txt, so they can be edited with any text editor

 * Method Descriptions:
 * clean: Removes the characters that the font cannot draw (for example the emojis in the names of items and areas)
 * width: Returns how many pixels wide a text is
 * draw: Draws a text (y is the top of the capital letters)
 * drawShadow: Draws a text with a soft shadow, the usual style inside a window
 * drawRight & drawCenter: Draw a text that ends at x, or that is centred on x
 * fit: Shortens a text with "..." when it is wider than the space it has
 * wrap: Splits a long text into lines that fit a width
 **/


package Screen;

import java.awt.Color;
import java.awt.Graphics2D;
import java.nio.file.Files;
import java.util.*;

import Engine.GameFiles;


public class PixelFont
{

    // -------------------- FIELDS -------------------- //


    public static final int HEIGHT = 9;       // height of a letter, including its tail
    public static final int CAP_HEIGHT = 7;   // height of a capital letter
    public static final int LINE = 12;        // distance between 2 lines of text

    private static final int LETTER_GAP = 1;  // space between 2 letters
    private static final int SPACE_WIDTH = 3; // width of the character ' '
    private static final String FONT_FILE = "Assets/ui/pixel_font.txt";

    private static final HashMap<Character, String[]> letters = loadLetters(); // the 9 rows of each letter


    // -------------------- LOADING -------------------- //


    private static HashMap<Character, String[]> loadLetters ()
    {

        HashMap<Character, String[]> result = new HashMap<>();

        try
        {

            List<String> lines = Files.readAllLines(GameFiles.getGameFile(FONT_FILE).toPath());

            for (int i = 0; i < lines.size(); i++)
            {

                if (!lines.get(i).startsWith("@ ")) continue; // only a "@" line starts a new group

                String[] names = lines.get(i).substring(2).split(" ");
                for (String name : names) result.put(name.charAt(0), new String[HEIGHT]);

                for (int row = 0; row < HEIGHT; row++)
                {
                    String[] parts = lines.get(i + 1 + row).split("\\|");
                    for (int n = 0; n < names.length; n++) result.get(names[n].charAt(0))[row] = parts[n];
                }

            }

        }

        catch (Exception e)
        {
            System.out.println("Cannot read the font file " + FONT_FILE + ": " + e);
        }

        return result;

    }


    // -------------------- MEASURING -------------------- //


    public static boolean canDraw (char c)
    {
        return c == ' ' || letters.containsKey(c);
    }

    public static String clean (String text)
    {

        if (text == null) return "";

        StringBuilder result = new StringBuilder();

        for (char c : text.toCharArray())
        {
            if (canDraw(c) || c == '\n') result.append(c);
        }

        // an emoji in the middle of a text leaves 2 spaces behind
        return result.toString().replaceAll(" +", " ").trim();

    }

    public static int width (String text)
    {

        int width = 0;

        for (char c : text.toCharArray())
        {
            if (c == ' ') width += SPACE_WIDTH + LETTER_GAP;
            else if (letters.containsKey(c)) width += letters.get(c)[0].length() + LETTER_GAP;
        }

        return Math.max(0, width - LETTER_GAP);

    }

    public static String fit (String text, int maxWidth)
    {

        if (width(text) <= maxWidth) return text;

        while (!text.isEmpty() && width(text + "…") > maxWidth) text = text.substring(0, text.length() - 1);
        return text.trim() + "…";

    }

    public static String[] wrap (String text, int maxWidth)
    {

        ArrayList<String> result = new ArrayList<>();

        for (String paragraph : text.split("\n", -1))
        {

            String line = "";

            for (String word : paragraph.split(" "))
            {

                // a single word that is too long for the line => cut it into pieces
                while (width(word) > maxWidth)
                {
                    if (!line.isEmpty()) result.add(line);
                    line = "";
                    int end = word.length();
                    while (end > 1 && width(word.substring(0, end)) > maxWidth) end--;
                    result.add(word.substring(0, end));
                    word = word.substring(end);
                }

                String longer = line.isEmpty() ? word : line + " " + word;

                if (width(longer) <= maxWidth) line = longer;
                else
                {
                    result.add(line);
                    line = word;
                }

            }

            result.add(line);

        }

        return result.toArray(new String[0]);

    }


    // -------------------- DRAWING -------------------- //


    // draw a text, and return the x position after it
    public static int draw (Graphics2D g, String text, int x, int y, Color color)
    {

        g.setColor(color);

        for (char c : text.toCharArray())
        {

            if (c == ' ')
            {
                x += SPACE_WIDTH + LETTER_GAP;
                continue;
            }

            String[] rows = letters.get(c);
            if (rows == null) continue; // the font does not have this character => skip it

            for (int row = 0; row < HEIGHT; row++)
            {
                for (int col = 0; col < rows[row].length(); col++)
                {
                    if (rows[row].charAt(col) == '#') g.fillRect(x + col, y + row, 1, 1);
                }
            }

            x += rows[0].length() + LETTER_GAP;

        }

        return x;

    }

    public static int drawShadow (Graphics2D g, String text, int x, int y, Color color, Color shadow)
    {
        draw(g, text, x + 1, y + 1, shadow);
        return draw(g, text, x, y, color);
    }

    public static void drawRight (Graphics2D g, String text, int right, int y, Color color, Color shadow)
    {
        drawShadow(g, text, right - width(text), y, color, shadow);
    }

    public static void drawCenter (Graphics2D g, String text, int center, int y, Color color, Color shadow)
    {
        drawShadow(g, text, center - width(text) / 2, y, color, shadow);
    }

    // draw a text 2 or 3 times bigger (titles)
    public static void drawBig (Graphics2D g, String text, int x, int y, int scale, Color color)
    {
        Graphics2D big = (Graphics2D) g.create();
        big.translate(x, y);
        big.scale(scale, scale);
        draw(big, text, 0, 0, color);
        big.dispose();
    }

}
