/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: One small part of a battle animation, e.g. a message, a moving HP bar or a ball that is thrown
 * EventPlayer plays the steps one after another

 * Method Descriptions:
 * start: Is called once, right before the first update
 * update: Is called 60 times a second. Returns true when the step is finished
 * canBeSpedUp: Returns true if holding A or B makes this step faster
 * draw: Draws the extra pictures of this step on top of the field (e.g. flames)
 * drawOnTop: Draws above everything else, even above the boxes (e.g. the new stats after a level up)
 **/


package BattleView;

import java.awt.Graphics2D;

import Screen.Button;
import Screen.Keys;


public abstract class BattleStep
{

    protected int time = 0; // updates since the step started


    public void start (BattleScene scene) { }

    // can the step run faster while A or B is held? (no: steps that wait for a key, because they handle the keys themselves)
    public boolean canBeSpedUp ()
    {
        return true;
    }

    public abstract boolean update (BattleScene scene, Keys keys);

    public void draw (Graphics2D g, BattleScene scene) { }

    public void drawOnTop (Graphics2D g, BattleScene scene) { }


    // did the player press a key to go on?
    protected static boolean isNextPressed (Keys keys)
    {
        return keys.isPressed(Button.A) || keys.isPressed(Button.B);
    }

    // value that goes from a to b while part goes from 0.0 to 1.0
    protected static int between (double a, double b, double part)
    {
        return (int) Math.round(a + (b - a) * Math.max(0, Math.min(1, part)));
    }

}
