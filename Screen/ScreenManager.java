/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Keeps the screens in a stack (a pile). Only the top one reacts to the keys. Closing it brings back the one below

 * Method Descriptions:
 * open: Puts a screen on top
 * close: Removes the top screen. With a screen: removes exactly this one, even if another one was opened on top of it
 * closeTo: Removes screens until the given one is on top
 * replaceAll: Removes everything and opens one screen
 * getTop: Returns the top screen
 * getAbove: Returns the screen that lies directly on the given one
 * fade: Fades to black, runs the action while the screen is black, and fades back in
 * runAfterFade: Runs something now, or right after the fade if one is running
 * fadeIn: Starts with a black screen and fades in
 * battleFlash: Like fade, but with the flashes that start a battle
 * update, draw: Called by the window 60 times a second
 **/


package Screen;

import java.awt.*;
import java.util.ArrayList;


public class ScreenManager
{

    // -------------------- FIELDS -------------------- //


    private static final int FADE_TIME = 14;    // updates to get black
    private static final int FLASH_TIME = 30;   // updates of flashing before a battle
    private static final int WIPE_TIME = 26;    // updates of closing the screen before a battle
    private static final int BARS = 12;         // black bars that close the screen before a battle

    private ArrayList<GameScreen> stack = new ArrayList<GameScreen>();

    private Runnable whenFadeIsOver = null; // is waiting until no fade is running (see runAfterFade)
    private Runnable whenBlack = null; // the action that is waiting for the black screen (null: no fade is running)
    private boolean isBattleFade = false;
    private int fadeOut = 0;           // updates since the fade out started
    private int fadeIn = 0;            // updates left of the fade in


    // -------------------- STACK -------------------- //


    public void open (GameScreen screen)
    {
        this.stack.add(screen);
        screen.onOpen();
    }

    public void close ()
    {
        if (this.stack.isEmpty()) return;
        this.stack.remove(this.stack.size() - 1);
        if (!this.stack.isEmpty()) getTop().onReturn();
    }

    // use this one when some time has passed since the key press (for example, after a fade), because another screen can be on top by then
    public void close (GameScreen screen)
    {
        if (getTop() == screen) close();
        else this.stack.remove(screen);
    }

    public void closeTo (GameScreen screen)
    {
        if (!this.stack.contains(screen) || getTop() == screen) return;
        while (getTop() != screen) this.stack.remove(this.stack.size() - 1);
        screen.onReturn();
    }

    public void replaceAll (GameScreen screen)
    {
        this.stack.clear();
        open(screen);
    }

    public GameScreen getTop ()
    {
        return this.stack.isEmpty() ? null : this.stack.get(this.stack.size() - 1);
    }

    // the screen that lies directly on the given one (null: nothing)
    public GameScreen getAbove (GameScreen screen)
    {
        int place = this.stack.indexOf(screen);
        return place >= 0 && place + 1 < this.stack.size() ? this.stack.get(place + 1) : null;
    }

    public boolean contains (GameScreen screen)
    {
        return this.stack.contains(screen);
    }


    // -------------------- FADES -------------------- //


    public void fade (Runnable action)
    {
        startFade(action, false);
    }

    public void battleFlash (Runnable action)
    {
        startFade(action, true);
    }

    private void startFade (Runnable action, boolean isBattle)
    {
        if (this.whenBlack != null) return; // another fade is already running
        this.whenBlack = action;
        this.isBattleFade = isBattle;
        this.fadeOut = 0;
        this.fadeIn = 0;
    }

    // black right now, then fade in (is used when a battle is over)
    public void fadeIn ()
    {
        this.fadeIn = FADE_TIME;
    }

    public boolean isFading ()
    {
        return this.whenBlack != null;
    }

    // a screen that is opened in the middle of a fade would get mixed up with the screens that the fade opens and closes
    public void runAfterFade (Runnable action)
    {
        if (isFading()) this.whenFadeIsOver = action;
        else action.run();
    }


    // -------------------- UPDATE & DRAW -------------------- //


    public void update (Keys keys)
    {

        if (this.fadeIn > 0) this.fadeIn--;

        // the game stands still while the screen gets black
        if (this.whenBlack != null)
        {

            this.fadeOut++;
            int time = this.isBattleFade ? FLASH_TIME + WIPE_TIME : FADE_TIME;

            if (this.fadeOut >= time)
            {
                Runnable action = this.whenBlack;
                this.whenBlack = null; // first, because the action itself can start another fade
                this.fadeIn = FADE_TIME;
                action.run();

                // the action can have started another fade. Then wait for that one too
                if (!isFading() && this.whenFadeIsOver != null)
                {
                    Runnable waiting = this.whenFadeIsOver;
                    this.whenFadeIsOver = null;
                    waiting.run();
                }
            }

            return;

        }

        if (getTop() != null) getTop().update(keys);

    }

    public void draw (Graphics2D g)
    {

        g.setColor(Color.BLACK);
        g.fillRect(0, 0, GameScreen.WIDTH, GameScreen.HEIGHT);

        // find the lowest screen that is still visible, then draw from there to the top
        int first = this.stack.size() - 1;
        while (first > 0 && this.stack.get(first).isOverlay()) first--;

        for (int i = Math.max(0, first); i < this.stack.size(); i++) this.stack.get(i).draw(g);

        // draw the fade on top of everything
        if (this.whenBlack != null && this.isBattleFade) drawBattleFade(g);
        else if (this.whenBlack != null) drawBlack(g, (double) this.fadeOut / FADE_TIME);
        else if (this.fadeIn > 0) drawBlack(g, (double) this.fadeIn / FADE_TIME);

    }

    private void drawBlack (Graphics2D g, double amount)
    {
        // only 8 steps, so that it looks like an old console
        int alpha = Math.min(255, (int) (Math.ceil(amount * 8) * 32));
        g.setColor(new Color(0, 0, 0, alpha));
        g.fillRect(0, 0, GameScreen.WIDTH, GameScreen.HEIGHT);
    }

    // 1. the screen flashes 3 times | 2. black bars close from the left and the right
    private void drawBattleFade (Graphics2D g)
    {

        if (this.fadeOut < FLASH_TIME)
        {
            int part = this.fadeOut % 10;
            int alpha = (part < 5 ? part : 10 - part) * 40;
            g.setColor(new Color(255, 255, 255, alpha));
            g.fillRect(0, 0, GameScreen.WIDTH, GameScreen.HEIGHT);
            return;
        }

        int length = GameScreen.WIDTH * (this.fadeOut - FLASH_TIME) / (WIPE_TIME - 2);
        int height = GameScreen.HEIGHT / BARS;

        g.setColor(Color.BLACK);

        for (int i = 0; i < BARS; i++)
        {
            if (i % 2 == 0) g.fillRect(0, i * height, length, height);
            else g.fillRect(GameScreen.WIDTH - length, i * height, length, height);
        }

    }

}
