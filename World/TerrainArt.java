package World;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

import com.google.gson.Gson;

import Engine.GameFiles;

/**
 * One kind of ground or overlay (grass, water, a fence, ...), as described in terrain.json.
 * The pictures of all of them are in terrain.png next to it.
 */
public class TerrainArt {
    static final int TILE = 16;
    static final String[] FOLDERS = {"Assets/world/", "Assets/indoor/"};

    private static final Map<String, TerrainArt> ALL = new HashMap<>();
    private static final Map<String, Edge> EDGES = new HashMap<>();
    private static int[] blob = new int[256];
    private static boolean isLoaded = false;

    // These names are the names used in terrain.json
    String kind = "plain";          // "plain", "blob" (joins up with its neighbours) or "cliff"
    int x, y;                       // where its first picture is in terrain.png
    int variants = 1;               // pictures to the right: other versions of the same tile
    int frames = 1;                 // pictures below: the animation
    int ms = 250;                   // how long one animation frame lasts
    int priority;                   // the higher one draws the edge where two grounds meet
    String family;                  // members of a family have no hard edge between them
    String edge;                    // the usual edge style
    Map<String, String> edgeOn;     // another edge style on some grounds (water has a beach on sand)
    List<String> flush;             // grounds it meets without an edge (the kerb is lowered at a crossing)
    String onLand;                  // docks: the pictures to use where the dock ends on land
    String top;                     // cliffs: the ground on top
    Boolean solid;                  // missing = changes nothing
    boolean encounter;
    int cover;                      // this many pixels are drawn again in front of a person's legs
    String jump;
    transient BufferedImage sheet;

    /** One style of edge between two grounds. */
    static class Edge {
        int y;
        int frames = 1;
        int ms;
        transient BufferedImage sheet;
    }

    /** The shape of the whole terrain.json file. */
    private static class TerrainFile {
        int[] blob;
        Map<String, TerrainArt> terrains;
        Map<String, Edge> edges;
    }

    // Returns null if there is no terrain with this name
    public static TerrainArt get(String name) {
        loadAll();
        return ALL.get(name);
    }

    static Edge getEdge(String style) {
        loadAll();
        return EDGES.get(style);
    }

    // Which of the 47 edge pictures fits these neighbours. Bits: N 1, NE 2, E 4, SE 8, S 16, SW 32, W 64, NW 128
    static int getColumn(int neighbours) {
        loadAll();
        return blob[neighbours];
    }

    private static void loadAll() {
        if (isLoaded) {
            return;
        }
        isLoaded = true;
        for (String folder : FOLDERS) {
            File file = GameFiles.getGameFile(folder + "terrain.json");
            if (file.exists()) {
                load(folder, file);
            }
        }
    }

    private static void load(String folder, File file) {
        try (FileReader reader = new FileReader(file, java.nio.charset.StandardCharsets.UTF_8)) {
            TerrainFile data = new Gson().fromJson(reader, TerrainFile.class);
            BufferedImage sheet = ImageIO.read(GameFiles.getGameFile(folder + "terrain.png"));
            if (data.blob != null) {
                blob = data.blob;
            }
            for (Map.Entry<String, TerrainArt> entry : data.terrains.entrySet()) {
                TerrainArt art = entry.getValue();
                art.sheet = sheet;
                if (art.family == null) {
                    art.family = entry.getKey();
                }
                ALL.put(entry.getKey(), art);
            }
            if (data.edges != null) {
                for (Map.Entry<String, Edge> entry : data.edges.entrySet()) {
                    entry.getValue().sheet = sheet;
                    EDGES.put(entry.getKey(), entry.getValue());
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load " + file + ": " + e.getMessage());
        }
    }
}
