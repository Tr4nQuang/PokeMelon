/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: A person on the map who is not the player. Trainers are people too, they can also see the player

 * Method Descriptions:
 * update: Lets the person look around or wander
 * walkHome: Lets a trainer go back to the old place after a battle
 * canSee: Checks if a trainer looks at the player, and nothing is in between
 * getText: Returns what the person says
 **/


package World;

import java.util.Random;


public class MapPerson extends Walker
{

    // -------------------- FIELDS -------------------- //


    private static final int SLOW_WALK_TIME = 24;  // people walk slower than the player
    private static final int SHORTEST_WAIT = 60;   // updates between two movements
    private static final int LONGEST_WAIT = 200;

    private static Random random = new Random();

    public final AreaMap.PersonData data;
    public final boolean isTrainer;
    public boolean isDefeated = false;  // has lost against the player
    public boolean isResting = false;   // has just fought => does not stop the player again before the player leaves the map

    private boolean isGoingHome = false;
    private int wait = SHORTEST_WAIT + random.nextInt(LONGEST_WAIT);


    // -------------------- CONSTRUCTORS -------------------- //


    public MapPerson (AreaMap.PersonData inputData, boolean inputIsTrainer)
    {
        super(inputData.sprite, inputData.x, inputData.y, Facing.fromName(inputData.facing));
        this.data = inputData;
        this.isTrainer = inputIsTrainer;
    }


    // -------------------- OPERATIONS -------------------- //


    public void update (WorldScreen world)
    {

        if (isMoving())
        {
            // back at home => look in the same direction as before
            if (updateStep() && this.isGoingHome && isAtHome())
            {
                setFacing(Facing.fromName(this.data.facing));
                this.isGoingHome = false;
            }

            return;
        }

        if (!isAtHome() && (this.isTrainer || !this.data.move.equals("wander")))
        {
            walkHome(world);
            return;
        }

        if (this.data.move.equals("stand") || --this.wait > 0) return;

        this.wait = SHORTEST_WAIT + random.nextInt(LONGEST_WAIT - SHORTEST_WAIT);
        setFacing(Facing.values()[random.nextInt(4)]);

        if (!this.data.move.equals("wander")) return;

        // only walk if the cell is free, and not too far away from home
        int nextX = this.x + this.facing.dx;
        int nextY = this.y + this.facing.dy;
        boolean isNearHome = Math.abs(nextX - this.data.x) <= this.data.range && Math.abs(nextY - this.data.y) <= this.data.range;

        if (isNearHome && !world.isBlocked(nextX, nextY) && world.getMap().getDoor(nextX, nextY) == null) startStep(SLOW_WALK_TIME);

    }

    private boolean isAtHome ()
    {
        return this.x == this.data.x && this.y == this.data.y;
    }

    // a trainer who walked to the player (or somebody who had to make room for the player) goes back after the battle, so that the way is free again
    private void walkHome (WorldScreen world)
    {

        setFacing(Facing.between(this.x, this.y, this.data.x, this.data.y));

        int nextX = this.x + this.facing.dx;
        int nextY = this.y + this.facing.dy;

        if (world.isBlocked(nextX, nextY)) return; // wait until the player goes away

        startStep(SLOW_WALK_TIME);
        this.isGoingHome = true;

    }

    public boolean canSee (WorldScreen world, int playerX, int playerY)
    {

        if (!this.isTrainer || this.isDefeated || this.isResting || isMoving()) return false;

        // look at one cell after the other
        for (int i = 1; i <= this.data.sight; i++)
        {
            int lookX = this.x + this.facing.dx * i;
            int lookY = this.y + this.facing.dy * i;

            if (lookX == playerX && lookY == playerY) return true;
            if (world.isBlocked(lookX, lookY)) return false;
        }

        return false;

    }

    public String[] getText ()
    {
        if (this.isDefeated && this.data.after != null) return this.data.after;
        return this.data.lines == null ? new String[0] : this.data.lines;
    }

}
