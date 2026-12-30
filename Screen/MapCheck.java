/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Checks every map file for mistakes, and prints them. Only for testing

 * Method Descriptions:
 * main: Checks all maps (or only the ones that are given)
 * check: Checks one map
 * checkCars: Checks the round trips of the cars
 * findReachable: Finds every cell that the player can walk to from the spawn
 **/


package Screen;

import java.io.File;
import java.util.*;

import com.google.gson.Gson;

import Map.GameMap;
import World.*;


public class MapCheck
{

    // -------------------- FIELDS -------------------- //


    private static final HashSet<String> ACTIONS = new HashSet<String>(Arrays.asList("heal", "nurse", "boxes", "bus", "gym", "professor"));

    private static int mistakes = 0;
    private static String current = "";


    // -------------------- MAIN -------------------- //


    public static void main (String[] args)
    {

        ArrayList<String> ids = new ArrayList<String>(Arrays.asList(args));

        if (ids.isEmpty())
        {
            for (String file : new File("Data_Base_files/maps").list()) if (file.endsWith(".json")) ids.add(file.replace(".json", ""));
        }

        Collections.sort(ids);
        for (String id : ids) check(id);
        System.out.println(ids.size() + " maps checked, " + mistakes + " mistakes");

    }

    private static void report (String text)
    {
        mistakes++;
        System.out.println(current + ": " + text);
    }


    // -------------------- CHECKS -------------------- //


    private static void check (String id)
    {

        current = id;
        AreaMap map = AreaMap.load(id);

        if (map == null)
        {
            report("cannot be read");
            return;
        }

        // sizes
        for (int y = 0; y < map.height; y++) if (map.ground[y].length() != map.width) report("ground row " + y + " has " + map.ground[y].length() + " letters, not " + map.width);
        if (map.overlay != null && map.overlay.length != map.height) report("overlay has " + map.overlay.length + " rows, not " + map.height);

        // names
        TreeSet<String> unknown = new TreeSet<String>();
        addUnknownTiles(map.getGroundNames(), unknown, true);
        addUnknownTiles(map.getOverlayNames(), unknown, false);
        for (AreaMap.PlacedObject object : map.objects) if (!ObjectArt.exists(object.name)) unknown.add("object " + object.name);
        for (AreaMap.PersonData person : map.people) addUnknownSprite(person, unknown);
        for (AreaMap.PersonData person : map.trainers) addUnknownSprite(person, unknown);
        if (!unknown.isEmpty()) report("no picture for: " + String.join(", ", unknown));

        checkCars(map);

        // area
        if (!map.indoor && new GameMap().getArea(map.area) == null) report("the area " + map.area + " is not in map_dataBase.json");
        if (!map.indoor && !AreaMap.getIdOfArea(map.area).equals(id)) report("the file name should be " + AreaMap.getIdOfArea(map.area));

        // reachable places
        if (map.isSolid(map.spawn.x, map.spawn.y)) report("the spawn is blocked");
        if (map.getDoor(map.spawn.x, map.spawn.y) != null) report("the spawn is on a door");

        // people are solid too, except those who walk away
        HashSet<Integer> blocked = new HashSet<Integer>();
        for (AreaMap.PersonData person : map.people) blocked.add(person.y * map.width + person.x);
        for (AreaMap.PersonData person : map.trainers) blocked.add(person.y * map.width + person.x);
        for (AreaMap.GroundItem item : map.items) blocked.add(item.y * map.width + item.x);

        boolean[][] reachable = findReachable(map, blocked);

        for (AreaMap.Door door : map.doors)
        {
            if (!reachable[door.y][door.x]) report("the door (" + door.x + ", " + door.y + ") cannot be reached");
            if (door.map == null || door.map.equals(AreaMap.BACK)) continue;

            AreaMap room = AreaMap.load(door.map);
            if (room == null) report("the room " + door.map + " does not exist yet");
            else if (door.point != null && !room.points.containsKey(door.point)) report("the room " + door.map + " has no point " + door.point);
            if (!map.indoor && map.isSolid(door.x, door.y + 1)) report("the cell below the door (" + door.x + ", " + door.y + ") is blocked");
        }

        for (AreaMap.Exit exit : map.exits) checkExit(map, exit, reachable);

        HashSet<String> names = new HashSet<String>();
        for (AreaMap.PersonData person : map.people) checkPerson(map, person, reachable, names);
        for (AreaMap.PersonData person : map.trainers) checkPerson(map, person, reachable, names);

        for (AreaMap.GroundItem item : map.items)
        {
            if (!names.add(item.id)) report("the id " + item.id + " is used twice");
            if (item.item < 1 || item.item > 15) report("item " + item.id + " has a wrong number");
            if (map.isSolid(item.x, item.y)) report("item " + item.id + " is inside of something");
            if (!isNextTo(reachable, item.x, item.y)) report("item " + item.id + " cannot be reached");
        }

        for (AreaMap.PlacedObject object : map.objects)
        {
            if (object.action != null && !ACTIONS.contains(object.action)) report("unknown action " + object.action);
            if (object.lines == null && object.action == null) continue;

            ObjectArt art = ObjectArt.get(object.name);
            boolean isReachable = false;
            for (int row = 0; row < art.getRows(); row++)
            {
                for (int col = 0; col < art.getCols(); col++) isReachable |= isNextTo(reachable, object.x + col, object.y - row);
            }
            if (!isReachable) report(object.name + " (" + object.x + ", " + object.y + ") cannot be read");
        }

    }

    // cars need a free road, and different round trips must not cross each other (otherwise, the cars could wait for each other forever)
    private static void checkCars (AreaMap map)
    {

        HashMap<Integer, String> routeOnCell = new HashMap<Integer, String>();

        for (AreaMap.CarData car : map.cars)
        {

            for (String name : new String[] {car.name, car.name + "_up", car.name + "_down"}) if (!ObjectArt.exists(name)) report("no picture for: object " + name);

            for (int i = 0; i < car.route.length; i++)
            {
                AreaMap.Spot next = car.route[(i + 1) % car.route.length];
                if ((car.route[i].x == next.x) == (car.route[i].y == next.y)) report(car.name + " cannot drive straight to (" + next.x + ", " + next.y + ")");
            }

            String route = new Gson().toJson(car.route);
            boolean isStartOnRoute = false;

            for (int[] cell : MapCar.getCells(car))
            {
                int x = cell[0];
                int y = cell[1];
                if (x == car.x && y == car.y) isStartOnRoute = true;
                if (!map.isInside(x, y)) continue;

                String other = routeOnCell.put(y * map.width + x, route);
                if (other != null && !other.equals(route)) report("two round trips cross at (" + x + ", " + y + ")");
                if (map.isSolid(x, y) || map.getDoor(x, y) != null) report(car.name + " cannot drive over (" + x + ", " + y + ")");
                for (AreaMap.PersonData person : map.people) if (person.x == x && person.y == y) report(person.id + " stands in the way of " + car.name);
                for (AreaMap.PersonData person : map.trainers) if (person.x == x && person.y == y) report(person.id + " stands in the way of " + car.name);
                for (AreaMap.GroundItem item : map.items) if (item.x == x && item.y == y) report(item.id + " lies in the way of " + car.name);
            }

            if (!isStartOnRoute) report(car.name + " does not start on its round trip");

        }

    }

    private static void addUnknownTiles (String[][] names, TreeSet<String> unknown, boolean isGround)
    {
        for (String[] row : names)
        {
            for (String name : row)
            {
                if (name == null && isGround) unknown.add("an empty ground cell");
                if (name != null && TerrainArt.get(name) == null) unknown.add("tile " + name);
            }
        }
    }

    private static void addUnknownSprite (AreaMap.PersonData person, TreeSet<String> unknown)
    {
        if (!new File("Assets/characters/" + person.sprite + ".png").exists()) unknown.add("person " + person.sprite);
    }

    private static void checkPerson (AreaMap map, AreaMap.PersonData person, boolean[][] reachable, HashSet<String> names)
    {
        if (person.id == null || !names.add(person.id)) report("the id " + person.id + " is missing or used twice");
        if (map.isSolid(person.x, person.y)) report(person.id + " stands inside of something");
        if (!isNextTo(reachable, person.x, person.y) && !map.indoor) report(person.id + " cannot be reached");
        if ((person.lines == null || person.lines.length == 0) && person.action == null) report(person.id + " says nothing");
        if (person.action != null && !ACTIONS.contains(person.action)) report("unknown action " + person.action);
    }

    private static void checkExit (AreaMap map, AreaMap.Exit exit, boolean[][] reachable)
    {

        for (int place = exit.from; place <= exit.to; place++)
        {
            int x = exit.side.equals("west") ? 0 : exit.side.equals("east") ? map.width - 1 : place;
            int y = exit.side.equals("north") ? 0 : exit.side.equals("south") ? map.height - 1 : place;
            if (!map.isInside(x, y) || !reachable[y][x]) report("the " + exit.side + " exit cell (" + x + ", " + y + ") cannot be reached");
        }

        AreaMap other = AreaMap.load(exit.map);

        if (other == null)
        {
            report("the map " + exit.map + " does not exist yet");
            return;
        }

        String[] sides = {"north", "south", "west", "east"};
        String[] opposite = {"south", "north", "east", "west"};
        AreaMap.Exit back = other.findExitTo(map.id, opposite[Arrays.asList(sides).indexOf(exit.side)]);

        if (back == null) report("the map " + exit.map + " has no exit back");
        else if (back.to - back.from != exit.to - exit.from) report("the openings to " + exit.map + " do not have the same size");

    }

    private static boolean isNextTo (boolean[][] reachable, int x, int y)
    {
        for (Facing facing : Facing.values())
        {
            int nextX = x + facing.dx;
            int nextY = y + facing.dy;
            if (nextX >= 0 && nextY >= 0 && nextY < reachable.length && nextX < reachable[0].length && reachable[nextY][nextX]) return true;
        }
        return false;
    }

    // spread out from the spawn to every neighbour that is free, until there is no new cell anymore
    private static boolean[][] findReachable (AreaMap map, HashSet<Integer> blocked)
    {

        boolean[][] reachable = new boolean[map.height][map.width];
        ArrayDeque<int[]> queue = new ArrayDeque<int[]>();

        reachable[map.spawn.y][map.spawn.x] = true;
        queue.add(new int[] {map.spawn.x, map.spawn.y});

        while (!queue.isEmpty())
        {
            int[] cell = queue.remove();
            if (map.getDoor(cell[0], cell[1]) != null) continue; // a door leads away

            for (Facing facing : Facing.values())
            {
                int x = cell[0] + facing.dx;
                int y = cell[1] + facing.dy;

                // jump over a ledge
                if (facing.name.equals(map.getJump(x, y)))
                {
                    x += facing.dx;
                    y += facing.dy;
                }

                if (map.isSolid(x, y) || reachable[y][x] || blocked.contains(y * map.width + x)) continue;
                reachable[y][x] = true;
                queue.add(new int[] {x, y});
            }
        }

        return reachable;

    }

}
