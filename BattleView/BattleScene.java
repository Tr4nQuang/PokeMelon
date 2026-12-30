/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Everything that can be seen in a battle: the background, both Pokémon, their boxes and the message at the bottom
 * It only draws. What happens is decided by BattleScreen, and the animations (BattleStep) change the values in here

 * Method Descriptions:
 * BattleScene: Constructor that chooses the background of the area
 * getBattler: Returns the view of the player's or the enemy's Pokémon
 * update: Moves the things that never stop moving (e.g. the little arrow below a message)
 * draw: Draws the whole scene
 * drawMessage: Draws the message box with up to 2 lines
 * drawPartyBalls: Shows how many Pokémon an enemy trainer still has
 **/


package BattleView;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

import MenuView.UiBox;
import Player.Trainer;
import Pokemon.Pokemon;
import Screen.PixelFont;


public class BattleScene
{

    // -------------------- CONSTANTS -------------------- //


    public static final int WIDTH = 320;
    public static final int HEIGHT = 176;         // height of the field, the message box is below it
    public static final int MESSAGE_HEIGHT = 64;
    public static final int TEXT_WIDTH = 292;     // width of a message line

    private static final String DEFAULT_BACKGROUND = "kiwi_village";


    // -------------------- FIELDS -------------------- //


    private BufferedImage background;
    private BattlerView player = new BattlerView(true);
    private BattlerView enemy = new BattlerView(false);

    // pictures of the 2 people at the start of a battle (null: is not on the screen)
    public BufferedImage playerPerson = null;
    public BufferedImage enemyPerson = null;
    public int playerPersonX = 0;
    public int enemyPersonX = 0;

    // is null in a battle against a wild pokemon
    private Trainer enemyTrainer = null;
    public boolean isPartyVisible = false;

    public int caughtBall = 0; // id of the ball that lies on the field after a catch (0: none)

    // message at the bottom
    public String[] message = {"", ""};
    public boolean isArrowVisible = false;

    public boolean areInfosHidden = false; // true while an evolution covers the field
    public Color flash = null; // covers the whole field (e.g. white for a critical hit)
    public int shake = 0;      // moves the field sideways (is used for strong hits)
    public boolean isWaiting = false; // true while the player chooses what to do
    private int time = 0;


    // -------------------- CONSTRUCTORS -------------------- //


    public BattleScene (String areaName, int areaType, Trainer enemyTrainer)
    {
        this.background = PictureTools.load(chooseBackground(areaName, areaType));
        this.enemyTrainer = enemyTrainer;
    }

    // every area has its own background
    public static String chooseBackground (String areaName, int areaType)
    {

        Map<String, String> backgrounds = new HashMap<String, String>();
        backgrounds.put("Kiwi Village", "kiwi_village");
        backgrounds.put("Fruit City", "fruit_city");
        backgrounds.put("Watermelon Harbor", "watermelon_harbor");
        backgrounds.put("Coconut Ocean", "coconut_ocean");
        backgrounds.put("Persimmon Peak", "persimmon_peak");
        backgrounds.put("Berry Forest", "berry_forest");
        backgrounds.put("Shadow Cave", "shadow_cave");
        backgrounds.put("Power Plant", "power_plant");
        backgrounds.put("Guava Volcano", "guava_volcano");
        backgrounds.put("Gym Tower", "gym");

        // the names in the data base start with an emoji
        for (String name : backgrounds.keySet())
        {
            if (areaName != null && areaName.contains(name)) return backgrounds.get(name);
        }

        // unknown area => choose by its type (see Area.java)
        String[] byType = {DEFAULT_BACKGROUND, "fruit_city", "watermelon_harbor", "coconut_ocean", "shadow_cave", "guava_volcano", "power_plant", "persimmon_peak", "berry_forest"};
        if (areaType >= 0 && areaType < byType.length) return byType[areaType];
        return DEFAULT_BACKGROUND;

    }


    // -------------------- GETTERS -------------------- //


    public BattlerView getBattler (boolean isPlayer)
    {
        return isPlayer ? this.player : this.enemy;
    }

    public boolean isTrainerBattle ()
    {
        return this.enemyTrainer != null;
    }

    public Trainer getEnemyTrainer ()
    {
        return this.enemyTrainer;
    }

    public int getTime ()
    {
        return this.time;
    }


    // -------------------- UPDATE & DRAW -------------------- //


    public void update ()
    {
        this.time++;
        this.player.isBreathing = this.isWaiting && this.time / 24 % 2 == 1;
    }

    public void draw (Graphics2D g)
    {

        g.setColor(Color.BLACK);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // the first background stays in place, so that no black stripe can be seen at the side while the field shakes
        g.drawImage(this.background, 0, 0, null);
        g.translate(this.shake, 0);
        if (this.shake != 0) g.drawImage(this.background, 0, 0, null);

        if (this.enemyPerson != null) g.drawImage(this.enemyPerson, this.enemyPersonX - this.enemyPerson.getWidth() / 2, BattlerView.ENEMY_GROUND - this.enemyPerson.getHeight(), null);
        if (this.caughtBall > 0) BallThrowStep.drawCaughtBall(g, this.caughtBall);
        this.enemy.drawPokemon(g);

        if (this.playerPerson != null) g.drawImage(this.playerPerson, this.playerPersonX - this.playerPerson.getWidth() / 2, BattlerView.PLAYER_GROUND - this.playerPerson.getHeight(), null);
        this.player.drawPokemon(g);
        g.translate(-this.shake, 0);

        if (this.flash != null)
        {
            g.setColor(this.flash);
            g.fillRect(0, 0, WIDTH, HEIGHT);
        }

    }

    // boxes and message are drawn after the animation, so that no effect covers them
    public void drawBoxes (Graphics2D g)
    {
        if (!this.areInfosHidden)
        {
            this.enemy.drawInfo(g);
            this.player.drawInfo(g);
            if (this.isPartyVisible) drawPartyBalls(g);
        }

        drawMessage(g);
    }

    private void drawMessage (Graphics2D g)
    {

        UiBox.drawBox(g, 0, HEIGHT, WIDTH, MESSAGE_HEIGHT);

        for (int i = 0; i < this.message.length; i++)
        {
            PixelFont.drawShadow(g, this.message[i], 14, HEIGHT + 16 + i * 18, UiBox.TEXT, UiBox.TEXT_SHADOW);
        }

        // the arrow means: press A to go on
        if (this.isArrowVisible) PixelFont.draw(g, "▼", WIDTH - 20, HEIGHT + 46 + (this.time / 16) % 2, UiBox.TEXT_RED);

    }

    private void drawPartyBalls (Graphics2D g)
    {

        if (this.enemyTrainer == null) return;

        // a small dark label below the box of the enemy
        UiBox.drawPanel(g, 8, 46, 6 + this.enemyTrainer.getParty().getSize() * 11, 13, UiBox.FRAME_DARK, UiBox.FRAME_DARK);
        int x = 12;

        for (Pokemon pokemon : this.enemyTrainer.getParty().getParty())
        {
            if (pokemon == null) continue;
            // the enemy that is shown now can still have HP on the screen, although it is already defeated by the rules
            boolean isAlive = pokemon == this.enemy.getPokemon() ? this.enemy.hp > 0 : pokemon.getHp() > 0;
            BallArt.drawSmall(g, x, 48, isAlive);
            x += 11;
        }

    }

}
