/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: A car that drives around on the roads of a map. It always drives the same round trip, which is written in the map file

 * A car never pushes anybody: it only drives into a cell that is free, and it waits while somebody is standing in front of it

 * Method Descriptions:
 * update: Drives 1 pixel, or waits
 * moveToFreePlace: Moves the car forward until nobody is in the way (when the map opens)
 * isOn: Checks if the car covers a part of a cell
 * getCells: Returns all cells of the round trip in the right order
 * getBottom: Returns the lowest line of the car (things that are lower on the map are drawn over it)
 * draw: Draws the car. The picture depends on the direction
 **/


package World;

import java.awt.Graphics2D;
import java.util.ArrayList;


public class MapCar
{

    // -------------------- FIELDS -------------------- //


    private static final int TILE = Walker.TILE;
    private static final int HALF_LENGTH = TILE;    // a car is 2 cells long
    private static final int GAP = TILE;            // free pixels between a waiting car and the one who is in the way
    private static final int REACTION_TIME = 20;    // updates until a waiting car drives on

    private final AreaMap.CarData data;
    private final ArrayList<int[]> cells;           // {x, y} of every cell of the round trip
    private int distance;                           // pixels from the first cell of the round trip to the middle of the car
    private int wait = 0;


    // -------------------- CONSTRUCTORS -------------------- //


    public MapCar (AreaMap.CarData inputData)
    {
        this.data = inputData;
        this.cells = getCells(inputData);

        for (int i = 0; i < this.cells.size(); i++)
        {
            if (this.cells.get(i)[0] == inputData.x && this.cells.get(i)[1] == inputData.y) this.distance = i * TILE + TILE / 2;
        }
    }


    // -------------------- OPERATIONS -------------------- //


    // the map file only has the corners of the round trip. After the last corner, the car drives back to the first one
    public static ArrayList<int[]> getCells (AreaMap.CarData data)
    {

        ArrayList<int[]> cells = new ArrayList<int[]>();

        for (int i = 0; i < data.route.length; i++)
        {

            AreaMap.Spot corner = data.route[i];
            AreaMap.Spot next = data.route[(i + 1) % data.route.length];
            int stepX = Integer.signum(next.x - corner.x);
            int stepY = stepX != 0 ? 0 : Integer.signum(next.y - corner.y);
            int steps = Math.abs(stepX != 0 ? next.x - corner.x : next.y - corner.y);

            for (int step = 0; step < steps; step++) cells.add(new int[] {corner.x + stepX * step, corner.y + stepY * step});

        }

        return cells;

    }

    public void update (WorldScreen world)
    {

        if (!isWayFree(world, HALF_LENGTH))
        {
            this.wait = REACTION_TIME;
            return;
        }

        if (this.wait > 0) this.wait--;
        else this.distance = (this.distance + 1) % (this.cells.size() * TILE);

    }

    public void moveToFreePlace (WorldScreen world)
    {
        for (int i = 0; i < this.cells.size() && !isWayFree(world, -HALF_LENGTH); i++) this.distance = (this.distance + TILE) % (this.cells.size() * TILE);
    }

    // look at the cells from a place in the car (counted from its middle) until the gap in front of it
    private boolean isWayFree (WorldScreen world, int from)
    {

        for (int i = getCellNumber(from); i <= getCellNumber(HALF_LENGTH + GAP); i++)
        {
            int[] cell = getCell(i);
            if (world.isBlockedForCar(this, cell[0], cell[1])) return false;
        }

        return true;

    }

    public boolean isOn (int cellX, int cellY)
    {

        for (int i = getCellNumber(-HALF_LENGTH); i <= getCellNumber(HALF_LENGTH - 1); i++)
        {
            int[] cell = getCell(i);
            if (cell[0] == cellX && cell[1] == cellY) return true;
        }

        return false;

    }


    // -------------------- PLACE -------------------- //


    // the number of the cell that lies some pixels in front of (or behind) the middle of the car
    private int getCellNumber (int pixels)
    {
        return Math.floorDiv(this.distance + pixels + TILE / 2, TILE);
    }

    private int[] getCell (int number)
    {
        return this.cells.get(Math.floorMod(number, this.cells.size()));
    }

    // the point {x, y} on the round trip that lies some pixels in front of (or behind) the middle of the car
    private int[] getPoint (int pixels)
    {
        int place = this.distance + pixels;
        int[] from = getCell(Math.floorDiv(place, TILE));
        int[] to = getCell(Math.floorDiv(place, TILE) + 1);
        int part = Math.floorMod(place, TILE);
        return new int[] {from[0] * TILE + TILE / 2 + (to[0] - from[0]) * part, from[1] * TILE + TILE / 2 + (to[1] - from[1]) * part};
    }

    // the direction from the back wheels to the front wheels
    private Facing getFacing ()
    {
        int[] back = getPoint(-TILE / 2);
        int[] front = getPoint(TILE / 2);
        return Facing.between(back[0], back[1], front[0], front[1]);
    }

    // the middle between the front wheels and the back wheels, so the car drives smoothly around a corner
    private int[] getMiddle ()
    {
        int[] back = getPoint(-TILE / 2);
        int[] front = getPoint(TILE / 2);
        return new int[] {Math.floorDiv(back[0] + front[0], 2), Math.floorDiv(back[1] + front[1], 2)};
    }

    public int getBottom ()
    {
        return getMiddle()[1] + (getFacing().dx != 0 ? TILE / 2 : HALF_LENGTH);
    }


    // -------------------- DRAWING -------------------- //


    // cameraX, cameraY: the pixel of the map in the top left corner of the screen
    public void draw (Graphics2D g, int cameraX, int cameraY, long timeMs)
    {

        int[] middle = getMiddle();
        int x = middle[0] - cameraX;
        int y = middle[1] - cameraY;
        Facing facing = getFacing();

        if (facing == Facing.UP || facing == Facing.DOWN)
        {
            ObjectArt.get(this.data.name + "_" + facing.name).draw(g, x - TILE / 2, y - HALF_LENGTH, timeMs);
            return;
        }

        // the picture looks to the left. To the right, it is drawn like in a mirror
        Graphics2D side = (Graphics2D) g.create();
        side.translate(x, y);
        if (facing == Facing.RIGHT) side.scale(-1, 1);
        ObjectArt.get(this.data.name).draw(side, -HALF_LENGTH, -TILE / 2, timeMs);
        side.dispose();

    }

}
