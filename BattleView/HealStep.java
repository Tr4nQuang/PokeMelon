/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Green sparkles rise around the Pokémon that was healed

 * Method Descriptions:
 * draw: Draws the sparkles
 **/


package BattleView;

import java.awt.Color;
import java.awt.Graphics2D;

import Screen.Keys;


public class HealStep extends BattleStep
{

    private static final int LENGTH = 36;
    private static final Color[] COLORS = {new Color(0x38b060), new Color(0x90f0a0), Color.WHITE};

    private boolean isPlayer;


    public HealStep (boolean isPlayer)
    {
        this.isPlayer = isPlayer;
    }

    @Override
    public boolean update (BattleScene scene, Keys keys)
    {
        this.time++;
        return this.time >= LENGTH;
    }

    @Override
    public void draw (Graphics2D g, BattleScene scene)
    {

        BattlerView battler = scene.getBattler(this.isPlayer);

        for (int i = 0; i < 12; i++)
        {
            int age = this.time - i * 2;
            if (age < 0 || age > 16) continue;
            Particles.draw(g, Particles.SPARKLE, battler.groundX() + (i * 43 % 73) - 36, battler.bodyY() + 30 - age * 3, COLORS);
        }

    }

}
