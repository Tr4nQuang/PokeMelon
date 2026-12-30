/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: A person on the map who is not the player. Trainers are people too, they can also see the player

 * Method Descriptions:
 * update: Lets the person look around or wander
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
    public boolean isDefeated = false;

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
            updateStep();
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

    public boolean canSee (WorldScreen world, int playerX, int playerY)
    {

        if (!this.isTrainer || this.isDefeated || isMoving()) return false;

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
