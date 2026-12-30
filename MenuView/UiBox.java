/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class holds the colours of the menus, and draws the parts that every menu shares (windows, bars, type labels), so that all screens look the same

 * Method Descriptions:
 * drawBox: Draws the standard white window with the green frame
 * drawPanel: Draws a flat coloured box with cut corners (cards, list rows)
 * drawCursor: Draws the red arrow in front of the selected option
 * drawBackground: Draws the striped background of the full screen menus
 * drawHeader & drawFooter: Draw the title bar on the top and the key help on the bottom
 * drawScrollMarks: Draws small arrows when a list has more rows above or below
 * drawHpBar & drawExpBar: Draw the HP bar (green, yellow, red) and the EXP bar
 * hpColor: Returns the colour of the HP bar
 * drawType: Draws the coloured label of a type
 **/


package MenuView;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.HashMap;

import Screen.PixelFont;


public class UiBox
{

    // -------------------- COLOURS -------------------- //


    public static final Color TEXT = new Color(0x2f3542);
    public static final Color TEXT_SHADOW = new Color(0xcfd6dc);
    public static final Color TEXT_GREY = new Color(0x7d8794);
    public static final Color TEXT_RED = new Color(0xc8323c);
    public static final Color TEXT_BLUE = new Color(0x2a62b8);
    public static final Color WHITE = new Color(0xffffff);
    public static final Color WHITE_SHADOW = new Color(0x3d5a4c);

    public static final Color PAPER = new Color(0xfbfcf7);     // inside of a window
    public static final Color FRAME_DARK = new Color(0x23493c); // melon skin (dark line)
    public static final Color FRAME = new Color(0x4fa36b);      // melon skin (green)
    public static final Color FRAME_LIGHT = new Color(0xb9e3b0); // melon skin (light line)

    public static final Color BACK_1 = new Color(0x8fcf9f);     // stripes of the background
    public static final Color BACK_2 = new Color(0x86c697);
    public static final Color HEADER = new Color(0xd8485a);     // melon flesh
    public static final Color HEADER_DARK = new Color(0x9f2c40);

    public static final Color CARD = new Color(0xe9f3e4);
    public static final Color CARD_EDGE = new Color(0x9dc3a1);
    public static final Color SELECTED = new Color(0xfff0b8);
    public static final Color SELECTED_EDGE = new Color(0xe8a33a);

    private static final HashMap<String, Color> TYPE_COLORS = createTypeColors();


    // -------------------- WINDOWS -------------------- //


    // fill a box without its corner pixels
    private static void fillRound (Graphics2D g, int x, int y, int w, int h, int cut, Color color)
    {

        g.setColor(color);

        for (int i = 0; i < cut; i++)
        {
            g.fillRect(x + cut - i, y + i, w - 2 * (cut - i), 1);
            g.fillRect(x + cut - i, y + h - 1 - i, w - 2 * (cut - i), 1);
        }

        g.fillRect(x, y + cut, w, h - 2 * cut);

    }

    public static void drawBox (Graphics2D g, int x, int y, int w, int h)
    {
        fillRound(g, x, y, w, h, 3, FRAME_DARK);
        fillRound(g, x + 1, y + 1, w - 2, h - 2, 2, FRAME);
        fillRound(g, x + 2, y + 2, w - 4, h - 4, 2, FRAME_LIGHT);
        fillRound(g, x + 3, y + 3, w - 6, h - 6, 1, FRAME_DARK);
        fillRound(g, x + 4, y + 4, w - 8, h - 8, 1, PAPER);
    }

    public static void drawPanel (Graphics2D g, int x, int y, int w, int h, Color fill, Color edge)
    {
        fillRound(g, x, y, w, h, 2, edge);
        fillRound(g, x + 1, y + 1, w - 2, h - 2, 1, fill);
    }

    // a card of a list, yellow when it is the selected one
    public static void drawCard (Graphics2D g, int x, int y, int w, int h, boolean isSelected)
    {
        drawPanel(g, x, y, w, h, isSelected ? SELECTED : CARD, isSelected ? SELECTED_EDGE : CARD_EDGE);
    }

    public static void drawCursor (Graphics2D g, int x, int y)
    {
        PixelFont.draw(g, "▶", x, y, TEXT_RED);
    }


    // -------------------- FULL SCREEN MENUS -------------------- //


    public static void drawBackground (Graphics2D g, int w, int h)
    {

        g.setColor(BACK_1);
        g.fillRect(0, 0, w, h);
        g.setColor(BACK_2);

        // diagonal stripes, like the skin of a watermelon
        for (int y = 0; y < h; y++)
        {
            for (int x = -(y % 32); x < w; x += 32) g.fillRect(x, y, 16, 1);
        }

    }

    public static void drawHeader (Graphics2D g, int w, String title)
    {
        g.setColor(HEADER);
        g.fillRect(0, 0, w, 18);
        g.setColor(HEADER_DARK);
        g.fillRect(0, 17, w, 1);
        g.setColor(FRAME_LIGHT);
        g.fillRect(0, 18, w, 1);
        g.setColor(FRAME_DARK);
        g.fillRect(0, 19, w, 2);
        PixelFont.drawShadow(g, title, 8, 5, WHITE, HEADER_DARK);
    }

    public static void drawFooter (Graphics2D g, int w, int h, String help)
    {
        g.setColor(FRAME_DARK);
        g.fillRect(0, h - 14, w, 14);
        PixelFont.draw(g, help, 8, h - 11, FRAME_LIGHT);
    }


    public static void drawScrollMarks (Graphics2D g, int center, int top, int bottom, boolean hasMoreAbove, boolean hasMoreBelow)
    {
        if (hasMoreAbove) PixelFont.draw(g, "▲", center - 3, top - 4, TEXT_RED);
        if (hasMoreBelow) PixelFont.draw(g, "▼", center - 3, bottom, TEXT_RED);
    }


    // -------------------- BARS -------------------- //


    public static Color hpColor (int hp, int maxHp)
    {
        if (hp * 2 > maxHp) return new Color(0x3fbf5f);
        if (hp * 5 > maxHp) return new Color(0xeeb422);
        return new Color(0xe04848);
    }

    private static void drawBar (Graphics2D g, int x, int y, int w, double part, Color color)
    {

        fillRound(g, x, y, w, 5, 1, new Color(0x3a4550));
        g.setColor(new Color(0x66727c));
        g.fillRect(x + 1, y + 1, w - 2, 3);

        int filled = (int) Math.round((w - 2) * Math.max(0, Math.min(1, part)));
        if (part > 0 && filled == 0) filled = 1; // a little bit left => still show it

        g.setColor(color);
        g.fillRect(x + 1, y + 1, filled, 3);
        g.setColor(new Color(255, 255, 255, 90));
        g.fillRect(x + 1, y + 1, filled, 1);

    }

    public static void drawHpBar (Graphics2D g, int x, int y, int w, int hp, int maxHp)
    {
        drawBar(g, x, y, w, (double) hp / Math.max(1, maxHp), hpColor(hp, maxHp));
    }

    // part: 0.0 (just levelled up) to 1.0 (next level)
    public static void drawExpBar (Graphics2D g, int x, int y, int w, double part)
    {
        drawBar(g, x, y, w, part, new Color(0x3f9fe8));
    }


    // -------------------- TYPES -------------------- //


    private static HashMap<String, Color> createTypeColors ()
    {

        HashMap<String, Color> colors = new HashMap<>();
        String[] names = {"normal", "fire", "water", "electric", "grass", "ice", "fighting", "poison", "ground", "flying", "psychic", "bug", "rock", "ghost", "dragon", "dark", "steel", "fairy"};
        int[] values = {0x8f8f78, 0xe0662c, 0x4a7fe0, 0xc99a10, 0x4f9f3c, 0x4fa9b0, 0xb8302c, 0x97409a, 0xb8923f, 0x7f6fd8, 0xe04878, 0x86960f, 0xa08a34, 0x66508c, 0x6034e0, 0x5c4a3e, 0x7a7a98, 0xd0709c};

        for (int i = 0; i < names.length; i++) colors.put(names[i], new Color(values[i]));
        return colors;

    }

    public static Color typeColor (String type)
    {
        return TYPE_COLORS.getOrDefault(type, new Color(0x68a090));
    }

    // every label has the same size: 50 x 11 pixels
    public static final int TYPE_WIDTH = 50;

    public static void drawType (Graphics2D g, String type, int x, int y)
    {

        if (type == null || type.equals("null") || type.equals("none")) return;

        Color color = typeColor(type);
        fillRound(g, x, y, TYPE_WIDTH, 11, 1, color.darker());
        fillRound(g, x, y, TYPE_WIDTH, 10, 1, color);

        String text = type.toUpperCase();
        PixelFont.draw(g, text, x + (TYPE_WIDTH - PixelFont.width(text)) / 2, y + 2, WHITE);

    }

}
