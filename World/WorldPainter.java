/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Draws the map screen: ground, objects, people, weather, darkness, and the sign with the name of the area

 * The order matters, because everything that is drawn later covers the things that were drawn before:
 * 1. ground | 2. flat objects & items | 3. objects, people & cars from the top to the bottom | 4. weather, darkness, sign

 * Method Descriptions:
 * update: Moves the animations forward
 * draw: Draws everything that the camera can see
 * drawWholeMap: Draws the complete map on one big picture (is only used for testing)
 * showTitle: Shows the sign with the name of the area
 * showGrassRustle: Shows moving grass on a cell
 **/


package World;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;

import MenuView.UiBox;
import Screen.*;


public class WorldPainter
{

    // -------------------- FIELDS -------------------- //


    private static final int TILE = Walker.TILE;
    private static final int TITLE_TIME = 150;        // updates that the sign is visible
    private static final int TITLE_SLIDE = 16;        // updates to slide in or out
    private static final int TITLE_HEIGHT = 26;
    private static final int RUSTLE_TIME = 18;
    private static final int COVER_BELOW = 3;         // how far (in pixels) somebody can be below a cell and still be covered by its grass
    private static final int COVER_ABOVE = 10;

    private final GameContext game;
    private final WorldScreen world;
    private final WeatherPainter weather = new WeatherPainter();
    private final DarknessPainter darkness = new DarknessPainter();

    private String title = null;
    private int titleTime = 0;
    private int rustleX;
    private int rustleY;
    private int rustleTime = 0;


    // -------------------- CONSTRUCTORS -------------------- //


    public WorldPainter (GameContext inputGame, WorldScreen inputWorld)
    {
        this.game = inputGame;
        this.world = inputWorld;
    }


    // -------------------- OPERATIONS -------------------- //


    public void showTitle (String inputTitle)
    {
        this.title = inputTitle;
        this.titleTime = TITLE_TIME;
    }

    public void showGrassRustle (int x, int y)
    {
        this.rustleX = x;
        this.rustleY = y;
        this.rustleTime = RUSTLE_TIME;
    }

    public void update ()
    {
        if (this.titleTime > 0) this.titleTime--;
        if (this.rustleTime > 0) this.rustleTime--;
        this.weather.update(this.world.getMap().weather);
    }


    // -------------------- CAMERA -------------------- //


    // the camera follows the player, but it stops at the border of the map. Small maps are placed in the middle
    private static int getCamera (int playerPixel, int mapPixels, int screenPixels)
    {
        if (mapPixels <= screenPixels) return (mapPixels - screenPixels) / 2;
        int camera = playerPixel + TILE / 2 - screenPixels / 2;
        return Math.max(0, Math.min(camera, mapPixels - screenPixels));
    }


    // -------------------- DRAW -------------------- //


    public void draw (Graphics2D g)
    {

        AreaMap map = this.world.getMap();
        PlayerWalker player = this.world.getPlayer();

        int cameraX = getCamera(player.getPixelX(), map.width * TILE, GameScreen.WIDTH);
        int cameraY = getCamera(player.getPixelY(), map.height * TILE, GameScreen.HEIGHT);

        drawMap(g, cameraX, cameraY, GameScreen.WIDTH, GameScreen.HEIGHT);

        this.weather.draw(g, map.weather, cameraX, cameraY);
        if (map.dark) this.darkness.draw(g, map, cameraX, cameraY, player.getPixelX() + TILE / 2, player.getPixelY() + TILE / 4);

        drawTitle(g);

    }

    public BufferedImage drawWholeMap ()
    {
        AreaMap map = this.world.getMap();
        BufferedImage image = new BufferedImage(map.width * TILE, map.height * TILE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        drawMap(g, 0, 0, image.getWidth(), image.getHeight());
        g.dispose();
        return image;
    }

    private void drawMap (Graphics2D g, int cameraX, int cameraY, int width, int height)
    {

        AreaMap map = this.world.getMap();
        long time = this.world.getTimeMs();

        // 1. ground
        int firstX = Math.max(0, Math.floorDiv(cameraX, TILE));
        int firstY = Math.max(0, Math.floorDiv(cameraY, TILE));
        int lastX = Math.min(map.width - 1, (cameraX + width) / TILE);
        int lastY = Math.min(map.height - 1, (cameraY + height) / TILE);

        for (int y = firstY; y <= lastY; y++)
        {
            for (int x = firstX; x <= lastX; x++) map.terrain.paintCell(g, x, y, x * TILE - cameraX, y * TILE - cameraY, time);
        }

        // 2. flat objects & items
        Rectangle view = new Rectangle(cameraX, cameraY, width, height);

        for (AreaMap.PlacedObject object : map.objects)
        {
            if (ObjectArt.get(object.name).isFlat() && isVisible(object, view)) drawObject(g, object, cameraX, cameraY, time);
        }

        drawItems(g, map, cameraX, cameraY);

        // 3. everything that stands on the ground, sorted by its bottom line
        ArrayList<Standing> standing = new ArrayList<Standing>();

        for (AreaMap.PlacedObject object : map.objects)
        {
            if (ObjectArt.get(object.name).isFlat() || !isVisible(object, view)) continue;
            standing.add(new Standing((object.y + 1) * TILE, () -> drawObject(g, object, cameraX, cameraY, time)));
        }

        for (MapPerson person : this.world.getPeople()) standing.add(new Standing(person.getPixelY() + TILE, () -> drawWalker(g, person, cameraX, cameraY, time)));

        for (MapCar car : this.world.getCars()) standing.add(new Standing(car.getBottom(), () -> car.draw(g, cameraX, cameraY, time)));

        // +1: the player is drawn over a person at the same height
        PlayerWalker player = this.world.getPlayer();
        standing.add(new Standing(player.getPixelY() + TILE + 1, () -> drawWalker(g, player, cameraX, cameraY, time)));

        standing.sort(Comparator.comparingInt((Standing s) -> s.bottom));
        for (Standing s : standing) s.painter.run();

        drawExclaim(g, cameraX, cameraY);

    }

    // something that stands on the ground, and how to draw it
    private static class Standing
    {
        final int bottom;
        final Runnable painter;

        Standing (int inputBottom, Runnable inputPainter)
        {
            this.bottom = inputBottom;
            this.painter = inputPainter;
        }
    }

    // the picture can be bigger than the footprint
    private boolean isVisible (AreaMap.PlacedObject object, Rectangle view)
    {
        ObjectArt art = ObjectArt.get(object.name);
        int middle = object.x * TILE + art.getCols() * TILE / 2;
        int bottom = (object.y + 1) * TILE;
        return view.intersects(middle - art.getWidth() / 2, bottom - art.getHeight(), art.getWidth(), art.getHeight());
    }

    private void drawObject (Graphics2D g, AreaMap.PlacedObject object, int cameraX, int cameraY, long time)
    {
        ObjectArt art = ObjectArt.get(object.name);
        art.draw(g, object.x * TILE - cameraX, (object.y - art.getRows() + 1) * TILE - cameraY, time);
    }

    private void drawWalker (Graphics2D g, Walker walker, int cameraX, int cameraY, long time)
    {

        walker.draw(g, cameraX, cameraY);
        if (walker.isJumping()) return;

        // the grass covers the feet (while walking, there are several cells that can cover them)
        int lastX = Math.floorDiv(walker.getPixelX() + TILE - 1, TILE);
        int lastY = Math.floorDiv(walker.getPixelY() + TILE - 1, TILE);

        for (int y = Math.floorDiv(walker.getPixelY(), TILE); y <= lastY; y++)
        {
            for (int x = Math.floorDiv(walker.getPixelX(), TILE); x <= lastX; x++) coverFeet(g, walker, x, y, cameraX, cameraY, time);
        }

    }

    private void coverFeet (Graphics2D g, Walker walker, int x, int y, int cameraX, int cameraY, long time)
    {

        AreaMap map = this.world.getMap();
        int distance = walker.getPixelY() - y * TILE; // > 0: the walker is below the cell
        if (!map.isInside(x, y) || distance > COVER_BELOW || distance < -COVER_ABOVE) return;

        map.terrain.paintFront(g, x, y, x * TILE - cameraX, y * TILE - cameraY, time);

        BufferedImage rustle = Assets.getImage("Assets/effects/grass_rustle.png");

        if (this.rustleTime > 0 && rustle != null && x == this.rustleX && y == this.rustleY)
        {
            int frames = rustle.getWidth() / TILE;
            int frame = Math.min(frames - 1, (RUSTLE_TIME - this.rustleTime) * frames / RUSTLE_TIME);
            g.drawImage(rustle.getSubimage(frame * TILE, 0, TILE, TILE), x * TILE - cameraX, y * TILE - cameraY, null);
        }

    }

    private void drawItems (Graphics2D g, AreaMap map, int cameraX, int cameraY)
    {
        for (AreaMap.GroundItem item : map.items)
        {
            if (!this.world.isPickedUp(item)) g.drawImage(this.game.assets.getIcon("item_7"), item.x * TILE - cameraX, item.y * TILE - cameraY, null); // looks like a Poke Ball
        }
    }

    private void drawExclaim (Graphics2D g, int cameraX, int cameraY)
    {

        MapPerson trainer = this.world.getBattles().getExclaimingTrainer();
        if (trainer == null) return;

        BufferedImage picture = Assets.getImage("Assets/effects/exclaim.png");
        int x = trainer.getPixelX() - cameraX;
        int y = trainer.getPixelY() - cameraY - 24;

        if (picture != null) g.drawImage(picture, x, y, null);
        else PixelFont.drawShadow(g, "!", x + 6, y + 4, Color.RED, Color.WHITE);

    }

    private void drawTitle (Graphics2D g)
    {

        if (this.titleTime <= 0 || this.title == null) return;

        // slide in from the top, wait, then slide out again
        int visible = Math.min(TITLE_SLIDE, Math.min(this.titleTime, TITLE_TIME - this.titleTime));
        int y = -TITLE_HEIGHT + (TITLE_HEIGHT + 6) * visible / TITLE_SLIDE;
        int width = PixelFont.width(this.title) + 24;

        UiBox.drawBox(g, 6, y, width, TITLE_HEIGHT);
        PixelFont.draw(g, this.title, 18, y + 9, UiBox.TEXT);

    }

}
