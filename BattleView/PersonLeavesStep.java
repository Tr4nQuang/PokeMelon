/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: The player or the enemy trainer walks off the field, so that there is space for the Pokémon (or comes back at the end of the battle)

 * Method Descriptions:
 * update: Moves the person
 **/


package BattleView;

import Screen.Keys;


public class PersonLeavesStep extends BattleStep
{

    private static final int LENGTH = 18;

    private boolean isPlayer;
    private boolean isComingBack;


    public PersonLeavesStep (boolean isPlayer, boolean isComingBack)
    {
        this.isPlayer = isPlayer;
        this.isComingBack = isComingBack;
    }

    @Override
    public boolean update (BattleScene scene, Keys keys)
    {

        this.time++;
        double part = (double) this.time / LENGTH;
        if (this.isComingBack) part = 1 - part;

        if (this.isPlayer) scene.playerPersonX = between(BattlerView.PLAYER_X, -60, part);
        else scene.enemyPersonX = between(BattlerView.ENEMY_X, BattleScene.WIDTH + 60, part);

        if (this.time < LENGTH) return false;

        if (!this.isComingBack && this.isPlayer) scene.playerPerson = null;
        return true;

    }

}
