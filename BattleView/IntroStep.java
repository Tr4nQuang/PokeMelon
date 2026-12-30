/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: The start of a battle: the enemy comes in from the right side, and the player from the left side

 * Method Descriptions:
 * update: Moves both sides to their places
 **/


package BattleView;

import java.awt.image.BufferedImage;

import Screen.Keys;


public class IntroStep extends BattleStep
{

    private static final int LENGTH = 48;

    private BufferedImage playerPicture;
    private BufferedImage trainerPicture; // null in a battle against a wild pokemon


    public IntroStep (BufferedImage playerPicture, BufferedImage trainerPicture)
    {
        this.playerPicture = playerPicture;
        this.trainerPicture = trainerPicture;
    }

    @Override
    public void start (BattleScene scene)
    {
        scene.playerPerson = this.playerPicture;
        scene.enemyPerson = this.trainerPicture;
        if (this.trainerPicture == null) scene.getBattler(false).isVisible = true;
        place(scene, 0);
    }

    @Override
    public boolean update (BattleScene scene, Keys keys)
    {
        this.time++;
        double part = (double) this.time / LENGTH;
        place(scene, 1 - (1 - part) * (1 - part)); // fast at first, then slower
        return this.time >= LENGTH;
    }

    private void place (BattleScene scene, double part)
    {
        scene.playerPersonX = between(-60, BattlerView.PLAYER_X, part);
        scene.enemyPersonX = between(BattleScene.WIDTH + 60, BattlerView.ENEMY_X, part);
        scene.getBattler(false).offsetX = between(BattleScene.WIDTH + 60 - BattlerView.ENEMY_X, 0, part);
    }

}
