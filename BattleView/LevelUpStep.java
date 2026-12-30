/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Shows the new stats of a Pokémon after a level up, first how much they grew and then their new values

 * Method Descriptions:
 * LevelUpStep: Receives the stats before and after (HP, attack, defence, speed)
 * start: Updates the level and the HP in the box of the Pokémon
 * drawOnTop: Draws the window with the stats
 **/


package BattleView;

import java.awt.Color;
import java.awt.Graphics2D;

import MenuView.UiBox;
import Screen.Keys;
import Screen.PixelFont;


public class LevelUpStep extends BattleStep
{

    private static final String[] NAMES = {"Max. HP", "Attack", "Defense", "Speed"};
    private static final int X = 188, Y = 40, WIDTH = 124, ROW = 17;
    private static final Color GROWTH = new Color(0x2c9048);

    private int level;
    private int[] before, after;
    private int hp;
    private boolean isTotalShown = false; // false: the growth is shown | true: the new values are shown


    public LevelUpStep (int level, int[] before, int[] after, int hp)
    {
        this.level = level;
        this.before = before;
        this.after = after;
        this.hp = hp;
    }

    @Override
    public void start (BattleScene scene)
    {
        BattlerView battler = scene.getBattler(true);
        battler.level = this.level;
        battler.maxHp = this.after[0];
        battler.hp = this.hp;
        battler.expPart = 0;
    }

    @Override
    public boolean canBeSpedUp ()
    {
        return false;
    }

    @Override
    public boolean update (BattleScene scene, Keys keys)
    {

        this.time++;
        scene.isArrowVisible = true;
        if (this.time < 10 || !isNextPressed(keys)) return false; // do not close the window by accident

        if (!this.isTotalShown)
        {
            this.isTotalShown = true;
            this.time = 0;
            return false;
        }

        scene.isArrowVisible = false;
        return true;

    }

    @Override
    public void drawOnTop (Graphics2D g, BattleScene scene)
    {

        UiBox.drawBox(g, X, Y, WIDTH, 14 + NAMES.length * ROW);

        for (int i = 0; i < NAMES.length; i++)
        {

            int y = Y + 11 + i * ROW;
            PixelFont.drawShadow(g, NAMES[i], X + 12, y, UiBox.TEXT, UiBox.TEXT_SHADOW);

            int growth = this.after[i] - this.before[i];
            String value = this.isTotalShown ? "" + this.after[i] : (growth < 0 ? "" : "+") + growth;
            PixelFont.drawRight(g, value, X + WIDTH - 12, y, this.isTotalShown ? UiBox.TEXT : GROWTH, UiBox.TEXT_SHADOW);

        }

    }

}
