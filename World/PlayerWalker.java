/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: The player on the map. Reads the keys and decides where to walk

 * A short press only turns the player around. Holding the key makes the player walk. Holding RUN (Shift) or B makes the player run

 * Method Descriptions:
 * updateStep: Moves a little bit. The rest of the step is much faster as soon as the player lets go of the key or wants to go somewhere else
 * updateWalking: Reads the keys and starts a step, a jump, or a bump into a wall
 **/


package World;

import Screen.Button;
import Screen.Keys;


public class PlayerWalker extends Walker
{

    // -------------------- FIELDS -------------------- //


    private static final int TURN_TIME = 5; // updates that the key must be held before the player starts to walk

    private static final int STOP_SPEED = 4; // a step is finished this many times faster after the key was released
    private static final int REST_TIME = 12; // updates after a step in which the player can turn and walk without waiting

    private int restTime = REST_TIME;       // updates since the last step
    private int turnTime = 0;
    private Facing lastDirection = null;    // the direction key that was pressed last


    // -------------------- CONSTRUCTORS -------------------- //


    public PlayerWalker (int inputX, int inputY, Facing inputFacing)
    {
        super("player", inputX, inputY, inputFacing);
    }


    // -------------------- OPERATIONS -------------------- //


    // find the direction that the player is holding (null: none). If there are 2 keys, the newer one wins
    private Facing readDirection (Keys keys)
    {

        for (Facing facing : Facing.values()) if (keys.isPressed(facing.button)) this.lastDirection = facing;
        if (this.lastDirection != null && keys.isHeld(this.lastDirection.button)) return this.lastDirection;

        for (Facing facing : Facing.values())
        {
            if (keys.isHeld(facing.button))
            {
                this.lastDirection = facing;
                return facing;
            }
        }

        return null;

    }

    public boolean updateStep (Keys keys)
    {

        // people always stand on a whole cell, so the step has to be finished. But it must not feel like sliding on ice
        boolean isGoingOn = readDirection(keys) == this.facing;

        this.restTime = 0;
        return updateStep(isGoingOn || isJumping() ? 1 : STOP_SPEED);

    }

    // hasJustArrived: the player finished a step in this update => keep going without a break
    public void updateWalking (Keys keys, WorldScreen world, boolean hasJustArrived)
    {

        Facing direction = readDirection(keys);
        boolean isStillWalking = hasJustArrived || this.restTime < REST_TIME;
        this.restTime++;

        if (direction == null)
        {
            this.turnTime = 0;
            return;
        }

        // 1. turn around first
        if (direction != this.facing)
        {
            this.facing = direction;
            this.turnTime = isStillWalking ? 0 : TURN_TIME;
        }

        if (this.turnTime > 0)
        {
            this.turnTime--;
            return;
        }

        int nextX = this.x + direction.dx;
        int nextY = this.y + direction.dy;
        AreaMap map = world.getMap();

        // 2. leave the map
        if (!map.isInside(nextX, nextY))
        {
            AreaMap.Exit exit = map.getExit(this.x, this.y, direction);
            if (exit != null) world.getTravel().useExit(exit, direction);
            return;
        }

        // 3. jump over a ledge
        if (direction.name.equals(map.getJump(nextX, nextY)))
        {
            if (!world.isBlocked(nextX + direction.dx, nextY + direction.dy)) startJump();
            return;
        }

        // 4. a door that does not open (only talk about it once, not again and again while the key is held)
        AreaMap.Door door = map.getDoor(nextX, nextY);

        if (door != null && !world.getTravel().isOpen(door))
        {
            if (keys.isPressed(direction.button) || hasJustArrived) world.getTravel().showClosedDoor(door);
            return;
        }

        // 5. walk or run
        if (world.isBlocked(nextX, nextY)) return;
        startStep(keys.isHeld(Button.RUN) || keys.isHeld(Button.B) ? RUN_TIME : WALK_TIME);

    }

}
