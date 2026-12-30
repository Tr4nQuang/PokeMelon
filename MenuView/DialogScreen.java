/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class shows a text box at the bottom of the screen (people, signs, messages). The letters appear one after another, 2 lines per page

 * Method Descriptions:
 * DialogScreen: Cuts the lines into pages of 2 lines. Every new line of the input starts a new page
 * splitIntoPages: The helper that cuts the lines into pages
 * update: Shows the next letters. A shows the whole page, and then goes to the next page
 * drawTextBox: Draws the box, and the name of the speaker above it
 **/


package MenuView;

import java.awt.Graphics2D;
import java.util.ArrayList;

import Screen.Button;
import Screen.GameContext;
import Screen.GameScreen;
import Screen.Keys;
import Screen.PixelFont;


public class DialogScreen extends GameScreen
{

    // -------------------- FIELDS -------------------- //


    // position of the box
    public static final int BOX_X = 6;
    public static final int BOX_Y = 190;
    public static final int BOX_W = 308;
    public static final int BOX_H = 44;

    private static final int LINES_PER_PAGE = 2;
    private static final int LETTERS_PER_UPDATE = 1;
    private static final int LINE_STEP = 14;

    private final String speaker;             // null if nobody is speaking (signs, messages)
    private final ArrayList<String[]> pages;
    private final Runnable whenDone;          // is called after the last page (can be null)

    private int page = 0;
    private int shownLetters = 0;
    private int time = 0;                     // for the blinking arrow


    // -------------------- CONSTRUCTORS -------------------- //


    public DialogScreen (GameContext game, String speaker, String[] lines, Runnable whenDone)
    {
        super(game);
        this.speaker = (speaker == null || speaker.isEmpty()) ? null : PixelFont.clean(speaker);
        this.pages = splitIntoPages(lines, game.player == null ? "" : game.player.getName());
        this.whenDone = whenDone;
    }

    private static ArrayList<String[]> splitIntoPages (String[] lines, String playerName)
    {

        ArrayList<String[]> pages = new ArrayList<>();

        for (String line : lines)
        {

            String text = PixelFont.clean(line.replace("{player}", playerName));
            String[] rows = PixelFont.wrap(text, BOX_W - 32);

            for (int i = 0; i < rows.length; i += LINES_PER_PAGE)
            {
                String second = i + 1 < rows.length ? rows[i + 1] : "";
                pages.add(new String[] {rows[i], second});
            }

        }

        if (pages.isEmpty()) pages.add(new String[] {"", ""});
        return pages;

    }


    // -------------------- GAME LOOP -------------------- //


    private int lettersOnPage ()
    {
        return this.pages.get(this.page)[0].length() + this.pages.get(this.page)[1].length();
    }

    @Override
    public void update (Keys keys)
    {

        this.time++;
        this.shownLetters += LETTERS_PER_UPDATE;

        if (!keys.isPressed(Button.A) && !keys.isPressed(Button.B)) return;

        if (this.shownLetters < lettersOnPage()) this.shownLetters = lettersOnPage(); // show the whole page at once

        else if (this.page + 1 < this.pages.size())
        {
            this.page++;
            this.shownLetters = 0;
        }

        else
        {
            game.screens.close();
            if (this.whenDone != null) this.whenDone.run();
        }

    }

    @Override
    public boolean isOverlay ()
    {
        return true;
    }


    // -------------------- DRAWING -------------------- //


    // draw the empty text box (is also used by ChoiceScreen)
    public static void drawTextBox (Graphics2D g, String speaker)
    {

        UiBox.drawBox(g, BOX_X, BOX_Y, BOX_W, BOX_H);

        if (speaker != null)
        {
            int width = PixelFont.width(speaker) + 16;
            UiBox.drawPanel(g, BOX_X + 8, BOX_Y - 11, width, 15, UiBox.HEADER, UiBox.FRAME_DARK);
            PixelFont.drawShadow(g, speaker, BOX_X + 16, BOX_Y - 7, UiBox.WHITE, UiBox.HEADER_DARK);
        }

    }

    @Override
    public void draw (Graphics2D g)
    {

        drawTextBox(g, this.speaker);

        int left = this.shownLetters;
        String[] rows = this.pages.get(this.page);

        for (int i = 0; i < rows.length; i++)
        {
            String part = rows[i].substring(0, Math.max(0, Math.min(left, rows[i].length())));
            PixelFont.drawShadow(g, part, BOX_X + 14, BOX_Y + 10 + i * LINE_STEP, UiBox.TEXT, UiBox.TEXT_SHADOW);
            left -= rows[i].length();
        }

        // the page is complete => show the blinking arrow
        if (this.shownLetters >= lettersOnPage() && this.time / 20 % 2 == 0)
        {
            PixelFont.draw(g, "▼", BOX_X + BOX_W - 17, BOX_Y + BOX_H - 14, UiBox.TEXT_RED);
        }

    }

}
