/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: One Pokémon on the battle screen, with its picture and its information box
 * It remembers what is SHOWN right now (e.g. an HP bar that is still going down). The real values are already in the Pokemon object, so animations change this class only

 * Method Descriptions:
 * show: Puts a Pokémon on the screen with the given HP
 * refresh: Reads the name, level and EXP again (is used after evolving or levelling up)
 * expPart: Returns how full the EXP bar is, from 0.0 to 1.0
 * drawPokemon: Draws the picture with its shadow and the effects of the running animation
 * drawInfo: Draws the box with the name, level, HP bar and (only for the player) the EXP bar
 **/


package BattleView;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.image.BufferedImage;

import MenuView.UiBox;
import Pokemon.Pokemon;
import Screen.PixelFont;


public class BattlerView
{

    // -------------------- CONSTANTS -------------------- //


    // where the feet of the pokemon stand on the screen
    public static final int ENEMY_X = 236;
    public static final int ENEMY_GROUND = 105;
    public static final int PLAYER_X = 74;
    public static final int PLAYER_GROUND = 165;

    private static final int ENEMY_BOX_X = 8, ENEMY_BOX_Y = 10, ENEMY_BOX_HEIGHT = 33;
    private static final int PLAYER_BOX_X = 180, PLAYER_BOX_Y = 120, PLAYER_BOX_HEIGHT = 51;
    private static final int BOX_WIDTH = 134;
    private static final int BAR_WIDTH = 100;

    private static final int MAX_LEVEL = 100;
    private static final int SHADOW_EDGE = 4; // the shadow is a little wider than the pokemon
    private static final Color SHADOW = new Color(0, 0, 0, 60);
    private static final Color HP_LABEL = new Color(0xe8923a);
    private static final Color EXP_LABEL = new Color(0x3f7fc8);


    // -------------------- FIELDS -------------------- //


    public final boolean isPlayer;

    // what is written in the information box
    private Pokemon pokemon = null;
    private int pokemonId = 0;
    private String name = "";
    public int level = 0;
    public double hp = 0;      // is a double, so that the bar can move smoothly
    public int maxHp = 1;
    public double expPart = 0; // 0.0: just levelled up | 1.0: next level

    // changed by the animations
    public boolean isVisible = false;     // is the pokemon on the field?
    public boolean isInfoVisible = false; // is the information box shown?
    public int offsetX = 0;
    public int offsetY = 0;
    public double size = 1.0;             // smaller than 1.0 while the pokemon comes out of a ball
    public Color tint = null;             // draw the pokemon in this colour only (e.g. white while it comes out of a ball)
    public boolean isBreathing = false;   // move up and down a little (while the player thinks about the next move)
    public int sink = 0;                  // how many pixels the pokemon has sunk into the ground (fainting)


    // -------------------- CONSTRUCTORS -------------------- //


    public BattlerView (boolean isPlayer)
    {
        this.isPlayer = isPlayer;
    }


    // -------------------- CHANGING THE POKEMON -------------------- //


    public void show (Pokemon inputPokemon, double inputHp, int inputMaxHp)
    {

        this.pokemon = inputPokemon;
        this.hp = inputHp;
        this.maxHp = inputMaxHp;
        this.offsetX = this.offsetY = this.sink = 0;
        this.size = 1.0;
        this.tint = null;
        refresh();

    }

    public void refresh ()
    {
        this.pokemonId = this.pokemon.getId();
        this.name = PokemonNames.ofPokemon(this.pokemon.getName());
        this.level = this.pokemon.getLevel();
        this.expPart = expPart(this.pokemon, this.level, this.pokemon.getExp());
    }

    // how much of the way from this level to the next one is done
    public static double expPart (Pokemon pokemon, int level, int exp)
    {

        if (level >= MAX_LEVEL) return 1; // there is no next level => the bar stays full
        if (pokemon.getGrowthRate() == null) return 0;

        // nextLevelCalculator returns the exp of the level after the one that it receives
        double start = pokemon.getGrowthRate().nextLevelCalculator(level - 1);
        double end = pokemon.getGrowthRate().nextLevelCalculator(level);

        if (end <= start) return 0;
        return Math.max(0, Math.min(1, (exp - start) / (end - start)));

    }


    // -------------------- GETTERS -------------------- //


    public Pokemon getPokemon ()
    {
        return this.pokemon;
    }

    public String getName ()
    {
        return this.name;
    }

    public int getPictureId ()
    {
        return this.pokemonId;
    }

    public void setPicture (int inputPokemonId, String inputName)
    {
        this.pokemonId = inputPokemonId;
        this.name = PokemonNames.ofPokemon(inputName);
    }

    // the point on the ground below the pokemon
    public int groundX ()
    {
        return this.isPlayer ? PLAYER_X : ENEMY_X;
    }

    public int groundY ()
    {
        return this.isPlayer ? PLAYER_GROUND : ENEMY_GROUND;
    }

    // the middle of the pokemon's body (attacks fly from here and to here)
    public int bodyY ()
    {
        BufferedImage picture = getPicture();
        int height = PokemonSprites.getFeet(picture) - PokemonSprites.getHead(picture);
        return groundY() - Math.max(16, height / 2);
    }

    private BufferedImage getPicture ()
    {
        return this.isPlayer ? PokemonSprites.getBack(this.pokemonId) : PokemonSprites.getFront(this.pokemonId);
    }


    // -------------------- DRAWING -------------------- //


    public void drawPokemon (Graphics2D g)
    {

        if (!this.isVisible || this.pokemon == null) return;

        BufferedImage picture = getPicture();
        if (this.tint != null) picture = PictureTools.tint(picture, this.tint);

        int width = (int) Math.round(picture.getWidth() * this.size);
        int height = (int) Math.round(picture.getHeight() * this.size);
        int feet = (int) Math.round((PokemonSprites.getFeet(getPicture()) + 1) * this.size);

        int x = groundX() + this.offsetX - width / 2;
        int y = groundY() + this.offsetY - feet + this.sink;
        if (this.isBreathing) y += 1;

        // shadow below the feet
        if (this.sink == 0)
        {
            int[] stand = PokemonSprites.getStand(getPicture());
            int shadowWidth = (int) ((stand[1] - stand[0] + 1 + SHADOW_EDGE * 2) * this.size);
            g.setColor(SHADOW);
            g.fillOval(x + (int) ((stand[0] - SHADOW_EDGE) * this.size), groundY() - 5, shadowWidth, 9);
        }

        // a fainting pokemon disappears below the line of the ground
        Shape oldClip = g.getClip();
        if (this.sink > 0) g.clipRect(0, 0, BattleScene.WIDTH, groundY() + 1);
        g.drawImage(picture, x, y, width, height, null);
        g.setClip(oldClip);

    }

    public void drawInfo (Graphics2D g)
    {

        if (!this.isInfoVisible || this.pokemon == null) return;

        int x = this.isPlayer ? PLAYER_BOX_X : ENEMY_BOX_X;
        int y = this.isPlayer ? PLAYER_BOX_Y : ENEMY_BOX_Y;

        // shadow, then the box
        g.setColor(SHADOW);
        g.fillRect(x + 3, y + 3, BOX_WIDTH, this.isPlayer ? PLAYER_BOX_HEIGHT : ENEMY_BOX_HEIGHT);
        UiBox.drawPanel(g, x, y, BOX_WIDTH, this.isPlayer ? PLAYER_BOX_HEIGHT : ENEMY_BOX_HEIGHT, UiBox.PAPER, UiBox.FRAME_DARK);

        String levelText = "Lv" + this.level;
        PixelFont.drawShadow(g, PixelFont.fit(this.name, BOX_WIDTH - 20 - PixelFont.width(levelText)), x + 7, y + 6, UiBox.TEXT, UiBox.TEXT_SHADOW);
        PixelFont.drawRight(g, levelText, x + BOX_WIDTH - 7, y + 6, UiBox.TEXT, UiBox.TEXT_SHADOW);

        // a living pokemon never shows 0 HP
        int shownHp = (int) Math.ceil(this.hp);

        PixelFont.draw(g, "HP", x + 8, y + 19, HP_LABEL);
        UiBox.drawHpBar(g, x + BOX_WIDTH - BAR_WIDTH - 7, y + 20, BAR_WIDTH, shownHp, this.maxHp);

        if (this.isPlayer)
        {
            PixelFont.drawRight(g, shownHp + "/" + this.maxHp, x + BOX_WIDTH - 7, y + 27, UiBox.TEXT, UiBox.TEXT_SHADOW);
            PixelFont.draw(g, "EXP", x + 8, y + 39, EXP_LABEL);
            UiBox.drawExpBar(g, x + BOX_WIDTH - BAR_WIDTH - 7, y + 41, BAR_WIDTH, this.expPart);
        }

    }

}
