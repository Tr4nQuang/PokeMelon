/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Moves the player from one map to another one: through exits, doors, by bus, and after losing a battle

 * Method Descriptions:
 * useExit: Walks over the border into the next area
 * useDoor: Enters a room, or goes back outside
 * isOpen, showClosedDoor: A door without a room only shows a text
 * goToArea: Travels to an area (used by the bus)
 * goToPokemonCentre: Brings the player to the Pokémon Centre of the current area (used after losing)
 * findStart: Decides where the player stands after starting or loading a game
 **/


package World;

import Map.Area;
import Screen.GameContext;


public class Travel
{

    // -------------------- FIELDS -------------------- //


    public static final String POKEMON_CENTRE = "pokemon_centre";
    private static final String BUS_STOP = "bus_stop";

    private final GameContext game;
    private final WorldScreen world;


    // -------------------- CONSTRUCTORS -------------------- //


    public Travel (GameContext inputGame, WorldScreen inputWorld)
    {
        this.game = inputGame;
        this.world = inputWorld;
    }


    // -------------------- WALKING -------------------- //


    public void useExit (AreaMap.Exit exit, Facing direction)
    {

        AreaMap nextMap = AreaMap.load(exit.map);

        if (nextMap == null)
        {
            this.game.openDialog("The way is blocked.");
            return;
        }

        // find the opening on the other side, and arrive at the same place of it
        AreaMap.Exit arrival = nextMap.findExitTo(this.world.getMap().id, direction.opposite().side);
        int x = nextMap.spawn.x;
        int y = nextMap.spawn.y;

        if (arrival != null)
        {
            int place = direction.dx == 0 ? this.game.position.x : this.game.position.y;
            int offset = Math.max(0, Math.min(place - exit.from, arrival.to - arrival.from));

            if (arrival.side.equals("north")) { x = arrival.from + offset; y = 0; }
            if (arrival.side.equals("south")) { x = arrival.from + offset; y = nextMap.height - 1; }
            if (arrival.side.equals("west"))  { x = 0; y = arrival.from + offset; }
            if (arrival.side.equals("east"))  { x = nextMap.width - 1; y = arrival.from + offset; }
        }

        int arrivalX = x;
        int arrivalY = y;

        this.game.screens.fade(() ->
        {
            setArea(nextMap);
            this.game.position.backMap = null;
            this.world.setMap(nextMap, arrivalX, arrivalY, direction);
        });

    }

    public void useDoor (AreaMap.Door door)
    {

        // go back outside
        if (door.map.equals(AreaMap.BACK))
        {
            String backMap = this.game.position.backMap;
            AreaMap outside = AreaMap.load(backMap != null ? backMap : getAreaMapId());
            if (outside == null) return;

            // stand one cell below the door
            int x = backMap != null ? this.game.position.backX : outside.spawn.x;
            int y = backMap != null ? this.game.position.backY + 1 : outside.spawn.y;

            this.game.screens.fade(() ->
            {
                this.game.position.backMap = null;
                this.world.setMap(outside, x, y, Facing.DOWN);
            });

            return;
        }

        AreaMap room = AreaMap.load(door.map);

        if (room == null) return;

        AreaMap.Spot spot = door.point != null && room.points.containsKey(door.point) ? room.points.get(door.point) : room.spawn;

        this.game.screens.fade(() ->
        {
            // remember the door outside (from room to room, the first door stays the way back)
            if (!this.world.getMap().indoor)
            {
                this.game.position.backMap = this.world.getMap().id;
                this.game.position.backX = door.x;
                this.game.position.backY = door.y;
            }

            this.world.setMap(room, spot.x, spot.y, Facing.fromName(spot.facing));
        });

    }

    // a closed door only shows a text, so the player does not walk into it
    public boolean isOpen (AreaMap.Door door)
    {
        return AreaMap.BACK.equals(door.map) || (door.map != null && AreaMap.exists(door.map));
    }

    public void showClosedDoor (AreaMap.Door door)
    {
        this.game.openDialog(null, door.lines != null ? door.lines : new String[] {"The door is locked."}, null);
    }


    // -------------------- JUMPING TO A PLACE -------------------- //


    public void goToArea (Area area)
    {

        AreaMap map = AreaMap.load(AreaMap.getIdOfArea(area.getName()));
        if (map == null) return;

        // get off in front of the bus stop, if there is one
        int x = map.spawn.x;
        int y = map.spawn.y;

        for (AreaMap.PlacedObject object : map.objects)
        {
            if (object.name.startsWith(BUS_STOP) && !map.isSolid(object.x, object.y + 1))
            {
                x = object.x;
                y = object.y + 1;
            }
        }

        int arrivalX = x;
        int arrivalY = y;

        this.game.screens.fade(() ->
        {
            this.game.player.setCurrentArea(area);
            this.game.position.backMap = null;
            this.world.setMap(map, arrivalX, arrivalY, Facing.DOWN);
        });

    }

    public void goToPokemonCentre ()
    {

        AreaMap outside = AreaMap.load(getAreaMapId());
        AreaMap centre = AreaMap.load(POKEMON_CENTRE);
        if (outside == null || centre == null) return;

        for (AreaMap.Door door : outside.doors)
        {
            if (!POKEMON_CENTRE.equals(door.map)) continue;

            this.game.position.backMap = outside.id;
            this.game.position.backX = door.x;
            this.game.position.backY = door.y;
            this.world.setMap(centre, centre.spawn.x, centre.spawn.y, Facing.UP);
            return;
        }

    }

    // decide where the player stands after starting or loading a game
    public void findStart ()
    {

        MapState position = this.game.position;
        String areaMapId = getAreaMapId();

        // is the saved map still in the area of the player? (the text version can take the bus without changing the map)
        String savedOutside = position.backMap != null ? position.backMap : position.mapId;
        AreaMap map = areaMapId.equals(savedOutside) ? AreaMap.load(position.mapId) : null;

        // the saved cell must still be free, because the maps can change in a new version
        if (map != null && !map.isSolid(position.x, position.y))
        {
            this.world.setMap(map, position.x, position.y, position.facing);
            return;
        }

        map = AreaMap.load(areaMapId);

        if (map == null)
        {
            this.world.setMap(createEmptyMap(), 5, 5, Facing.DOWN); // the map file is missing
            return;
        }

        position.backMap = null;
        this.world.setMap(map, map.spawn.x, map.spawn.y, Facing.fromName(map.spawn.facing));

    }


    // -------------------- HELPERS -------------------- //


    private String getAreaMapId ()
    {
        Area area = this.game.player.getCurrentArea();
        return AreaMap.getIdOfArea(area == null ? "Kiwi Village" : area.getName());
    }

    // the area decides which Pokémon appear and where the bus goes
    private void setArea (AreaMap map)
    {
        Area area = this.game.map.getArea(map.area);
        if (area != null) this.game.player.setCurrentArea(area);
    }

    private AreaMap createEmptyMap ()
    {
        System.out.println("The map of this area is missing: " + getAreaMapId());
        return AreaMap.createEmpty(12, 12);
    }

}
