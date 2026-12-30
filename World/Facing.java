/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: The four directions that somebody can look at or walk to

 * Method Descriptions:
 * fromName: Turns "down", "up", "left" or "right" into a Facing
 * opposite: Returns the other direction (UP for DOWN, ...)
 * between: Returns the direction from one cell to another one
 **/


package World;

import Screen.Button;


public enum Facing
{

    // the order is the same as the rows of the character pictures
    DOWN(0, 1, "down", "south", Button.DOWN),
    UP(0, -1, "up", "north", Button.UP),
    LEFT(-1, 0, "left", "west", Button.LEFT),
    RIGHT(1, 0, "right", "east", Button.RIGHT);


    public final int dx;        // how x changes after 1 step
    public final int dy;        // how y changes after 1 step
    public final String name;   // is used in the map files
    public final String side;   // the border of the map in this direction
    public final Button button; // the button to walk in this direction


    Facing (int inputDx, int inputDy, String inputName, String inputSide, Button inputButton)
    {
        this.dx = inputDx;
        this.dy = inputDy;
        this.name = inputName;
        this.side = inputSide;
        this.button = inputButton;
    }


    public static Facing fromName (String name)
    {
        for (Facing facing : values()) if (facing.name.equals(name)) return facing;
        return DOWN;
    }

    public Facing opposite ()
    {
        if (this == DOWN) return UP;
        if (this == UP) return DOWN;
        if (this == LEFT) return RIGHT;
        return LEFT;
    }

    public static Facing between (int fromX, int fromY, int toX, int toY)
    {
        if (Math.abs(toX - fromX) > Math.abs(toY - fromY)) return toX > fromX ? RIGHT : LEFT;
        return toY < fromY ? UP : DOWN;
    }

}
