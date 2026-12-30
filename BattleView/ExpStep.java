/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Fills the EXP bar of the player's Pokémon

 * Method Descriptions:
 * ExpStep: Receives where the bar starts and ends (0.0 to 1.0), and the level that is shown meanwhile
 * update: Fills the bar a little more
 **/


package BattleView;

import Screen.Keys;


public class ExpStep extends BattleStep
{

    private static final int FULL_BAR_TIME = 60; // updates that a completely empty bar needs to become full
    private static final int WAIT_AFTER = 8;

    private double from, to;
    private int level;


    public ExpStep (int level, double from, double to)
    {
        this.level = level;
        this.from = from;
        this.to = to;
    }

    @Override
    public boolean update (BattleScene scene, Keys keys)
    {

        BattlerView battler = scene.getBattler(true);
        double length = Math.max(1, (this.to - this.from) * FULL_BAR_TIME);

        this.time++;
        battler.level = this.level;
        battler.expPart = this.from + (this.to - this.from) * Math.min(1.0, this.time / length);

        return this.time >= length + WAIT_AFTER;

    }

}
