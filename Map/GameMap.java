/**
 * Project: PokeMelon
 * Date: June 2026
 * Description: Operates the game world layout by parsing map data from a JSON file and linking individual Area objects into a navigable graph structure

 * Method Descriptions:
 * GameMap: Constructor that loads world layout data, instantiates all Area nodes, and links them via directional pointers
 * getArea: Searches the internal HashMap for an area by name and returns the corresponding Area object or null if the area is inaccessible
 **/


package Map;

import java.util.*;

import Engine.JsonLoader;


public class GameMap
{
    
    
    // -------------------- FIELDS -------------------- //
    
    
    // hashmap is used to access a node Area quickly
    public HashMap <String, Area> map = new HashMap ();
    
    
    // -------------------- JSON DATA -------------------- //


    // one entry of map_dataBase.json (field names must be the same as the names in the file)
    private static class AreaData
    {
        String name;
        int type;

        // name of the area in each direction (null if there is no exit)
        String north;
        String south;
        String west;
        String east;
    }


    // -------------------- CONSTRUCTORS -------------------- //
    

    public GameMap ()
    {

        // add the null area into the map (this area is treated as the border for the outer areas)
        this.map.put("null", null);

        // read every area from the data base file
        AreaData[] areas = JsonLoader.load("Data_Base_files/map_dataBase.json", AreaData[].class);

        if (areas == null) return; // file is missing or broken

        // 1st pass: create all of the areas
        for (AreaData data : areas) this.map.put(data.name, new Area(data.name, data.type));

        // 2nd pass: do the connection (needs all areas to exist first)
        for (AreaData data : areas)
        {

            Area area = this.map.get(data.name);

            area.north = getArea(data.north);
            area.south = getArea(data.south);
            area.west = getArea(data.west);
            area.east = getArea(data.east);

        }

    }


    // -------------------- HELPERS -------------------- //


    // is used to get area by entering their name
    public Area getArea (String name)
    {
        // if there is no exit in this direction => return null
        if (name == null || name.equals("none") || name.equals("null")) return null;
        
        // otherwise, just grab the Area directly from the map & return it
        return this.map.get(name);
    }

}
