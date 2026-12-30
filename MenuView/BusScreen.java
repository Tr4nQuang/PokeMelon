/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class shows the map of the 9 areas. At a bus stop the player can travel to an area, in the pause menu the map can only be looked at

 * Method Descriptions:
 * BusScreen: The first version is the bus stop, the second version can be used without a bus (canTravel = false)
 * update: The arrow keys follow the roads (north, south, west, east of map_dataBase.json). A travels to the selected area
 * travel: Asks the player, and moves them to the bus stop of the area
 * findPlace: Returns the position of an area on the picture
 **/


package MenuView;

import java.awt.Graphics2D;

import Map.Area;
import Screen.Button;
import Screen.GameContext;
import Screen.GameScreen;
import Screen.Keys;
import Screen.PixelFont;


public class BusScreen extends GameScreen
{

    // -------------------- FIELDS -------------------- //


    // position of the picture on the screen
    private static final int MAP_X = 8;
    private static final int MAP_Y = 27;

    // an area on the picture: its name, its position, and a short text about it
    private static class Place
    {
        final String name;
        final int x;
        final int y;
        final String text;

        Place (String name, int x, int y, String text)
        {
            this.name = name;
            this.x = x;
            this.y = y;
            this.text = text;
        }
    }

    private static final Place[] PLACES = {
        new Place("Persimmon Peak", 50, 24, "A snowy mountain, home of ICE and ROCK Pokémon."),
        new Place("Kiwi Village", 150, 20, "A quiet village. Your journey started here."),
        new Place("Berry Forest", 50, 68, "A deep forest, full of berries and BUG Pokémon."),
        new Place("Fruit City", 150, 64, "The biggest city, with the famous GYM TOWER."),
        new Place("Power Plant", 250, 64, "It buzzes with ELECTRIC and STEEL Pokémon."),
        new Place("Shadow Cave", 50, 112, "Dark tunnels. Something is watching you…"),
        new Place("Watermelon Harbor", 150, 102, "Ships, sea wind and WATER Pokémon."),
        new Place("Guava Volcano", 250, 110, "Hot rocks and even hotter FIRE Pokémon."),
        new Place("Coconut Ocean", 150, 131, "White beaches in the middle of the blue sea."),
    };

    private final boolean canTravel;
    private Area selected;
    private int time = 0;


    // -------------------- CONSTRUCTORS -------------------- //


    public BusScreen (GameContext game)
    {
        this(game, true);
    }

    public BusScreen (GameContext game, boolean canTravel)
    {
        super(game);
        this.canTravel = canTravel;
        this.selected = game.map.getArea(game.player.getCurrentArea().getName());
        if (this.selected == null) this.selected = game.player.getCurrentArea();
    }


    // -------------------- GAME LOOP -------------------- //


    @Override
    public void update (Keys keys)
    {

        this.time++;

        if (keys.isPressed(Button.B))
        {
            game.screens.close();
            return;
        }

        if (keys.isPressed(Button.UP)) select(this.selected.north);
        else if (keys.isPressed(Button.DOWN)) select(this.selected.south);
        else if (keys.isPressed(Button.LEFT)) select(this.selected.west);
        else if (keys.isPressed(Button.RIGHT)) select(this.selected.east);

        if (keys.isPressed(Button.A) && this.canTravel) travel();

    }

    // there is no road in this direction => stay
    private void select (Area area)
    {
        if (area != null) this.selected = area;
    }

    private boolean isHere ()
    {
        return this.selected.getName().equals(game.player.getCurrentArea().getName());
    }

    private void travel ()
    {

        String name = PixelFont.clean(this.selected.getName());

        if (isHere())
        {
            game.screens.open(new DialogScreen(game, null, new String[] {"You are already in " + name + "."}, null));
            return;
        }

        game.screens.open(new ChoiceScreen(game, "Take the bus to " + name + "?", ChoiceScreen.YES_NO, answer ->
        {
            if (answer != ChoiceScreen.YES) return;
            game.screens.closeTo(game.world);
            game.world.getTravel().goToArea(this.selected);
        }));

    }


    // -------------------- DRAWING -------------------- //


    private static Place findPlace (Area area)
    {

        for (Place place : PLACES)
        {
            if (area.getName().contains(place.name)) return place; // the names in the data base start with an emoji
        }

        return PLACES[1];

    }

    @Override
    public void draw (Graphics2D g)
    {

        UiBox.drawBackground(g, 320, 240);
        UiBox.drawHeader(g, 320, this.canTravel ? "BUS STOP - WHERE TO?" : "MAP");

        // the picture, with a dark frame
        g.setColor(UiBox.FRAME_DARK);
        g.fillRect(MAP_X - 3, MAP_Y - 3, 310, 148);
        g.setColor(UiBox.FRAME_LIGHT);
        g.fillRect(MAP_X - 2, MAP_Y - 2, 308, 146);
        UiImages.draw(g, "world_map", MAP_X, MAP_Y);

        drawHere(g, findPlace(game.player.getCurrentArea()));
        drawSelection(g, findPlace(this.selected));

        // information about the selected area (a message covers it completely)
        UiBox.drawBox(g, DialogScreen.BOX_X, DialogScreen.BOX_Y, DialogScreen.BOX_W, 39);
        Place place = findPlace(this.selected);
        PixelFont.drawShadow(g, place.name, 19, 191, UiBox.TEXT, UiBox.TEXT_SHADOW);
        if (isHere()) PixelFont.drawRight(g, "You are here", 301, 191, UiBox.TEXT_RED, UiBox.TEXT_SHADOW);
        PixelFont.drawShadow(g, place.text, 19, 205, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);

        UiBox.drawFooter(g, 320, 240, this.canTravel ? "Arrows: Follow the roads    Z: Travel    X: Back" : "Arrows: Look around    X: Back");

    }

    // a small red flag where the player is
    private void drawHere (Graphics2D g, Place place)
    {
        int x = MAP_X + place.x + 14;
        int y = MAP_Y + place.y - 12;
        g.setColor(UiBox.TEXT);
        g.fillRect(x, y, 2, 14);
        g.setColor(UiBox.TEXT_RED);
        g.fillRect(x + 2, y, 8, 3);
        g.fillRect(x + 2, y + 3, 6, 2);
        g.fillRect(x + 2, y + 5, 3, 1);
    }

    // 4 corners around the selected area that move a little
    private void drawSelection (Graphics2D g, Place place)
    {

        int size = 18 + (this.time / 20 % 2) * 2;
        int left = MAP_X + place.x - size;
        int top = Math.max(MAP_Y, MAP_Y + place.y - size + 1);
        int right = MAP_X + place.x + size - 1;
        int bottom = Math.min(MAP_Y + 141, MAP_Y + place.y + size - 5);

        for (int i = 0; i < 2; i++) // first the shadow, then the white corner
        {
            g.setColor(i == 0 ? UiBox.TEXT : UiBox.WHITE);
            int d = 1 - i;
            drawCorner(g, left + d, top + d, 1, 1);
            drawCorner(g, right + d, top + d, -1, 1);
            drawCorner(g, left + d, bottom + d, 1, -1);
            drawCorner(g, right + d, bottom + d, -1, -1);
        }

    }

    private void drawCorner (Graphics2D g, int x, int y, int dx, int dy)
    {
        for (int i = 0; i < 6; i++)
        {
            g.fillRect(x + i * dx, y, 1, 2);
            g.fillRect(x, y + i * dy, 2, 1);
        }
    }

}
