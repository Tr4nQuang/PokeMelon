/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Where the player is: which map, which cell, and which door leads back outside

 * Method Descriptions:
 * toText: Turns everything except x and y into one text for the save file, for example "pokemon_centre,up,kiwi_village,12,8"
 * fromText: Reads this text again. Old save files do not have it => mapId stays null, and the player starts at the spawn of the area
 **/


package World;


public class MapState
{

    // -------------------- FIELDS -------------------- //


    public String mapId = null;      // null: not on a map yet
    public int x;
    public int y;
    public Facing facing = Facing.DOWN;

    // the door that the player used to enter a room (null: the player is outside)
    public String backMap = null;
    public int backX;
    public int backY;


    // -------------------- SAVING -------------------- //


    public String toText ()
    {
        if (this.mapId == null) return "";
        String text = this.mapId + "," + this.facing.name;
        if (this.backMap != null) text += "," + this.backMap + "," + this.backX + "," + this.backY;
        return text;
    }

    public static MapState fromText (int x, int y, String text)
    {

        MapState state = new MapState();
        String[] parts = text.split(",");
        if (text.isEmpty() || parts.length < 2) return state;

        try
        {
            if (parts.length >= 5)
            {
                state.backX = Integer.parseInt(parts[3]);
                state.backY = Integer.parseInt(parts[4]);
                state.backMap = parts[2];
            }

            state.facing = Facing.fromName(parts[1]);
            state.x = x;
            state.y = y;
            state.mapId = parts[0];
        }

        catch (NumberFormatException e)
        {
            return new MapState(); // damaged => start at the spawn of the area
        }

        return state;

    }

}
