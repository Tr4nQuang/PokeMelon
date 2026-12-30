/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: The player throws a ball at the wild Pokémon. The Pokémon goes into the ball, the ball falls down and shakes, then it closes or breaks open

 * The result is already decided by CaptureItem before this animation starts. This class only shows it

 * Method Descriptions:
 * BallThrowStep: Receives the ball, how many tests were passed (0 to 4), and if the Pokémon is caught
 * update: Goes through the phases FLY, ABSORB, FALL, SHAKE and then CLICK or BREAK
 * draw: Draws the ball in the current phase
 * drawCaughtBall: Draws the ball after the Pokémon is caught
 **/


package BattleView;

import java.awt.Color;
import java.awt.Graphics2D;

import Screen.Keys;


public class BallThrowStep extends BattleStep
{

    // -------------------- CONSTANTS -------------------- //


    // length of each phase in updates
    private static final int FLY_TIME = 38;
    private static final int ABSORB_TIME = 26;
    private static final int FALL_TIME = 34;
    private static final int SHAKE_TIME = 44;
    private static final int CLICK_TIME = 56;
    private static final int BREAK_TIME = 26;

    private static final int MAX_SHAKES = 3;    // the 4th test is the click, so it is not shown as a shake
    private static final int BALL_X = BattlerView.ENEMY_X;
    private static final int GROUND = BattlerView.ENEMY_GROUND - 6;
    private static final int OPEN_HEIGHT = 52;  // how high above the ground the ball opens

    private static final Color LIGHT = new Color(0xffd8dc);
    private static final Color RED_LIGHT = new Color(0xff7078);
    private static final Color GOLD = new Color(0xf8c830);


    // -------------------- FIELDS -------------------- //


    private int itemId;
    private int shakes;
    private boolean isCaught;

    // start of the phases (counted in updates since the beginning)
    private int absorbStart, fallStart, shakeStart, endStart;


    // -------------------- CONSTRUCTORS -------------------- //


    public BallThrowStep (int itemId, int passedTests, boolean isCaught)
    {
        this.itemId = itemId;
        this.isCaught = isCaught;
        this.shakes = isCaught ? MAX_SHAKES : Math.min(MAX_SHAKES, passedTests);

        this.absorbStart = FLY_TIME;
        this.fallStart = this.absorbStart + ABSORB_TIME;
        this.shakeStart = this.fallStart + FALL_TIME;
        this.endStart = this.shakeStart + this.shakes * SHAKE_TIME + 14;
    }


    // -------------------- UPDATE -------------------- //


    @Override
    public boolean update (BattleScene scene, Keys keys)
    {

        BattlerView enemy = scene.getBattler(false);
        this.time++;

        // the pokemon turns red and is pulled up into the ball
        if (this.time >= this.absorbStart && this.time < this.fallStart)
        {
            double part = (double) (this.time - this.absorbStart) / ABSORB_TIME;
            enemy.tint = new Color(255, 128, 136, Math.min(255, (int) (part * 900)));
            enemy.size = Math.max(0.04, 1.0 - part);
            enemy.offsetY = (int) (-(OPEN_HEIGHT - 4) * part);
        }

        if (this.time == this.fallStart) enemy.isVisible = false;

        if (this.time < this.endStart) return false;

        if (this.isCaught)
        {
            enemy.isInfoVisible = false;
            scene.caughtBall = this.itemId; // the ball stays on the field until the battle ends
            return this.time >= this.endStart + CLICK_TIME;
        }

        // the pokemon breaks out of the ball
        double part = Math.min(1.0, (double) (this.time - this.endStart) / BREAK_TIME);
        enemy.isVisible = true;
        enemy.offsetY = 0;
        enemy.size = Math.min(1.0, 0.2 + part * 1.4);
        enemy.tint = part < 1.0 ? new Color(255, 255, 255, (int) (255 * (1 - part))) : null;

        return part >= 1.0;

    }


    // -------------------- DRAWING -------------------- //


    @Override
    public void draw (Graphics2D g, BattleScene scene)
    {

        int openY = GROUND - OPEN_HEIGHT;

        // 1. the ball flies (see drawOnTop)
        if (this.time < this.absorbStart) return;

        // 2. the ball is open
        if (this.time < this.fallStart)
        {
            BallArt.drawOpen(g, this.itemId, BALL_X, openY);
            Particles.drawBurst(g, BALL_X, openY, this.time - this.absorbStart, ABSORB_TIME, RED_LIGHT, LIGHT);
        }

        // 3. the ball falls down and jumps up 2 times
        else if (this.time < this.shakeStart)
        {
            double part = (double) (this.time - this.fallStart) / FALL_TIME;
            int height;

            if (part < 0.45) height = (int) (OPEN_HEIGHT * (1 - part * part / (0.45 * 0.45)));
            else if (part < 0.75) height = (int) (18 * Math.sin((part - 0.45) / 0.30 * Math.PI));
            else height = (int) (6 * Math.sin((part - 0.75) / 0.25 * Math.PI));

            drawBall(g, BALL_X, GROUND - height, 0, false);
        }

        // 4. the ball shakes
        else if (this.time < this.endStart)
        {
            int inShake = (this.time - this.shakeStart) % SHAKE_TIME;
            boolean isShaking = this.time - this.shakeStart < this.shakes * SHAKE_TIME && inShake >= 18;
            double angle = isShaking ? Math.sin((inShake - 18) / 26.0 * 2 * Math.PI) * 0.6 : 0;
            drawBall(g, BALL_X + (int) Math.round(angle * 6), GROUND, angle, false);
        }

        // 5. click! The ball becomes dark and stars fly up
        else if (this.isCaught)
        {
            int age = this.time - this.endStart;
            for (int i = 0; i < 3 && age < 40; i++)
            {
                double part = age / 40.0;
                int x = BALL_X + (int) ((i - 1) * 30 * part);
                int y = GROUND - 8 - (int) (Math.sin(part * Math.PI * 0.8) * 30);
                Particles.draw(g, Particles.STAR, x, y, new Color[] {GOLD.darker(), GOLD, Color.WHITE});
            }
        }

        // 6. the ball breaks open
        else
        {
            Particles.drawBurst(g, BALL_X, GROUND - 10, this.time - this.endStart, BREAK_TIME, Color.WHITE, LIGHT);
        }

    }

    // the ball flies in a high curve, in front of the box of the enemy
    @Override
    public void drawOnTop (Graphics2D g, BattleScene scene)
    {

        if (this.time >= this.absorbStart) return;

        double part = (double) this.time / FLY_TIME;
        int x = between(40, BALL_X, part);
        int y = between(130, GROUND - OPEN_HEIGHT, part) - (int) (Math.sin(part * Math.PI) * 56);
        BallArt.draw(g, this.itemId, x, y, part * 16, false);

    }

    // the closed ball with the caught pokemon
    public static void drawCaughtBall (Graphics2D g, int itemId)
    {
        g.setColor(new Color(0, 0, 0, 70));
        g.fillOval(BALL_X - 8, GROUND + 4, 16, 5);
        BallArt.draw(g, itemId, BALL_X, GROUND, 0, true);
    }

    private void drawBall (Graphics2D g, int x, int y, double angle, boolean isDark)
    {
        g.setColor(new Color(0, 0, 0, 70));
        g.fillOval(x - 8, GROUND + 4, 16, 5);
        BallArt.draw(g, this.itemId, x, y, angle, isDark);
    }

}
