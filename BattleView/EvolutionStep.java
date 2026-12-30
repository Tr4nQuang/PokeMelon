/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: The Pokémon changes into its next form. The whole field becomes dark, the 2 shapes blink faster and faster, then the new form appears

 * Method Descriptions:
 * EvolutionStep: Receives the old and the new Pokémon
 * update: Counts the time and shows the new form at the end
 * draw: Draws the animation over the field
 **/


package BattleView;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import Screen.Button;
import Screen.Keys;


public class EvolutionStep extends BattleStep
{

    // -------------------- CONSTANTS -------------------- //


    private static final int SHOW_OLD = 40;    // the old form is shown in its colours
    private static final int WHITEN = 36;      // it becomes white
    private static final int CHANGE = 190;     // the 2 shapes blink
    private static final int FLASH = 14;       // the screen becomes white
    private static final int SHOW_NEW = 70;    // the new form gets its colours

    private static final int FAST_SPEED = 4;

    private static final int CHANGE_START = SHOW_OLD + WHITEN;
    private static final int FLASH_START = CHANGE_START + CHANGE;
    private static final int NEW_START = FLASH_START + FLASH;

    private static final int CENTER_X = BattleScene.WIDTH / 2;
    private static final int GROUND = 138;


    // -------------------- FIELDS -------------------- //


    private int oldId, newId;
    private String newName;
    private MessageStep before, after; // messages at the start and at the end


    // -------------------- CONSTRUCTORS -------------------- //


    public EvolutionStep (int oldId, int newId, String oldName, String newName)
    {
        String shownOldName = PokemonNames.ofPokemon(oldName);
        this.before = new MessageStep("What? " + shownOldName + " is evolving!", 20, false);
        this.after = new MessageStep("Congratulations! Your " + shownOldName + " evolved into " + PokemonNames.ofPokemon(newName) + "!", 0, true);
        this.oldId = oldId;
        this.newId = newId;
        this.newName = newName;
    }

    // download the picture of the new form as early as possible
    @Override
    public void start (BattleScene scene)
    {
        PokemonSprites.preload(this.newId);
        scene.areInfosHidden = true;
    }


    // -------------------- UPDATE & DRAW -------------------- //


    @Override
    public boolean canBeSpedUp ()
    {
        return false;
    }

    @Override
    public boolean update (BattleScene scene, Keys keys)
    {

        // the animation waits until the first message is read
        if (this.time == 0 && !this.before.update(scene, keys)) return false;

        // hold A or B to make the animation faster
        boolean isFast = keys.isHeld(Button.A) || keys.isHeld(Button.B);
        this.time += isFast ? FAST_SPEED : 1;
        if (this.time >= NEW_START) scene.getBattler(true).setPicture(this.newId, this.newName);
        if (this.time < NEW_START + SHOW_NEW || !this.after.update(scene, keys)) return false;

        scene.areInfosHidden = false;
        return true;

    }

    @Override
    public void draw (Graphics2D g, BattleScene scene)
    {
        drawBackground(g, this.time);

        if (this.time < CHANGE_START)
        {
            int alpha = Math.max(0, Math.min(255, 255 * (this.time - SHOW_OLD) / WHITEN));
            drawShape(g, this.oldId, 1.0, new Color(255, 255, 255, alpha));
        }

        else if (this.time < FLASH_START)
        {
            // the changes become faster: the length of one change goes from 28 to 4 updates
            double part = (double) (this.time - CHANGE_START) / CHANGE;
            double swing = Math.sin(part * part * 58);
            boolean isOldShown = swing < 0.0 || part < 0.02;
            double size = 0.45 + 0.55 * Math.abs(swing);
            drawShape(g, isOldShown ? this.oldId : this.newId, part < 0.02 ? 1.0 : size, Color.WHITE);
        }

        else
        {
            int alpha = Math.max(0, 255 - 255 * (this.time - NEW_START) / 24);
            drawShape(g, this.newId, 1.0, new Color(255, 255, 255, Math.min(255, alpha)));

            // sparkles fly away from the new form
            int age = this.time - NEW_START;
            for (int i = 0; i < 14 && age > 0 && age < 50; i++)
            {
                double angle = i * 2 * Math.PI / 14 + 0.2;
                int x = (int) (CENTER_X + Math.cos(angle) * (20 + age * 2.4));
                int y = (int) (GROUND - 44 + Math.sin(angle) * (16 + age * 1.6));
                Particles.draw(g, Particles.SPARKLE, x, y, new Color[] {new Color(0xf8d848), new Color(0xfff6b0), Color.WHITE});
            }
        }

        if (this.time >= FLASH_START && this.time < NEW_START + 10)
        {
            g.setColor(new Color(255, 255, 255, this.time < NEW_START ? 255 : 255 - 25 * (this.time - NEW_START)));
            g.fillRect(0, 0, BattleScene.WIDTH, BattleScene.HEIGHT);
        }

    }

    // a dark field with light that moves up
    static void drawBackground (Graphics2D g, int time)
    {

        for (int y = 0; y < BattleScene.HEIGHT; y += 8)
        {
            int light = 22 + y * 40 / BattleScene.HEIGHT;
            g.setColor(new Color(light / 2, light, light + 34));
            g.fillRect(0, y, BattleScene.WIDTH, 8);
        }

        for (int i = 0; i < 40; i++)
        {
            int speed = 1 + i % 3;
            int x = i * 53 % BattleScene.WIDTH;
            int y = BattleScene.HEIGHT - (time * speed + i * 37) % (BattleScene.HEIGHT + 20);
            g.setColor(new Color(150 + speed * 30, 210 + speed * 10, 255, 70 + speed * 40));
            g.fillRect(x, y, speed == 3 ? 2 : 1, 4 + speed * 3);
        }

        // light on the ground
        g.setColor(new Color(120, 170, 220, 80));
        g.fillOval(CENTER_X - 70, GROUND - 11, 140, 22);
        g.setColor(new Color(170, 215, 250, 90));
        g.fillOval(CENTER_X - 46, GROUND - 7, 92, 14);

    }

    private static void drawShape (Graphics2D g, int pokemonId, double size, Color tint)
    {

        BufferedImage picture = PokemonSprites.getFront(pokemonId);
        int width = (int) (picture.getWidth() * size);
        int height = (int) (picture.getHeight() * size);
        int feet = (int) ((PokemonSprites.getFeet(picture) + 1) * size);

        g.drawImage(PictureTools.tint(picture, tint), CENTER_X - width / 2, GROUND - feet, width, height, null);

    }

}
