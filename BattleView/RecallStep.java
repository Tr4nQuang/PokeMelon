/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: The Pokémon goes back into its ball: it turns red and becomes smaller

 * Method Descriptions:
 * update: Makes the Pokémon smaller
 **/


package BattleView;

import java.awt.Color;

import Screen.Keys;


public class RecallStep extends BattleStep
{

    private static final int LENGTH = 20;

    private boolean isPlayer;


    public RecallStep (boolean isPlayer)
    {
        this.isPlayer = isPlayer;
    }

    @Override
    public boolean update (BattleScene scene, Keys keys)
    {

        BattlerView battler = scene.getBattler(this.isPlayer);
        this.time++;

        battler.isInfoVisible = false;
        battler.tint = new Color(255, 96, 96, Math.min(255, this.time * 40));
        battler.size = Math.max(0.05, 1.0 - (double) this.time / LENGTH);

        if (this.time < LENGTH) return false;

        battler.isVisible = false;
        battler.tint = null;
        battler.size = 1.0;
        return true;

    }

}
