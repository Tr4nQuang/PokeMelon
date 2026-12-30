/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: One walkable map (an area or a room), read from a JSON file in Data_Base_files/maps. The names of the fields are the same as in the file

 * Method Descriptions:
 * load: Reads a map by its id, for example "kiwi_village". Returns null if there is no such file
 * createEmpty: Creates a simple field of grass (used when a map file is missing)
 * exists: Checks if there is a map with this id
 * getIdOfArea: Turns the name of an area ("🏡 Kiwi Village") into the id of its map ("kiwi_village")
 * getGroundNames, getOverlayNames: Return the tile names for the TerrainPainter
 * isInside: Checks if a cell is on the map
 * isSolid: Checks if a cell blocks the way (people are checked by the WorldScreen)
 * isEncounter: Checks if a wild Pokémon can appear on a cell
 * getJump: Returns the direction in which a ledge can be jumped over (null if the cell is not a ledge)
 * getDoor: Returns the door on a cell (null if there is none)
 * getExit: Returns the exit on a cell when leaving the map in a direction (null if there is none)
 * findExitTo: Returns the exit of this map that leads to another map
 * getObjectAt: Returns the object that covers a cell with its solid part, or an object with a text that can be walked over (null if there is none)
 **/


package World;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import Engine.GameFiles;

import Screen.PixelFont;


public class AreaMap
{

    // -------------------- JSON DATA -------------------- //


    // a place on the map
    public static class Spot
    {
        public int x;
        public int y;
        public String facing = "down";
    }

    // a tree, a house, a sign, ... (x, y is the bottom left cell)
    public static class PlacedObject
    {
        public String name;
        public int x;
        public int y;
        public String[] lines;  // what it says when the player presses A (null: nothing)
        public String action;   // what it does when the player presses A (null: nothing)
    }

    // an opening at the border of the map
    public static class Exit
    {
        public String side;     // "north", "south", "west" or "east"
        public int from;        // first cell of the opening
        public int to;          // last cell of the opening
        public String map;      // id of the map on the other side
    }

    public static class Door
    {
        public int x;
        public int y;
        public String map;      // id of the room, or "back" (go back out of the door that the player came in by)
        public String point;    // name of the place where the player arrives (null: the spawn of the room)
        public String[] lines;  // a door that does not open, but shows a text
    }

    public static class PersonData
    {
        public String id;
        public String name;
        public String sprite;
        public int x;
        public int y;
        public String facing = "down";
        public String move = "stand";  // "stand", "look" or "wander"
        public int range = 2;          // how far a wandering person goes
        public int sight = 4;          // how far a trainer can see
        public String[] lines;
        public String[] after;         // trainers: what they say after losing
        public String action;
    }

    // a car that drives around (it starts at x, y, which must be a cell of its round trip)
    public static class CarData
    {
        public String name;            // name of the picture that looks to the left. There is also one with "_up" and one with "_down"
        public int x;
        public int y;
        public Spot[] route;           // the corners of the round trip. They can be outside of the map: then the car drives away and comes back
    }

    // an item that lies on the ground
    public static class GroundItem
    {
        public String id;
        public int x;
        public int y;
        public int item;
        public int amount = 1;
    }


    // -------------------- FIELDS -------------------- //


    private static final String FOLDER = "Data_Base_files/maps/";
    public static final String BACK = "back"; // the "map" of a door that leads back outside

    // read from the file
    public String area;
    public String title;
    public boolean indoor;
    public boolean dark;
    public String weather;
    public int encounterRate = 12;
    public HashMap<String, String> legend;
    public String[] ground;
    public HashMap<String, String> overlayLegend;
    public String[] overlay;
    public PlacedObject[] objects;
    public Exit[] exits;
    public Door[] doors;
    public Spot spawn;
    public HashMap<String, Spot> points;
    public PersonData[] people;
    public PersonData[] trainers;
    public CarData[] cars;
    public GroundItem[] items;

    // calculated after reading ("transient" tells Gson to ignore them)
    public transient String id;
    public transient int width;
    public transient int height;
    public transient TerrainPainter terrain;
    private transient int[][] objectOnCell;  // number of the object that blocks each cell (-1: none)


    // -------------------- LOADING -------------------- //


    public static boolean exists (String id)
    {
        return GameFiles.getGameFile(FOLDER + id + ".json").exists();
    }

    public static AreaMap load (String id)
    {

        if (!exists(id)) return null;

        try (Reader reader = new InputStreamReader(new FileInputStream(GameFiles.getGameFile(FOLDER + id + ".json")), StandardCharsets.UTF_8))
        {
            AreaMap map = new Gson().fromJson(reader, AreaMap.class);
            map.id = id;
            map.prepare();
            return map;
        }

        catch (IOException | JsonParseException e)
        {
            System.out.println("The map " + id + " cannot be read! " + e.getMessage());
            return null;
        }

    }

    // "🏡 Kiwi Village" => "kiwi_village"
    public static String getIdOfArea (String areaName)
    {
        return PixelFont.clean(areaName).trim().toLowerCase().replace(' ', '_');
    }

    // a simple field of grass (is only used when a map file is missing, so that the game does not stop)
    public static AreaMap createEmpty (int width, int height)
    {
        AreaMap map = new AreaMap();
        map.id = "empty";
        map.legend = new HashMap<String, String>();
        map.legend.put(".", "grass");
        map.ground = new String[height];
        java.util.Arrays.fill(map.ground, ".".repeat(width));
        map.prepare();
        return map;
    }

    // calculate everything that is not written in the file
    private void prepare ()
    {

        // empty lists instead of null, so that the rest of the code does not need to check
        if (this.objects == null) this.objects = new PlacedObject[0];
        if (this.exits == null) this.exits = new Exit[0];
        if (this.doors == null) this.doors = new Door[0];
        if (this.people == null) this.people = new PersonData[0];
        if (this.trainers == null) this.trainers = new PersonData[0];
        if (this.cars == null) this.cars = new CarData[0];
        if (this.items == null) this.items = new GroundItem[0];
        if (this.points == null) this.points = new HashMap<String, Spot>();
        if (this.title == null) this.title = this.id;

        this.height = this.ground.length;
        this.width = this.ground[0].length();

        this.terrain = new TerrainPainter(getGroundNames(), getOverlayNames());

        // remember which object blocks each cell
        this.objectOnCell = new int[this.height][this.width];
        for (int[] row : this.objectOnCell) java.util.Arrays.fill(row, -1);

        for (int i = 0; i < this.objects.length; i++)
        {

            ObjectArt art = ObjectArt.get(this.objects[i].name);
            int top = this.objects[i].y - art.getRows() + 1;

            for (int row = 0; row < art.getRows(); row++)
            {
                for (int col = 0; col < art.getCols(); col++)
                {
                    int x = this.objects[i].x + col;
                    int y = top + row;
                    if (isInside(x, y) && art.isSolid(col, row)) this.objectOnCell[y][x] = i;
                }
            }

        }

        if (this.spawn == null)
        {
            this.spawn = new Spot();
            this.spawn.x = this.width / 2;
            this.spawn.y = this.height / 2;
        }

    }

    // translate the letters of the map into tile names (null: no tile)
    private String[][] translate (String[] rows, HashMap<String, String> names)
    {

        String[][] result = new String[this.height][this.width];
        if (rows == null || names == null) return result;

        for (int y = 0; y < this.height && y < rows.length; y++)
        {
            for (int x = 0; x < this.width && x < rows[y].length(); x++)
            {
                char letter = rows[y].charAt(x);
                if (letter != ' ') result[y][x] = names.getOrDefault(String.valueOf(letter), "unknown_" + letter);
            }
        }

        return result;

    }


    // -------------------- GETTERS -------------------- //


    public String[][] getGroundNames ()
    {
        return translate(this.ground, this.legend);
    }

    public String[][] getOverlayNames ()
    {
        return translate(this.overlay, this.overlayLegend);
    }

    public boolean isInside (int x, int y)
    {
        return x >= 0 && y >= 0 && x < this.width && y < this.height;
    }

    public boolean isSolid (int x, int y)
    {
        if (!isInside(x, y)) return true;
        return this.objectOnCell[y][x] >= 0 || this.terrain.isSolid(x, y);
    }

    public boolean isEncounter (int x, int y)
    {
        return isInside(x, y) && this.terrain.isEncounter(x, y);
    }

    public String getJump (int x, int y)
    {
        if (!isInside(x, y) || this.objectOnCell[y][x] >= 0) return null;
        return this.terrain.getJump(x, y);
    }

    public Door getDoor (int x, int y)
    {
        for (Door door : this.doors) if (door.x == x && door.y == y) return door;
        return null;
    }

    public Exit getExit (int x, int y, Facing direction)
    {

        for (Exit exit : this.exits)
        {
            if (!exit.side.equals(direction.side)) continue;
            int place = direction.dx == 0 ? x : y; // north & south openings are measured in columns, west & east in rows
            if (place >= exit.from && place <= exit.to) return exit;
        }

        return null;

    }

    public Exit findExitTo (String mapId, String side)
    {
        for (Exit exit : this.exits) if (exit.map.equals(mapId) && exit.side.equals(side)) return exit;
        for (Exit exit : this.exits) if (exit.map.equals(mapId)) return exit;
        return null;
    }

    public PlacedObject getObjectAt (int x, int y)
    {
        if (!isInside(x, y)) return null;
        if (this.objectOnCell[y][x] >= 0) return this.objects[this.objectOnCell[y][x]];

        // objects that do not block the way (for example, a rug or a wide picture on the wall) can still have a text, on every cell
        for (PlacedObject object : this.objects)
        {
            ObjectArt art = ObjectArt.get(object.name);
            boolean isCovering = x >= object.x && x < object.x + art.getCols() && y <= object.y && y > object.y - art.getRows();
            boolean hasText = object.lines != null || object.action != null || art.getLines() != null || art.getAction() != null;
            if (isCovering && hasText) return object;
        }

        return null;
    }

}
