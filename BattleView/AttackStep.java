/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: The animation of a move. Every type has its own look, and strong moves shake the screen

 * Method Descriptions:
 * AttackStep: isPlayer is true if the player's Pokémon attacks
 * isContactType: Returns true for the types where the attacker jumps at its target
 * update: Moves the attacker, shakes the target and the screen
 * draw: Chooses the effect of the type
 * drawStream & drawClaws & drawCrosses & drawShine & drawWind & drawHits & drawRocks & drawDust & drawLightning & drawRings & drawBubbles: The effects
 **/


package BattleView;

import java.awt.Color;
import java.awt.Graphics2D;

import Screen.Keys;


public class AttackStep extends BattleStep
{

    // -------------------- CONSTANTS -------------------- //


    private static final int JUMP_TIME = 14;    // the attacker jumps forward and back
    private static final int EFFECT_TIME = 42;  // the effect flies to the target
    private static final int HIT_TIME = 24;     // the target blinks
    private static final int STRONG_POWER = 85; // moves with this power or more shake the screen


    // -------------------- FIELDS -------------------- //


    private boolean isPlayer;
    private String type;
    private int power;
    private boolean isHit;      // false: the target is not affected, so it does not blink
    private boolean isCritical;

    private int fromX, fromY, toX, toY;
    private Color[] colors;


    // -------------------- CONSTRUCTORS -------------------- //


    public AttackStep (boolean isPlayer, String type, int power, boolean isHit, boolean isCritical)
    {
        this.isPlayer = isPlayer;
        this.type = type;
        this.power = power;
        this.isHit = isHit;
        this.isCritical = isCritical;
        this.colors = chooseColors(type);
    }

    // dark, middle and light colour of the effect
    private static Color[] chooseColors (String type)
    {

        if (type.equals("fire")) return colors(0xd83018, 0xf88828, 0xfff07c);
        if (type.equals("water")) return colors(0x2058b8, 0x4898f0, 0xc8f0ff);
        if (type.equals("grass")) return colors(0x2c7434, 0x58b848, 0xb8ec78);
        if (type.equals("electric")) return colors(0xe8a818, 0xf8e040, 0xffffff);
        if (type.equals("ice")) return colors(0x58a8d8, 0xa8e4f8, 0xffffff);
        if (type.equals("poison")) return colors(0x702c88, 0xb058c8, 0xf0b8f8);
        if (type.equals("psychic")) return colors(0xc83078, 0xf868a8, 0xffd0e8);
        if (type.equals("ghost")) return colors(0x342050, 0x6c48a0, 0xc0a0f0);
        if (type.equals("dragon")) return colors(0x4028b0, 0x7860f0, 0x90e8f8);
        if (type.equals("fairy")) return colors(0xd05898, 0xf898c8, 0xffffff);
        if (type.equals("rock")) return colors(0x584028, 0x988058, 0xd0b888);
        if (type.equals("ground")) return colors(0x7c5428, 0xc09048, 0xecd094);
        if (type.equals("steel")) return colors(0x586078, 0xa8b0c8, 0xffffff);
        if (type.equals("dark")) return colors(0x201828, 0x584060, 0xb090c0);
        if (type.equals("bug")) return colors(0x587010, 0xa0c028, 0xecf890);
        if (type.equals("flying")) return colors(0x6088c8, 0xb0d0f8, 0xffffff);
        if (type.equals("fighting")) return colors(0xb03018, 0xf07838, 0xffe8b0);
        return colors(0xd89020, 0xf8d848, 0xffffff); // normal, and Struggle

    }

    private static Color[] colors (int dark, int middle, int light)
    {
        return new Color[] {new Color(dark), new Color(middle), new Color(light)};
    }

    private boolean isContactType ()
    {
        return this.type.equals("normal") || this.type.equals("fighting") || this.type.equals("flying") || this.type.equals("bug")
            || this.type.equals("dark") || this.type.equals("steel") || this.type.equals("none");
    }


    // -------------------- UPDATE -------------------- //


    @Override
    public void start (BattleScene scene)
    {

        BattlerView attacker = scene.getBattler(this.isPlayer);
        BattlerView target = scene.getBattler(!this.isPlayer);
        int direction = this.isPlayer ? 1 : -1;

        this.fromX = attacker.groundX() + direction * 26;
        this.fromY = attacker.bodyY() - 4;
        this.toX = target.groundX();
        this.toY = target.bodyY();

    }

    @Override
    public boolean update (BattleScene scene, Keys keys)
    {

        BattlerView attacker = scene.getBattler(this.isPlayer);
        BattlerView target = scene.getBattler(!this.isPlayer);
        this.time++;

        // 1. the attacker jumps forward (far if it touches its target)
        double jump = this.time < JUMP_TIME ? Math.sin(Math.PI * this.time / JUMP_TIME) : 0;
        int distance = isContactType() ? 30 : 9;
        attacker.offsetX = (int) (jump * distance) * (this.isPlayer ? 1 : -1);
        attacker.offsetY = (int) (jump * distance / 3) * (this.isPlayer ? -1 : 1);

        // 2. the effect flies (is drawn in draw)

        // 3. the target blinks and shakes
        int hit = this.time - JUMP_TIME / 2 - EFFECT_TIME;

        if (hit >= 0 && hit < HIT_TIME && this.isHit)
        {
            target.isVisible = hit / 3 % 2 == 1;
            target.offsetX = hit / 2 % 2 == 0 ? 2 : -2;

            boolean isStrong = this.power >= STRONG_POWER || this.isCritical;
            scene.shake = isStrong && hit < 16 ? (hit / 2 % 2 == 0 ? 3 : -3) : 0;
            scene.flash = this.isCritical && hit < 4 ? new Color(255, 255, 255, 170) : null;
        }

        if (hit < HIT_TIME && (this.isHit || hit < 0)) return false;

        attacker.offsetX = attacker.offsetY = target.offsetX = 0;
        target.isVisible = true;
        scene.shake = 0;
        scene.flash = null;
        return true;

    }


    // -------------------- DRAWING -------------------- //


    @Override
    public void draw (Graphics2D g, BattleScene scene)
    {

        int t = this.time - JUMP_TIME / 2;
        if (t < 0 || t >= EFFECT_TIME) return;

        if (this.type.equals("fire")) drawStream(g, t, Particles.FLAME, 4, true);
        else if (this.type.equals("water")) drawStream(g, t, Particles.DROP, 5, false);
        else if (this.type.equals("grass")) drawStream(g, t, Particles.LEAF, 14, true);
        else if (this.type.equals("ice")) drawStream(g, t, Particles.FLAKE, 9, false);
        else if (this.type.equals("fairy")) drawStream(g, t, Particles.HEART, 12, false);
        else if (this.type.equals("dragon")) drawStream(g, t, Particles.FLAME, 13, true);
        else if (this.type.equals("ghost")) drawStream(g, t, Particles.ORB, 16, true);
        else if (this.type.equals("electric")) drawLightning(g, t);
        else if (this.type.equals("psychic")) drawRings(g, t);
        else if (this.type.equals("poison")) drawBubbles(g, t);
        else if (this.type.equals("rock")) drawRocks(g, t);
        else if (this.type.equals("ground")) drawDust(g, t);
        else if (this.type.equals("normal") || this.type.equals("fighting") || this.type.equals("none")) drawHits(g, t);
        else if (this.type.equals("flying")) drawWind(g, t);
        else if (this.type.equals("bug")) drawCrosses(g, t);
        else if (this.type.equals("steel")) drawShine(g, t);
        else drawClaws(g, t); // dark

    }

    // many small pictures fly from the attacker to the target. wave: how far they swing up and down
    private void drawStream (Graphics2D g, int t, String[] picture, int wave, boolean isTwisted)
    {

        int count = Math.max(10, Math.min(26, this.power / 4)); // a strong move has more pictures
        int flight = 22;                                        // updates that one picture needs
        double wait = 22.0 / count;                             // updates between 2 pictures
        double width = this.power >= STRONG_POWER ? 1.8 : 1.0;  // a strong move is also wider

        for (int i = 0; i < count; i++)
        {

            int age = (int) (t - i * wait);
            if (age < 0) continue;

            if (age < flight)
            {
                double part = (double) age / flight;
                double swing = Math.sin(part * 7 + (isTwisted ? i * Math.PI : i * 0.8)) * wave * width * (0.4 + part);
                int x = between(this.fromX, this.toX, part);
                int y = between(this.fromY, this.toY, part) + (int) swing;
                Particles.draw(g, picture, x, y, this.colors);
            }

            // it has arrived => fly away from the target in all directions
            else if (age < flight + 12)
            {
                double angle = i * 2.4;
                double distance = 6 + (age - flight) * 2.2;
                Particles.draw(g, picture, (int) (this.toX + Math.cos(angle) * distance), (int) (this.toY + Math.sin(angle) * distance * 0.8), this.colors);
            }

        }

    }

    // one curved cut from the top to the bottom. direction: 1 falls to the left, -1 falls to the right
    private void drawCut (Graphics2D g, int middleX, int middleY, int direction, int age, int width)
    {

        if (age < 0 || age > 14) return;

        double end = Math.min(1.0, age / 7.0);
        double begin = Math.max(0.0, (age - 6) / 8.0);

        for (double part = begin; part < end; part += 0.02)
        {

            // thick in the middle
            int thickness = (int) (1 + width * Math.sin(part * Math.PI));
            int x = middleX + direction * (int) (Math.sin(part * Math.PI) * 10 - part * 40 + 15);
            int y = middleY - 30 + (int) (part * 56);

            g.setColor(this.colors[1]);
            g.fillRect(x - thickness / 2 - 1, y, thickness + 2, 2);
            g.setColor(this.colors[2]);
            g.fillRect(x - thickness / 2, y, Math.max(1, thickness - 1), 1);

        }

    }

    // dark: the field gets dark and 3 claws scratch at the same time, once from each side
    private void drawClaws (Graphics2D g, int t)
    {

        g.setColor(new Color(16, 8, 32, 90));
        g.fillRect(0, 0, BattleScene.WIDTH, BattleScene.HEIGHT);

        for (int i = 0; i < 3; i++)
        {
            drawCut(g, this.toX + (i - 1) * 16, this.toY, 1, t - 2 - i, 5);
            drawCut(g, this.toX + (i - 1) * 16, this.toY, -1, t - 22 - i, 5);
        }

    }

    // bug: quick cuts that cross each other, with small sparks
    private void drawCrosses (Graphics2D g, int t)
    {

        int[] offsetsX = {-12, 12, 0};

        for (int i = 0; i < 3; i++)
        {

            int age = t - i * 12;
            int x = this.toX + offsetsX[i];
            drawCut(g, x, this.toY, 1, age, 3);
            drawCut(g, x, this.toY, -1, age - 3, 3);

            for (int spark = 0; spark < 4 && age >= 7 && age < 16; spark++)
            {
                double angle = Math.PI / 4 + spark * Math.PI / 2;
                Particles.draw(g, Particles.SPARKLE, (int) (x + Math.cos(angle) * age * 1.6), (int) (this.toY + Math.sin(angle) * age * 1.6), this.colors);
            }

        }

    }

    // steel: one heavy cut, then the metal shines
    private void drawShine (Graphics2D g, int t)
    {

        drawCut(g, this.toX, this.toY, this.isPlayer ? 1 : -1, t - 2, 9);

        int[] offsetsX = {-20, 18, -2, 24};
        int[] offsetsY = {-16, -22, 6, 14};

        for (int i = 0; i < offsetsX.length; i++)
        {

            int age = t - 12 - i * 5;
            if (age < 0 || age > 14) continue;

            // a star with 4 long rays, it grows and disappears again
            int x = this.toX + offsetsX[i];
            int y = this.toY + offsetsY[i];
            int ray = (int) (Math.sin(age / 14.0 * Math.PI) * 13);

            g.setColor(this.colors[0]);
            g.fillRect(x - ray - 1, y - 1, ray * 2 + 3, 3);
            g.fillRect(x - 1, y - ray - 1, 3, ray * 2 + 3);
            g.setColor(this.colors[2]);
            g.fillRect(x - ray, y, ray * 2 + 1, 1);
            g.fillRect(x, y - ray, 1, ray * 2 + 1);
            g.fillRect(x - ray / 4, y - ray / 4, ray / 4 * 2 + 1, ray / 4 * 2 + 1);

        }

    }

    // flying: gusts of wind blow over the target and carry feathers
    private void drawWind (Graphics2D g, int t)
    {

        int direction = this.isPlayer ? 1 : -1;

        for (int i = 0; i < 6; i++)
        {

            int age = t - i * 4;
            if (age < 0 || age > 22) continue;

            int startX = this.toX + direction * (age * 6 - 86);
            int y = this.toY - 26 + (i * 23 % 56);

            for (int k = 0; k < 44; k++)
            {
                int x = startX + direction * k;
                int height = y + (int) (Math.sin((k + i * 9) * 0.13) * 5);
                g.setColor(this.colors[k < 10 ? 0 : 1]);
                g.fillRect(x, height, 1, 3);
                g.setColor(this.colors[2]);
                g.fillRect(x, height + 1, 1, 1);
            }

        }

        for (int i = 0; i < 7; i++)
        {

            int age = t - i * 4;
            if (age < 0 || age > 24) continue;

            int x = this.toX + direction * (age * 4 - 50);
            int y = this.toY - 24 + (i * 19 % 50) + (int) (Math.sin(age * 0.35 + i) * 7);
            Particles.draw(g, Particles.FEATHER, x, y, this.colors);

        }

    }

    // stars pop up where the target is hit
    private void drawHits (Graphics2D g, int t)
    {

        int[] offsetsX = {-12, 13, 0};
        int[] offsetsY = {-10, 4, -4};
        boolean isPunch = this.type.equals("fighting");

        for (int i = 0; i < 3; i++)
        {

            int age = t - 6 - i * 10;
            if (age < 0 || age > 13) continue;

            int x = this.toX + offsetsX[i];
            int y = this.toY + offsetsY[i];

            Particles.drawRing(g, x, y, 4 + age * 1.6, 4 + age * 1.6, 2, this.colors[isPunch ? 0 : 1]);
            if (age < 9) Particles.draw(g, Particles.STAR, x, y, this.colors);

            for (int ray = 0; ray < 4; ray++)
            {
                double angle = Math.PI / 4 + ray * Math.PI / 2;
                g.setColor(this.colors[2]);
                g.fillRect((int) (x + Math.cos(angle) * (8 + age * 2)), (int) (y + Math.sin(angle) * (8 + age * 2)), 3, 3);
            }

        }

    }

    // rocks fall from above and jump off
    private void drawRocks (Graphics2D g, int t)
    {

        int ground = this.toY + 30;

        for (int i = 0; i < 9; i++)
        {

            int age = t - i * 3;
            if (age < 0 || age > 22) continue;

            int x = this.toX + (i * 37 % 61) - 30;
            int y = age < 12 ? between(-14, ground - (i % 3) * 5, age * age / 144.0) : ground - (i % 3) * 5 - (int) (Math.sin((age - 12) / 10.0 * Math.PI) * 9);
            if (age > 12) x += (i % 2 == 0 ? 1 : -1) * (age - 12);

            Particles.draw(g, i % 3 == 2 ? Particles.ROCK : Particles.BOULDER, x, y, this.colors);

        }

    }

    // the ground breaks open: a cloud of dust rolls over it and clods of earth fly up
    private void drawDust (Graphics2D g, int t)
    {

        int ground = this.toY + 32;

        // the cloud: round puffs that grow, move to the sides and become thin
        for (int i = 0; i < 12; i++)
        {

            int age = t - (i % 4) * 4;
            if (age < 0 || age > 26) continue;

            double part = age / 26.0;
            int side = i % 2 == 0 ? 1 : -1;
            int radius = 5 + i % 3 * 2 + (int) (part * 8);
            int x = this.toX + side * (int) (4 + i * 2 + part * 24);
            int y = ground - 4 - (i % 3) * 5 - (int) (part * 10);

            Color dust = this.colors[1 + i % 2];
            g.setColor(new Color(dust.getRed(), dust.getGreen(), dust.getBlue(), (int) (170 * (1 - part))));
            g.fillOval(x - radius, y - radius * 3 / 4, radius * 2, radius * 3 / 2);

        }

        for (int i = 0; i < 18; i++)
        {

            int age = t - (i % 6) * 4;
            if (age < 0 || age > 20) continue;

            double part = age / 20.0;
            int x = this.toX + (i * 29 % 71) - 35 + (int) (part * ((i * 13) % 21 - 10));
            int y = ground - (int) (Math.sin(part * Math.PI) * (26 + i * 7 % 30));
            Particles.draw(g, i % 3 == 0 ? Particles.CLOD : Particles.SMALL_CLOD, x, y, this.colors);

        }

    }

    private void drawLightning (Graphics2D g, int t)
    {

        // the sky becomes dark, then the lightning strikes 3 times
        g.setColor(new Color(16, 16, 48, 90));
        g.fillRect(0, 0, BattleScene.WIDTH, BattleScene.HEIGHT);

        int strike = t / 14;
        if (t % 14 < 9)
        {
            Particles.drawBolt(g, this.toX + (strike - 1) * 24, -4, this.toX, this.toY + 24, strike * 5 + t / 3, this.colors[0], this.colors[2]);
            Particles.drawBolt(g, this.toX - (strike - 1) * 30, -4, this.toX + 6, this.toY + 20, strike * 7 + t / 3 + 2, this.colors[1], this.colors[2]);
        }

        // sparks around the target
        for (int i = 0; i < 6; i++)
        {
            double angle = i * Math.PI / 3 + t / 3 * 0.9;
            Particles.draw(g, Particles.SPARKLE, (int) (this.toX + Math.cos(angle) * 30), (int) (this.toY + Math.sin(angle) * 24), this.colors);
        }

    }

    // rings of thoughts close in on the target
    private void drawRings (Graphics2D g, int t)
    {

        for (int i = 0; i < 4; i++)
        {

            int age = t - i * 6;
            if (age < 0 || age > 22) continue;

            double radius = 46 * (1 - age / 23.0) + 4;
            Particles.drawRing(g, this.toX, this.toY, radius, radius * 0.8, 3, this.colors[1]);
            Particles.drawRing(g, this.toX, this.toY, radius - 3, radius * 0.8 - 3, 1, this.colors[2]);

        }

    }

    // bubbles rise and burst
    private void drawBubbles (Graphics2D g, int t)
    {

        for (int i = 0; i < 12; i++)
        {

            int age = t - i * 2;
            if (age < 0 || age > 20) continue;

            int x = this.toX + (i * 41 % 67) - 33 + (int) (Math.sin(age * 0.5 + i) * 3);
            int y = this.toY + 28 - age * 2 - (i % 4) * 5;

            if (age < 17) Particles.draw(g, Particles.BUBBLE, x, y, this.colors);
            else Particles.drawRing(g, x, y, 5 + age - 17, 5 + age - 17, 1, this.colors[1]);

        }

    }

}
