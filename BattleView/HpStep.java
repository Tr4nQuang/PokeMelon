/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Moves the HP bar of a Pokémon to its new value

 * Method Descriptions:
 * HpStep: Receives the HP before and after the change
 * update: Moves the bar a little (a big change is faster, so the step never takes long)
 **/


package BattleView;

import Screen.Keys;


public class HpStep extends BattleStep
{

    private static final int MAX_TIME = 45;
    private static final int WAIT_AFTER = 12;

    private boolean isPlayer;
    private int hpBefore, hpAfter;
    private int length;


    public HpStep (boolean isPlayer, int hpBefore, int hpAfter, int maxHp)
    {
        this.isPlayer = isPlayer;
        this.hpBefore = hpBefore;
        this.hpAfter = hpAfter;
        this.length = Math.max(8, (int) (1.5 * MAX_TIME * Math.abs(hpAfter - hpBefore) / Math.max(1, maxHp)));
        this.length = Math.min(this.length, MAX_TIME);
    }

    @Override
    public boolean update (BattleScene scene, Keys keys)
    {

        BattlerView battler = scene.getBattler(this.isPlayer);
        this.time++;

        double part = Math.min(1.0, (double) this.time / this.length);
        battler.hp = this.hpBefore + (this.hpAfter - this.hpBefore) * part;

        return this.time >= this.length + WAIT_AFTER;

    }

}
