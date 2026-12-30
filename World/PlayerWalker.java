/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: The player on the map. Reads the keys and decides where to walk

 * Other people always walk from cell to cell. The player can stop, turn around or turn a corner at any pixel, always with the same speed,
 * because every sudden change of the speed looks like lag. For doors, tall grass and trainers, the player stands on the nearest cell

 * A short press only turns the player around. Holding the key makes the player walk. Holding RUN (Shift) or B makes the player run

 * Method Descriptions:
 * updateWalking: Reads the keys and moves the player a little bit. Returns true if the player has arrived on a new cell
 * walk: Moves in a direction, if the way is free
 * findLane: Decides in which row or column of cells the player walks
 * moveSideways: Moves to the middle of the row or column, so that the player fits through doors and between trees
 * settle: Moves a little bit towards the nearest cell (while a trainer is coming)
 * updateJump: Moves a little bit while jumping. Returns true in the update in which the player lands
 * stand: Stops the walking animation
 * getLastDistance: Returns how many pixels the player walked in this update
 * isOn: Checks if the player covers a part of a cell
 **/


package World;

import Screen.Button;
import Screen.Keys;


public class PlayerWalker extends Walker
{

    // -------------------- FIELDS -------------------- //


    private static final int TURN_TIME = 5;  // updates that the key must be held before the player starts to walk
    private static final int REST_TIME = 12; // updates after walking in which the player can turn and walk without waiting
    private static final int WALK_SPEED = 1; // pixels in 1 update
    private static final int RUN_SPEED = 2;
    private static final int FOOT_LENGTH = TILE / 2; // pixels until the next picture of the walking animation

    // the top left corner of the player on the map. The fields x and y of the Walker are always the nearest cell
    private int pixelX;
    private int pixelY;

    private int arrivedX;                   // the last cell where the player has arrived
    private int arrivedY;

    private boolean isWalking = false;      // has moved in this update
    private int walkedPixels = 0;           // for the walking animation
    private int lastDistance = 0;           // pixels that the player walked in this update
    private int restTime = REST_TIME;       // updates since the player walked
    private int turnTime = 0;
    private Facing lastDirection = null;    // the direction key that was pressed last


    // -------------------- CONSTRUCTORS -------------------- //


    public PlayerWalker (int inputX, int inputY, Facing inputFacing)
    {
        super("player", inputX, inputY, inputFacing);
    }


    // -------------------- OPERATIONS -------------------- //


    @Override
    public void placeAt (int inputX, int inputY)
    {
        super.placeAt(inputX, inputY);
        this.pixelX = inputX * TILE;
        this.pixelY = inputY * TILE;
        this.arrivedX = inputX;
        this.arrivedY = inputY;
    }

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

    public boolean updateWalking (Keys keys, WorldScreen world)
    {

        Facing direction = readDirection(keys);
        boolean isStillWalking = this.restTime < REST_TIME;
        boolean hasJustWalked = this.restTime == 0;
        this.restTime++;

        if (direction == null)
        {
            this.turnTime = 0;
            return false;
        }

        // turn around first
        if (direction != this.facing)
        {
            this.facing = direction;
            this.turnTime = isStillWalking ? 0 : TURN_TIME;
        }

        if (this.turnTime > 0)
        {
            this.turnTime--;
            return false;
        }

        boolean isRunning = keys.isHeld(Button.RUN) || keys.isHeld(Button.B);
        return walk(direction, isRunning ? RUN_SPEED : WALK_SPEED, keys.isPressed(direction.button) || hasJustWalked, world);

    }

    // isNewTry: the player has just come here, or has just pressed the key (a closed door only talks once while the key is held)
    private boolean walk (Facing direction, int speed, boolean isNewTry, WorldScreen world)
    {

        boolean isVertical = direction.dx == 0;
        AreaMap map = world.getMap();

        // 1. the next cell in this direction
        int lane = findLane(direction, world);
        int nextX = isVertical ? lane : getNextCell(this.pixelX, direction.dx);
        int nextY = isVertical ? getNextCell(this.pixelY, direction.dy) : lane;

        // 2. leave the map
        if (!map.isInside(nextX, nextY))
        {
            AreaMap.Exit exit = map.getExit(this.x, this.y, direction);
            if (exit != null) world.getTravel().useExit(exit, direction);
            return false;
        }

        // 3. jump over a ledge
        if (direction.name.equals(map.getJump(nextX, nextY)))
        {
            if (!world.isBlockedForPlayer(nextX + direction.dx, nextY + direction.dy)) startJump(nextX + direction.dx, nextY + direction.dy);
            return false;
        }

        // 4. a door that does not open
        AreaMap.Door door = map.getDoor(nextX, nextY);

        if (door != null && !world.getTravel().isOpen(door))
        {
            if (isNewTry) world.getTravel().showClosedDoor(door);
            return false;
        }

        if (world.isBlockedForPlayer(nextX, nextY)) return false;

        // 5. walk or run, but never farther than the next cell
        int distance = Math.min(speed, Math.abs(isVertical ? nextY * TILE - this.pixelY : nextX * TILE - this.pixelX));
        this.pixelX += direction.dx * distance;
        this.pixelY += direction.dy * distance;
        moveSideways(isVertical, lane, speed);

        this.isWalking = true;
        this.walkedPixels += distance;
        this.lastDistance = distance;
        this.restTime = 0;
        updateCell();

        // 6. has the player arrived on a new cell?
        boolean isInside = isVertical ? this.pixelY == nextY * TILE : this.pixelX == nextX * TILE;
        if (!isInside || (this.arrivedX == nextX && this.arrivedY == nextY)) return false;

        this.arrivedX = nextX;
        this.arrivedY = nextY;
        return true;

    }

    // the next cell after a pixel. If the player stands between 2 cells, it is the one of them that lies in this direction
    private static int getNextCell (int pixel, int step)
    {
        return step > 0 ? Math.floorDiv(pixel, TILE) + 1 : Math.floorDiv(pixel - 1, TILE);
    }

    // the player can stand between 2 rows (or columns) of cells. Take the nearer one, or the other one if only that way is free
    private int findLane (Facing direction, WorldScreen world)
    {

        boolean isVertical = direction.dx == 0;
        int side = isVertical ? this.pixelX : this.pixelY;
        int nearest = isVertical ? this.x : this.y;
        int first = Math.floorDiv(side, TILE);

        if (side == first * TILE) return first;

        int other = nearest == first ? first + 1 : first;
        int next = isVertical ? getNextCell(this.pixelY, direction.dy) : getNextCell(this.pixelX, direction.dx);

        boolean isNearestFree = isVertical ? !world.isBlockedForPlayer(nearest, next) : !world.isBlockedForPlayer(next, nearest);
        boolean isOtherFree = isVertical ? !world.isBlockedForPlayer(other, next) : !world.isBlockedForPlayer(next, other);
        return !isNearestFree && isOtherFree ? other : nearest;

    }

    private void moveSideways (boolean isVertical, int lane, int speed)
    {
        if (isVertical) this.pixelX = moveTo(this.pixelX, lane * TILE, speed);
        else this.pixelY = moveTo(this.pixelY, lane * TILE, speed);
    }

    private static int moveTo (int pixel, int goal, int speed)
    {
        return pixel < goal ? Math.min(goal, pixel + speed) : Math.max(goal, pixel - speed);
    }

    // the nearest cell is the one where the middle of the player is
    private void updateCell ()
    {
        this.x = Math.floorDiv(this.pixelX + TILE / 2, TILE);
        this.y = Math.floorDiv(this.pixelY + TILE / 2, TILE);
    }

    public void settle ()
    {
        this.pixelX = moveTo(this.pixelX, this.x * TILE, WALK_SPEED);
        this.pixelY = moveTo(this.pixelY, this.y * TILE, WALK_SPEED);
    }

    public void stand ()
    {
        this.isWalking = false;
        this.lastDistance = 0;
        if (this.restTime > 0) this.walkedPixels = (this.walkedPixels + TILE - 1) / TILE * TILE; // start with the other foot next time
    }


    // -------------------- JUMPING -------------------- //


    private void startJump (int goalX, int goalY)
    {
        startJump();
        this.x = goalX;
        this.y = goalY;
    }

    public boolean updateJump ()
    {
        return updateStep();
    }


    // -------------------- GETTERS -------------------- //


    public int getLastDistance ()
    {
        return this.lastDistance;
    }

    @Override
    public boolean isMoving ()
    {
        return this.isWalking || isJumping();
    }

    @Override
    public boolean isOn (int cellX, int cellY)
    {
        if (isJumping()) return this.x == cellX && this.y == cellY;
        return Math.abs(cellX * TILE - this.pixelX) < TILE && Math.abs(cellY * TILE - this.pixelY) < TILE;
    }

    @Override
    public int getPixelX ()
    {
        return this.pixelX + (int) ((this.x * TILE - this.pixelX) * getJumpPart());
    }

    @Override
    public int getPixelY ()
    {
        return this.pixelY + (int) ((this.y * TILE - this.pixelY) * getJumpPart());
    }

    // frame 0: stand | 1: step | 2: stand | 3: step with the other foot
    @Override
    protected int getFrame ()
    {
        if (isJumping()) return super.getFrame();
        return this.isWalking ? (this.walkedPixels / FOOT_LENGTH + 1) % 4 : 0;
    }

}
