/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: The small pictures and shapes that the battle animations are made of

 * Method Descriptions:
 * draw: Draws one of the small pictures below (1, 2 and 3 stand for the 3 colours, a dot is empty)
 * drawBurst: Draws rays that fly away from a point (a ball opens, a hit lands)
 * drawRing: Draws a circle of dots
 * drawBolt: Draws a flash of lightning
 **/


package BattleView;

import java.awt.Color;
import java.awt.Graphics2D;


public class Particles
{

    // -------------------- PICTURES -------------------- //


    public static final String[] FLAME = {
        "...1....",
        "..11....",
        "..121.1.",
        ".1221.1.",
        ".122211.",
        "11233211",
        "12333321",
        "12333321",
        ".123321.",
        "..1111.."};

    public static final String[] DROP = {
        "...1...",
        "..131..",
        "..121..",
        ".13221.",
        ".12221.",
        "1322221",
        "1222221",
        ".12221.",
        "..111.."};

    public static final String[] LEAF = {
        ".....111",
        "...11231",
        "..123231",
        ".1232321",
        ".123221.",
        "1322211.",
        "12111...",
        "1......."};

    public static final String[] FLAKE = {
        "....1....",
        "..1.2.1..",
        ".1.131.1.",
        "...131...",
        "123333321",
        "...131...",
        ".1.131.1.",
        "..1.2.1..",
        "....1...."};

    public static final String[] STAR = {
        ".....1.....",
        "....121....",
        "....121....",
        "1111232111.",
        ".122333221.",
        "..1233321..",
        "..1233321..",
        ".122222221.",
        ".12211.221.",
        "111.....111"};

    public static final String[] ROCK = {
        "...11111..",
        ".11333221.",
        "1333222221",
        "1332222221",
        "1322222211",
        "1222221121",
        ".12221221.",
        "..111111.."};

    public static final String[] BOULDER = {
        ".....111111.....",
        "...1133332211...",
        "..133333222221..",
        ".13333322222221.",
        ".13333222212221.",
        "1333322222122221",
        "1333222221122221",
        "1332222212222211",
        "1322222222222211",
        "1222212222222111",
        "1222122222221111",
        ".12212222221111.",
        ".11222222211111.",
        "..111222111111..",
        "....11111111...."};

    public static final String[] CLOD = {
        "..1111..",
        ".133221.",
        "13322221",
        "13222221",
        "12222211",
        "12221211",
        ".122111.",
        "..1111.."};

    public static final String[] SMALL_CLOD = {
        ".111.",
        "13221",
        "12221",
        "12211",
        ".111."};

    public static final String[] FEATHER = {
        "........111",
        "......11331",
        "....1133321",
        "...13332321",
        "..133323221",
        ".1333232211",
        ".133232211.",
        ".13232211..",
        ".1222111...",
        ".1211......",
        "11.........",
        "1.........."};

    public static final String[] HEART = {
        ".11.11.",
        "1321221",
        "1322221",
        "1222221",
        ".12221.",
        "..121..",
        "...1..."};

    public static final String[] BUBBLE = {
        "..1111..",
        ".122221.",
        "12332221",
        "12322221",
        "12222221",
        "12222221",
        ".122221.",
        "..1111.."};

    public static final String[] SPARKLE = {
        "...1...",
        "...2...",
        "..121..",
        "1223221",
        "..121..",
        "...2...",
        "...1..."};

    public static final String[] ORB = {
        "...11111...",
        ".112222211.",
        ".122233221.",
        "12223333221",
        "12223333221",
        "12222332221",
        "12222222221",
        ".122222221.",
        ".112222211.",
        "...11111..."};


    // -------------------- DRAWING -------------------- //


    // x, y: middle of the picture
    public static void draw (Graphics2D g, String[] picture, int x, int y, Color[] colors)
    {

        int left = x - picture[0].length() / 2;
        int top = y - picture.length / 2;

        for (int row = 0; row < picture.length; row++)
        {
            for (int column = 0; column < picture[row].length(); column++)
            {
                char c = picture[row].charAt(column);
                if (c == '.') continue;

                g.setColor(colors[c - '1']);
                g.fillRect(left + column, top + row, 1, 1);
            }
        }

    }

    public static void drawBurst (Graphics2D g, int x, int y, int time, int length, Color outside, Color inside)
    {

        double part = (double) time / length;
        int rays = 12;

        // light in the middle, it becomes smaller
        int radius = (int) (16 * (1 - part));
        g.setColor(outside);
        g.fillOval(x - radius, y - radius, 2 * radius, 2 * radius);
        g.setColor(inside);
        g.fillOval(x - radius / 2, y - radius / 2, radius, radius);

        for (int i = 0; i < rays; i++)
        {
            double angle = 2 * Math.PI * i / rays;
            double distance = 8 + 34 * part;
            int size = part < 0.6 ? 3 : 2;

            g.setColor(i % 2 == 0 ? outside : inside);
            g.fillRect((int) (x + Math.cos(angle) * distance), (int) (y + Math.sin(angle) * distance), size, size);
        }

    }

    public static void drawRing (Graphics2D g, int x, int y, double radiusX, double radiusY, int thickness, Color color)
    {

        int dots = (int) Math.max(12, radiusX * 5);
        g.setColor(color);

        for (int i = 0; i < dots; i++)
        {
            double angle = 2 * Math.PI * i / dots;
            g.fillRect((int) Math.round(x + Math.cos(angle) * radiusX), (int) Math.round(y + Math.sin(angle) * radiusY), thickness, thickness);
        }

    }

    // seed: a different number gives a different zigzag
    public static void drawBolt (Graphics2D g, int x1, int y1, int x2, int y2, int seed, Color outside, Color inside)
    {

        int parts = 7;
        int oldX = x1, oldY = y1;

        for (int i = 1; i <= parts; i++)
        {

            int swing = i == parts ? 0 : ((seed * 31 + i * 17) % 19) - 9;
            int x = x1 + (x2 - x1) * i / parts + swing;
            int y = y1 + (y2 - y1) * i / parts;

            g.setColor(outside);
            for (int w = -2; w <= 2; w++) g.drawLine(oldX + w, oldY, x + w, y);
            g.setColor(inside);
            for (int w = 0; w <= 1; w++) g.drawLine(oldX + w, oldY, x + w, y);

            oldX = x;
            oldY = y;

        }

    }

}
