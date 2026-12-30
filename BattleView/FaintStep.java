/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: The Pokémon sinks into the ground and its box disappears

 * Method Descriptions:
 * update: Lets the Pokémon sink a little more
 **/


package BattleView;

import Screen.Keys;


public class FaintStep extends BattleStep
{

    private static final int SPEED = 4;        // pixels per update
    private static final int WAIT_AFTER = 15;

    private boolean isPlayer;


    public FaintStep (boolean isPlayer)
    {
        this.isPlayer = isPlayer;
    }

    @Override
    public boolean update (BattleScene scene, Keys keys)
    {

        BattlerView battler = scene.getBattler(this.isPlayer);
        this.time++;
        battler.sink = this.time * SPEED;

        if (battler.sink < PokemonSprites.SIZE) return false;

        battler.isVisible = false;
        battler.isInfoVisible = false;
        return this.time >= PokemonSprites.SIZE / SPEED + WAIT_AFTER;

    }

}
