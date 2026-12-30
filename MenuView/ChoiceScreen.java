/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class asks the player a question and shows the possible answers in a small box above the text box

 * Method Descriptions:
 * ChoiceScreen: Creates the question. Without a question (null), only the box with the answers is shown
 * setStart: Changes which answer is selected at the beginning (for example "No" for a dangerous question)
 * putInTextBox: Shows the answers inside the text box, next to a short question, so they cover nothing above it
 * update: Moves the cursor. A selects an answer, B cancels. The number of the answer goes to whenDone (0 is the first one, CANCELLED is -1)
 **/


package MenuView;

import java.awt.Graphics2D;
import java.util.function.IntConsumer;

import Screen.Button;
import Screen.GameContext;
import Screen.GameScreen;
import Screen.Keys;
import Screen.PixelFont;


public class ChoiceScreen extends GameScreen
{

    // -------------------- FIELDS -------------------- //


    public static final int CANCELLED = -1; // player pressed B

    // most questions only have these 2 answers
    public static final String[] YES_NO = {"Yes", "No"};
    public static final int YES = 0;
    public static final int NO = 1;

    private static final int ROW = 14;      // height of an answer
    private static final int RIGHT = 314;   // right side of the answers
    private static final int FRAME = 6;     // space for the frame of the text box
    private static final int BOTTOM = 234;    // lowest line of the answers when nothing is below them

    private final String[] question;        // lines of the question (null if there is no question)
    private final String[] options;
    private final IntConsumer whenDone;
    private final MenuCursor cursor;
    private boolean isInTextBox = false;    // answers are normally above the text box


    // -------------------- CONSTRUCTORS -------------------- //


    public ChoiceScreen (GameContext game, String question, String[] options, IntConsumer whenDone)
    {
        super(game);
        this.question = question == null ? null : PixelFont.wrap(PixelFont.clean(question), DialogScreen.BOX_W - 28);
        this.options = options;
        this.whenDone = whenDone;
        this.cursor = new MenuCursor(options.length, 1);
    }

    public ChoiceScreen setStart (int index)
    {
        this.cursor.setIndex(index);
        return this;
    }

    public ChoiceScreen putInTextBox ()
    {
        this.isInTextBox = true;
        return this;
    }


    // -------------------- GAME LOOP -------------------- //


    @Override
    public void update (Keys keys)
    {

        this.cursor.update(keys);

        if (keys.isPressed(Button.A)) finish(this.cursor.getIndex());
        else if (keys.isPressed(Button.B)) finish(CANCELLED);

    }

    private void finish (int answer)
    {
        game.screens.close();
        this.whenDone.accept(answer);
    }

    @Override
    public boolean isOverlay ()
    {
        return true;
    }


    // -------------------- DRAWING -------------------- //


    @Override
    public void draw (Graphics2D g)
    {

        int bottom = BOTTOM;

        if (this.question != null)
        {
            DialogScreen.drawTextBox(g, null);
            for (int i = 0; i < Math.min(2, this.question.length); i++)
            {
                PixelFont.drawShadow(g, this.question[i], DialogScreen.BOX_X + 14, DialogScreen.BOX_Y + 13 + i * DialogScreen.LINE_STEP, UiBox.TEXT, UiBox.TEXT_SHADOW);
            }
            if (!this.isInTextBox) bottom = DialogScreen.BOX_Y - 2;
        }

        // the box is as wide as the longest answer
        int width = 0;
        for (String option : this.options) width = Math.max(width, PixelFont.width(option));

        int w = width + 36;
        int h = this.options.length * ROW + 14;
        int x = RIGHT - w;
        int y = bottom - h;

        // moves the answers away from the frame of the text box
        if (this.isInTextBox)
        {
            x -= FRAME;
            y = DialogScreen.BOX_Y + (DialogScreen.BOX_H - h) / 2;
        }

        UiBox.drawBox(g, x, y, w, h);

        for (int i = 0; i < this.options.length; i++)
        {
            int rowY = y + 9 + i * ROW;
            if (i == this.cursor.getIndex()) UiBox.drawCursor(g, x + 11, rowY);
            PixelFont.drawShadow(g, this.options[i], x + 21, rowY, UiBox.TEXT, UiBox.TEXT_SHADOW);
        }

    }

}
