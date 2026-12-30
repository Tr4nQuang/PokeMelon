/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Writes a message letter by letter into the box at the bottom. Long messages are split into pages of 2 lines

 * Method Descriptions:
 * MessageStep: waitsForKey is true if the player has to press A, false if the battle goes on by itself after a short time
 * update: Writes the next letters, then waits
 **/


package BattleView;

import Screen.Button;
import Screen.Keys;
import Screen.PixelFont;


public class MessageStep extends BattleStep
{

    // -------------------- CONSTANTS -------------------- //


    public static final int NORMAL_WAIT = 50; // updates that a finished message stays before the battle goes on
    public static final int SHORT_WAIT = 12;  // is used when an animation follows, because the message stays visible anyway

    private static final int LINES = 2;


    // -------------------- FIELDS -------------------- //


    private String[] lines;
    private int page = 0;       // first line of the current page
    private int letters = 0;    // letters of the page that are already written
    private int waited = 0;     // updates since the page is complete
    private int waitTime;
    private boolean waitsForKey;


    // -------------------- CONSTRUCTORS -------------------- //


    public MessageStep (String text, int waitTime, boolean waitsForKey)
    {
        this.lines = PixelFont.wrap(PixelFont.clean(text).replaceAll(" +", " "), BattleScene.TEXT_WIDTH);
        this.waitTime = waitTime;
        this.waitsForKey = waitsForKey;
    }

    public MessageStep (String text)
    {
        this(text, NORMAL_WAIT, false);
    }


    // -------------------- OPERATIONS -------------------- //


    @Override
    public boolean canBeSpedUp ()
    {
        return false;
    }

    @Override
    public boolean update (BattleScene scene, Keys keys)
    {

        String first = getLine(this.page);
        String second = getLine(this.page + 1);
        int total = first.length() + second.length();

        // still writing (faster while A or B is held)
        if (this.letters < total)
        {

            boolean isFast = keys.isHeld(Button.A) || keys.isHeld(Button.B);
            this.letters = isNextPressed(keys) && this.letters > 2 ? total : Math.min(total, this.letters + (isFast ? 3 : 1));

            scene.message[0] = first.substring(0, Math.min(this.letters, first.length()));
            scene.message[1] = second.substring(0, Math.max(0, this.letters - first.length()));
            scene.isArrowVisible = false;
            return false;

        }

        boolean isLastPage = this.page + LINES >= this.lines.length;
        this.waited++;

        // the arrow shows that the player has to press a key
        if (this.waitsForKey) scene.isArrowVisible = true;

        if (isNextPressed(keys) || (!this.waitsForKey && this.waited >= this.waitTime))
        {

            scene.isArrowVisible = false;
            if (isLastPage) return true;

            this.page += LINES;
            this.letters = 0;
            this.waited = 0;

        }

        return false;

    }

    private String getLine (int index)
    {
        return index < this.lines.length ? this.lines[index] : "";
    }

}
