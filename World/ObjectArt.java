package World;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import Engine.GameFiles;

/**
 * The picture of something that stands on the map (a tree, a house, a lamp), as described in objects.json.
 * Its footprint is the part that touches the ground. The picture can be higher than that,
 * so people can walk behind it.
 */
public class ObjectArt {
    private static final int TILE = 16;
    private static final char SOLID = '#';
    private static final Color SHADOW = new Color(24, 34, 64, 80);
    private static final int SHADOW_WIDTH = 6;       // how far a building's shadow reaches to the right
    private static final int SHADOW_DEPTH = 4;       // and below its walls
    private static final Map<String, ObjectArt> ALL = new HashMap<>();
    private static boolean isLoaded = false;

    // These names are the names used in objects.json
    private int x, y, w, h;                 // where the first picture is in objects.png
    private int frames = 1;                 // the next pictures are to the right of it
    private int ms = 250;                   // how long one picture lasts
    private int cols = 1, rows = 1;         // the footprint in tiles
    private String[] solid = {"#"};         // one text per footprint row, # = blocked
    private int[] door;                     // {column, row} in the footprint, or null
    private int[] shadow;                   // {left, right, bottom, height} of the walls in the picture, or null
    private boolean flat;                   // drawn on the ground, under people
    private boolean counter;                // you can talk to the person behind it
    private String[] lines;
    private String action;
    private transient BufferedImage sheet;

    // Never returns null: an unknown name gives a magenta block
    public static ObjectArt get(String name) {
        if (!isLoaded) {
            isLoaded = true;
            for (String folder : TerrainArt.FOLDERS) {
                load(folder);
            }
        }
        return ALL.computeIfAbsent(String.valueOf(name), missing -> new ObjectArt());
    }

    public static boolean exists(String name) {
        return get(name).sheet != null;
    }

    private static void load(String folder) {
        File file = GameFiles.getGameFile(folder + "objects.json");
        if (!file.exists()) {
            return;
        }
        try (FileReader reader = new FileReader(file, java.nio.charset.StandardCharsets.UTF_8)) {
            Map<String, ObjectArt> objects = new Gson().fromJson(reader, new TypeToken<Map<String, ObjectArt>>() { }.getType());
            BufferedImage sheet = ImageIO.read(GameFiles.getGameFile(folder + "objects.png"));
            for (ObjectArt art : objects.values()) {
                art.sheet = sheet;
            }
            ALL.putAll(objects);
        } catch (IOException e) {
            System.out.println("Could not load " + file + ": " + e.getMessage());
        }
    }

    // screenX, screenY: the top left pixel of the footprint
    public void draw(Graphics2D g, int screenX, int screenY, long timeMs) {
        if (sheet == null) {
            g.setColor(Color.MAGENTA);
            g.fillRect(screenX, screenY, cols * TILE, rows * TILE);
            return;
        }
        int frame = frames > 1 ? (int) (timeMs / ms % frames) : 0;
        int left = screenX + (cols * TILE - w) / 2;
        int top = screenY + rows * TILE - h;
        int sheetX = x + frame * w;
        if (shadow != null) {
            drawShadow(g, left + shadow[0], left + shadow[1], top + shadow[2], shadow[3]);
        }
        g.drawImage(sheet, left, top, left + w, top + h, sheetX, y, sheetX + w, y + h, null);
    }

    // The light comes from the top left, so the shadow lies on the right side and below the front wall
    private void drawShadow(Graphics2D g, int wallLeft, int wallRight, int wallBottom, int height) {
        g.setColor(SHADOW);
        for (int i = 0; i < SHADOW_WIDTH; i++) {
            int top = wallBottom - height + i;
            g.fillRect(wallRight + i, top, 1, wallBottom - top);
        }
        for (int i = 0; i < SHADOW_DEPTH; i++) {
            int end = i < SHADOW_DEPTH - 1 ? SHADOW_WIDTH : SHADOW_WIDTH - 1;
            g.fillRect(wallLeft + 1 + i, wallBottom + i, wallRight + end - wallLeft - 1 - i, 1);
        }
    }

    public int getCols() {
        return cols;
    }

    public int getRows() {
        return rows;
    }

    // The size of the picture, which can be bigger than the footprint
    public int getWidth() {
        return sheet == null ? cols * TILE : w;
    }

    public int getHeight() {
        return sheet == null ? rows * TILE : h;
    }

    public boolean isSolid(int col, int row) {
        return row >= 0 && row < solid.length && col >= 0 && col < solid[row].length() && solid[row].charAt(col) == SOLID;
    }

    public int[] getDoor() {
        return door;
    }

    public boolean isFlat() {
        return flat;
    }

    public boolean isCounter() {
        return counter;
    }

    public String[] getLines() {
        return lines;
    }

    public String getAction() {
        return action;
    }
}
