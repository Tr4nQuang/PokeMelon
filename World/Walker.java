/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Somebody who can stand and walk on the map (the player and all people). Walking from one cell to the next one takes some updates, so it looks smooth

 * Method Descriptions:
 * startStep: Starts to walk 1 cell in the direction that the walker looks at
 * startJump: Starts to jump over a ledge (2 cells)
 * updateStep: Moves a little bit. Returns true in the update in which the walker arrives
 * getPixelX, getPixelY: Return the exact position on the map in pixels
 * isOn: Checks if the walker stands on a cell, or is on the way to it
 * draw: Draws the walker (with a shadow while jumping)
 **/


package World;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import Screen.Assets;


public class Walker
{

    // -------------------- FIELDS -------------------- //


    public static final int TILE = 16;         // size of a cell in pixels
    public static final int WALK_TIME = 16;    // updates for 1 step
    public static final int RUN_TIME = 8;
    private static final int JUMP_TIME = 28;
    private static final int JUMP_HEIGHT = 10; // in pixels

    protected int x;                 // the cell where the walker stands (while walking: the cell where it will arrive)
    protected int y;
    protected Facing facing = Facing.DOWN;
    protected CharacterArt art;

    private int fromX;               // the cell where the step started
    private int fromY;
    private int stepTime = 0;        // updates that the step takes (0: not walking)
    private int stepDone = 0;        // updates since the step started
    private boolean isJumping = false;
    private boolean isLeftFoot = false; // which foot is in front (it changes every step)


    // -------------------- CONSTRUCTORS -------------------- //


    public Walker (String sprite, int inputX, int inputY, Facing inputFacing)
    {
        this.art = CharacterArt.get(sprite);
        this.facing = inputFacing;
        placeAt(inputX, inputY);
    }


    // -------------------- WALKING -------------------- //


    public void placeAt (int inputX, int inputY)
    {
        this.x = this.fromX = inputX;
        this.y = this.fromY = inputY;
        this.stepTime = 0;
        this.isJumping = false;
    }

    private void start (int cells, int time)
    {
        this.fromX = this.x;
        this.fromY = this.y;
        this.x += this.facing.dx * cells;
        this.y += this.facing.dy * cells;
        this.stepTime = time;
        this.stepDone = 0;
        this.isLeftFoot = !this.isLeftFoot;
    }

    public void startStep (int time)
    {
        start(1, time);
    }

    public void startJump ()
    {
        start(2, JUMP_TIME);
        this.isJumping = true;
    }

    public boolean updateStep ()
    {
        return updateStep(1);
    }

    // speed: how many updates of the step are done at once
    protected boolean updateStep (int speed)
    {

        if (this.stepTime == 0) return false;

        this.stepDone += speed;
        if (this.stepDone < this.stepTime) return false;

        placeAt(this.x, this.y);
        return true;

    }


    // -------------------- GETTERS -------------------- //


    public int getX ()
    {
        return this.x;
    }

    public int getY ()
    {
        return this.y;
    }

    public int getFromY ()
    {
        return this.fromY;
    }

    public int getFromX ()
    {
        return this.fromX;
    }

    public Facing getFacing ()
    {
        return this.facing;
    }

    public void setFacing (Facing inputFacing)
    {
        this.facing = inputFacing;
    }

    public boolean isMoving ()
    {
        return this.stepTime > 0;
    }

    public boolean isJumping ()
    {
        return this.isJumping;
    }

    public boolean isOn (int cellX, int cellY)
    {
        return (this.x == cellX && this.y == cellY) || (this.fromX == cellX && this.fromY == cellY);
    }

    public int getPixelX ()
    {
        if (this.stepTime == 0) return this.x * TILE;
        return this.fromX * TILE + (this.x - this.fromX) * TILE * this.stepDone / this.stepTime;
    }

    public int getPixelY ()
    {
        if (this.stepTime == 0) return this.y * TILE;
        return this.fromY * TILE + (this.y - this.fromY) * TILE * this.stepDone / this.stepTime;
    }


    // -------------------- DRAWING -------------------- //


    // frame 0: stand | 1: step | 2: stand | 3: step with the other foot
    protected int getFrame ()
    {
        if (this.stepTime == 0) return 0;
        if (this.isJumping) return 1;
        if (this.stepDone * 2 >= this.stepTime) return this.isLeftFoot ? 2 : 0;
        return this.isLeftFoot ? 1 : 3;
    }

    // cameraX, cameraY: the pixel of the map in the top left corner of the screen
    public void draw (Graphics2D g, int cameraX, int cameraY)
    {

        int screenX = getPixelX() - cameraX;
        int screenY = getPixelY() - cameraY;
        int height = 0; // how high above the ground (only while jumping)

        if (this.isJumping)
        {
            double part = (double) this.stepDone / this.stepTime;
            height = (int) (4 * JUMP_HEIGHT * part * (1 - part)); // a curve: 0 at the start and the end, highest in the middle

            BufferedImage shadow = Assets.getImage("Assets/effects/shadow.png");
            if (shadow != null) g.drawImage(shadow, screenX, screenY + TILE - shadow.getHeight() + 1, null);
        }

        this.art.draw(g, screenX, screenY - height, this.facing.ordinal(), getFrame());

    }

}
