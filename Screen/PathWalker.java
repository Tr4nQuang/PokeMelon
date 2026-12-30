/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Finds the way to a cell, so that GameTester can walk there on foot. Only for testing

 * Method Descriptions:
 * findNextStep: Returns the direction of the first step to the goal (null if there is no way)
 **/


package Screen;

import java.util.ArrayDeque;

import World.*;


public class PathWalker
{

    // search backwards from the goal, until the player is found
    public static Facing findNextStep (WorldScreen world, int goalX, int goalY)
    {

        AreaMap map = world.getMap();
        int playerX = world.getPlayer().getX();
        int playerY = world.getPlayer().getY();

        boolean[][] seen = new boolean[map.height][map.width];
        ArrayDeque<int[]> queue = new ArrayDeque<int[]>();
        seen[goalY][goalX] = true;
        queue.add(new int[] {goalX, goalY});

        while (!queue.isEmpty())
        {

            int[] cell = queue.remove();

            for (Facing facing : Facing.values())
            {
                // the player could come from this cell by walking in this direction
                int x = cell[0] - facing.dx;
                int y = cell[1] - facing.dy;

                if (x == playerX && y == playerY) return facing;
                if (!map.isInside(x, y) || seen[y][x] || world.isBlocked(x, y) || map.getDoor(x, y) != null) continue;

                seen[y][x] = true;
                queue.add(new int[] {x, y});
            }

        }

        return null;

    }

}
