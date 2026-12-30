/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: A ball flies to the field and opens, then the Pokémon grows out of it

 * Method Descriptions:
 * start: Puts the Pokémon on its place, but keeps it invisible until the ball opens
 * update: Moves the ball, then lets the Pokémon grow
 * draw: Draws the ball and the flash
 **/


package BattleView;

import java.awt.Color;
import java.awt.Graphics2D;

import Pokemon.Pokemon;
import Screen.Keys;


public class SendOutStep extends BattleStep
{

    private static final int THROW_TIME = 26;
    private static final int GROW_TIME = 14;
    private static final int FADE_TIME = 12; // the white colour disappears
    private static final int THROW_HEIGHT = 46;

    private boolean isPlayer;
    private Pokemon pokemon;
    private int hp, maxHp;


    public SendOutStep (boolean isPlayer, Pokemon pokemon, int hp, int maxHp)
    {
        this.isPlayer = isPlayer;
        this.pokemon = pokemon;
        this.hp = hp;
        this.maxHp = maxHp;
    }

    @Override
    public void start (BattleScene scene)
    {
        BattlerView battler = scene.getBattler(this.isPlayer);
        battler.show(this.pokemon, this.hp, this.maxHp);
        battler.isVisible = false;
        battler.isInfoVisible = false;
    }

    @Override
    public boolean update (BattleScene scene, Keys keys)
    {

        BattlerView battler = scene.getBattler(this.isPlayer);
        this.time++;

        int growing = this.time - THROW_TIME;
        if (growing < 0) return false;

        battler.isVisible = true;
        battler.isInfoVisible = true;
        battler.size = Math.min(1.0, 0.15 + 0.85 * growing / GROW_TIME);

        int fading = growing - GROW_TIME;
        int alpha = fading <= 0 ? 255 : Math.max(0, 255 - 255 * fading / FADE_TIME);
        battler.tint = alpha == 0 ? null : new Color(255, 255, 255, alpha);

        return fading >= FADE_TIME;

    }

    @Override
    public void draw (Graphics2D g, BattleScene scene)
    {

        BattlerView battler = scene.getBattler(this.isPlayer);
        int startX = this.isPlayer ? -10 : BattleScene.WIDTH + 10;
        int groundY = battler.groundY() - 8;

        if (this.time < THROW_TIME)
        {
            double part = (double) this.time / THROW_TIME;
            int x = between(startX, battler.groundX(), part);
            int y = groundY - 30 + between(0, 30, part) - (int) (Math.sin(part * Math.PI) * THROW_HEIGHT);
            BallArt.draw(g, BallArt.POKE_BALL, x, y, part * 12 * (this.isPlayer ? 1 : -1), false);
        }

        else if (this.time < THROW_TIME + GROW_TIME)
        {
            Particles.drawBurst(g, battler.groundX(), groundY - 16, this.time - THROW_TIME, GROW_TIME, new Color(0xfff6b8), new Color(0xffffff));
        }

    }

}
