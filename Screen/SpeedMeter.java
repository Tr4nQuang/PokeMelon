/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Measures how smoothly the game is running, and shows it in the corner of the window. Is used to find out why the game lags on a computer

 * What the numbers mean:
 * FPS: pictures in the last second (60 is perfect)
 * gap: the longest time between two pictures in the last second (17 ms is perfect, more than 34 ms can be seen as a small jump)
 * draw: the longest time that the computer needed for one picture (must be less than 16 ms)

 * Method Descriptions:
 * count: Is called after every picture, with the times (in nanoseconds) when the work on it started and ended
 * draw: Writes the numbers of the last second
 **/


package Screen;

import java.awt.Color;
import java.awt.Graphics2D;


public class SpeedMeter
{

    // -------------------- FIELDS -------------------- //


    private static final long SECOND = 1000000000L;
    private static final double MILLISECOND = 1000000.0;
    private static final int HEIGHT = 14;

    public boolean isVisible = false;

    // the second that is being measured now
    private long secondStart = 0;
    private long lastEnd = 0;
    private int pictures = 0;
    private long longestGap = 0;
    private long longestWork = 0;

    private String text = "...";


    // -------------------- OPERATIONS -------------------- //


    public void count (long start, long end)
    {

        this.pictures++;
        this.longestWork = Math.max(this.longestWork, end - start);
        if (this.lastEnd > 0) this.longestGap = Math.max(this.longestGap, end - this.lastEnd);
        this.lastEnd = end;

        if (end - this.secondStart < SECOND) return;

        this.text = "FPS " + this.pictures + "  gap " + Math.round(this.longestGap / MILLISECOND) + " ms  draw " + Math.round(this.longestWork / MILLISECOND) + " ms";
        this.secondStart = end;
        this.pictures = 0;
        this.longestGap = 0;
        this.longestWork = 0;

    }

    public void draw (Graphics2D g)
    {

        if (!this.isVisible) return;

        int width = PixelFont.width(this.text) + 8;
        g.setColor(Color.BLACK);
        g.fillRect(GameScreen.WIDTH - width, 0, width, HEIGHT);
        PixelFont.draw(g, this.text, GameScreen.WIDTH - width + 4, 3, Color.WHITE);

    }

}
