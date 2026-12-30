package World;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntPredicate;

/**
 * Draws the ground of one map: picks the right edge and corner pieces where two grounds meet,
 * animates water and lava, and builds the two tile high faces of cliffs.
 * The map only says "water" or "path_dirt" for each cell; everything else is worked out here.
 */
public class TerrainPainter {
    private static final int TILE = TerrainArt.TILE;
    private static final int FACE_HEIGHT = 2;          // a cliff face is two tiles high
    private static final int ALL_NEIGHBOURS = 255;

    // The columns of the cliff pictures (the first two are the middle of the face)
    private static final int CLIFF_LEFT = 2;
    private static final int CLIFF_RIGHT = 3;
    private static final int CLIFF_SINGLE = 4;
    private static final int CLIFF_LIP = 5;

    // The columns of the foam pictures
    private static final int FOAM_MIDDLE = 0;
    private static final int FOAM_LEFT = 1;
    private static final int FOAM_RIGHT = 2;
    private static final int FOAM_SINGLE = 3;

    private static final String WATER = "water";       // the names of two families
    private static final String LAVA = "lava";

    // How deep a water is
    private static final int NO_WATER = -1;
    private static final int TIDAL = 0;
    private static final int SHALLOW = 1;
    private static final int NORMAL = 2;
    private static final int DEEP = 3;

    // The 8 neighbours, clockwise from north: the order of the bits in TerrainArt.getColumn
    private static final int[] NEAR_X = {0, 1, 1, 1, 0, -1, -1, -1};
    private static final int[] NEAR_Y = {-1, -1, 0, 1, 1, 1, 0, -1};

    /** A yes or no question about the cell at this distance. */
    private interface NeighbourTest {
        boolean isSame(int dx, int dy);
    }

    private final String[][] ground;
    private final String[][] overlay;
    private final Map<String, BufferedImage> finishedCells = new HashMap<>();

    public TerrainPainter(String[][] ground, String[][] overlay) {
        this.ground = ground;
        this.overlay = overlay;
    }

    // ==================== Questions about a cell ====================

    public boolean isSolid(int tileX, int tileY) {
        if (!isInside(tileX, tileY)) {
            return true;
        }
        TerrainArt above = getArt(overlay, tileX, tileY);
        if (above != null && above.solid != null) {
            return above.solid;
        }
        TerrainArt below = getArt(ground, tileX, tileY);
        if (below == null) {
            return false;
        }
        if (below.kind.equals("cliff") && isCliffFace(tileX, tileY, below.family)) {
            return true;
        }
        return below.solid != null && below.solid;
    }

    public boolean isEncounter(int tileX, int tileY) {
        TerrainArt above = getArt(overlay, tileX, tileY);
        TerrainArt below = getArt(ground, tileX, tileY);
        return isInside(tileX, tileY) && ((above != null && above.encounter) || (above == null && below != null && below.encounter));
    }

    // "down", "left" or "right" for a ledge that can be jumped over, otherwise null
    public String getJump(int tileX, int tileY) {
        TerrainArt above = getArt(overlay, tileX, tileY);
        return above == null || !isInside(tileX, tileY) ? null : above.jump;
    }

    // ==================== Drawing ====================

    public void paintCell(Graphics2D g, int tileX, int tileY, int screenX, int screenY, long timeMs) {
        if (isInside(tileX, tileY)) {
            paintLayer(g, ground, tileX, tileY, screenX, screenY, timeMs);
            paintLayer(g, overlay, tileX, tileY, screenX, screenY, timeMs);
        }
    }

    // Tall grass, reeds and deep snow hide the legs of a person who stands in them
    public void paintFront(Graphics2D g, int tileX, int tileY, int screenX, int screenY, long timeMs) {
        if (!isInside(tileX, tileY)) {
            return;
        }
        String[][] layer = getArt(overlay, tileX, tileY) != null ? overlay : ground;
        TerrainArt art = getArt(layer, tileX, tileY);
        if (art != null && art.cover > 0) {
            BufferedImage cell = getCell(layer, tileX, tileY, timeMs);
            int top = TILE - art.cover;
            g.drawImage(cell.getSubimage(0, top, TILE, art.cover), screenX, screenY + top, null);
        }
    }

    private void paintLayer(Graphics2D g, String[][] layer, int tileX, int tileY, int screenX, int screenY, long timeMs) {
        if (getName(layer, tileX, tileY) != null) {
            g.drawImage(getCell(layer, tileX, tileY, timeMs), screenX, screenY, null);
        }
    }

    // Every cell is put together once per animation frame and then remembered
    private BufferedImage getCell(String[][] layer, int tileX, int tileY, long timeMs) {
        String name = getName(layer, tileX, tileY);
        TerrainArt art = TerrainArt.get(name);
        if (art == null) {
            return getMissingPicture();
        }
        String under = layer == ground ? getGroundBelow(tileX, tileY, art) : null;
        if (art.onLand != null && isLand(tileX, tileY + 1, art)) {      // the end of a dock lies flat on the beach
            under = getName(ground, tileX, tileY + 1);
            art = TerrainArt.get(art.onLand);
        }
        TerrainArt moving = art.frames > 1 || under == null ? art : TerrainArt.get(under);
        int frame = getFrame(moving, timeMs);
        String foam = layer == ground ? getFoam(tileX, tileY) : null;
        int foamFrame = foam == null ? 0 : getFrame(TerrainArt.get(foam), timeMs);

        String key = (layer == ground ? "g" : "o") + tileX + "," + tileY + "," + frame + "," + foamFrame;
        BufferedImage cell = finishedCells.get(key);
        if (cell == null) {
            cell = new BufferedImage(TILE, TILE, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = cell.createGraphics();
            buildCell(g, layer, tileX, tileY, name, art, under, frame);
            if (foam != null) {
                drawFoam(g, tileX, tileY, TerrainArt.get(foam), foamFrame);
            }
            g.dispose();
            finishedCells.put(key, cell);
        }
        return cell;
    }

    private static int getFrame(TerrainArt art, long timeMs) {
        return art.frames > 1 ? (int) (timeMs / art.ms % art.frames) : 0;
    }

    private void buildCell(Graphics2D g, String[][] layer, int x, int y, String name, TerrainArt art, String under, int frame) {
        if (under != null) {
            g.drawImage(getFullTile(under, x, y, frame), 0, 0, null);
        }
        if (art.kind.equals("cliff")) {
            buildCliff(g, x, y, art, under, frame);
            return;
        }

        NeighbourTest test = (dx, dy) -> isSameGround(layer, x + dx, y + dy, art);
        if (art.kind.equals("blob")) {
            g.drawImage(cut(art.sheet, art.x + getColumn(test) * TILE, art.y + frame % art.frames * TILE), 0, 0, null);
            return;
        }

        BufferedImage body = getFullTile(name, x, y, frame);
        if (layer == ground) {
            mixWaters(body, x, y, name, frame);
        }
        String style = getEdgeStyle(art, under);
        if (style == null) {
            g.drawImage(body, 0, 0, null);
        } else {
            drawWithEdge(g, body, style, getColumn(test), frame);
        }
    }

    // ==================== Foam under a waterfall ====================

    // White water covers the foot of a fall and the water in front of it
    private String getFoam(int x, int y) {
        if (isWaterfall(x, y)) {
            return isWaterfall(x, y + 1) || !WATER.equals(getFamily(ground, x, y + 1)) ? null : "waterfall_foam_top";
        }
        return isWaterfall(x, y - 1) && WATER.equals(getFamily(ground, x, y)) ? "waterfall_foam" : null;
    }

    private void drawFoam(Graphics2D g, int x, int y, TerrainArt foam, int frame) {
        int fallY = isWaterfall(x, y) ? y : y - 1;
        boolean hasLeft = isWaterfall(x - 1, fallY);
        boolean hasRight = isWaterfall(x + 1, fallY);
        int column = hasLeft && hasRight ? FOAM_MIDDLE : hasRight ? FOAM_LEFT : hasLeft ? FOAM_RIGHT : FOAM_SINGLE;
        g.drawImage(cut(foam.sheet, foam.x + column * TILE, foam.y + frame * TILE), 0, 0, null);
    }

    private boolean isWaterfall(int x, int y) {
        return "waterfall".equals(getName(ground, x, y));
    }

    // ==================== Cliffs ====================

    // The two lowest rows of a cliff are its rocky face. The rest is the flat top with a rim around it
    private void buildCliff(Graphics2D g, int x, int y, TerrainArt art, String under, int frame) {
        int depth = getCliffDepth(x, y, art.family);
        if (depth <= FACE_HEIGHT) {
            int column = getFaceColumn(x, y, art.family);
            int row = depth == FACE_HEIGHT ? 0 : 1;
            g.drawImage(cut(art.sheet, art.x + column * TILE, art.y + row * TILE), 0, 0, null);
            if (!isCliff(x, y - 1, art.family)) {
                g.drawImage(cut(art.sheet, art.x + (CLIFF_LIP + (x & 1)) * TILE, art.y), 0, 0, null);
            }
            return;
        }

        BufferedImage top = getFullTile(art.top, x, y, frame);
        if (under == null || isCliffFace(x - 1, y, art.family) || isCliffFace(x + 1, y, art.family)) {
            g.drawImage(top, 0, 0, null);
        }
        int column = getColumn((dx, dy) -> isCliff(x + dx, y + dy, art.family) && !isCliffFace(x + dx, y + dy, art.family));
        drawWithEdge(g, top, art.edge, column, frame);
    }

    private int getFaceColumn(int x, int y, String family) {
        boolean hasLeft = isCliff(x - 1, y, family);
        boolean hasRight = isCliff(x + 1, y, family);
        if (hasLeft && hasRight) {
            return x & 1;
        }
        if (hasRight) {
            return CLIFF_LEFT;
        }
        return hasLeft ? CLIFF_RIGHT : CLIFF_SINGLE;
    }

    // A waterfall runs down a cliff, so it counts as a part of it
    private boolean isCliff(int x, int y, String family) {
        return family.equals(getFamily(ground, x, y)) || isWaterfall(x, y);
    }

    private boolean isCliffFace(int x, int y, String family) {
        return isCliff(x, y, family) && getCliffDepth(x, y, family) <= FACE_HEIGHT;
    }

    // How many cells down until the cliff ends: 1 = the next cell is already open ground
    private int getCliffDepth(int x, int y, String family) {
        int depth = 1;
        while (depth <= FACE_HEIGHT && isCliff(x, y + depth, family)) {
            depth++;
        }
        return depth;
    }

    // ==================== Edges ====================

    // The ground that shows through at the edge of this one: the strongest neighbour that is weaker than it.
    // Lava cools on the rock, so water is only used there when nothing else is near
    private String getGroundBelow(int x, int y, TerrainArt art) {
        String onRock = art.family.equals(LAVA) ? getStrongestBelow(x, y, art, WATER) : null;
        return onRock != null ? onRock : getStrongestBelow(x, y, art, null);
    }

    private String getStrongestBelow(int x, int y, TerrainArt art, String skippedFamily) {
        String below = null;
        int highest = -1;
        for (int i = 0; i < NEAR_X.length; i++) {
            String name = getName(ground, x + NEAR_X[i], y + NEAR_Y[i]);
            TerrainArt near = name == null ? null : TerrainArt.get(name);
            if (near != null && near.priority < art.priority && near.priority > highest && !near.family.equals(art.family) && !near.family.equals(skippedFamily)) {
                below = name;
                highest = near.priority;
            }
        }
        return below;
    }

    private boolean isSameGround(String[][] layer, int x, int y, TerrainArt art) {
        TerrainArt near = getArt(layer, x, y);
        if (near == null) {
            return false;
        }
        if (art.flush != null && art.flush.contains(getName(layer, x, y))) {
            return true;
        }
        return near.family.equals(art.family) || (layer == ground && near.priority >= art.priority);
    }

    // Can this ground carry the end of a dock?
    private boolean isLand(int x, int y, TerrainArt dock) {
        String family = getFamily(ground, x, y);
        return family != null && !family.equals(WATER) && !family.equals(LAVA) && !family.equals(dock.family);
    }

    private String getEdgeStyle(TerrainArt art, String under) {
        if (under == null) {
            return null;
        }
        if (art.edgeOn != null && art.edgeOn.containsKey(under)) {
            return art.edgeOn.get(under);
        }
        return art.edge;
    }

    // An edge style has two rows per frame: which pixels stay, and the rim that is painted on top
    private void drawWithEdge(Graphics2D g, BufferedImage body, String style, int column, int frame) {
        TerrainArt.Edge edge = TerrainArt.getEdge(style);
        int row = edge.y + frame % edge.frames * 2 * TILE;
        BufferedImage mask = cut(edge.sheet, column * TILE, row);
        for (int y = 0; y < TILE; y++) {
            for (int x = 0; x < TILE; x++) {
                if (mask.getRGB(x, y) >>> 24 != 0) {
                    g.setColor(new Color(body.getRGB(x, y), true));
                    g.fillRect(x, y, 1, 1);
                }
            }
        }
        g.drawImage(cut(edge.sheet, column * TILE, row + TILE), 0, 0, null);
    }

    // Waters of different depth flow into each other without a shore. Between deep and shallow water
    // there is always a rim of normal water
    private void mixWaters(BufferedImage body, int x, int y, String name, int frame) {
        int depth = getDepth(name);
        if (depth == NO_WATER || depth == NORMAL) {
            return;
        }
        if (depth == TIDAL) {
            mixWater(body, x, y, "shallow_water", near -> near == SHALLOW, frame);
        }
        mixWater(body, x, y, WATER, near -> depth == DEEP ? near != NO_WATER && near < DEEP : near >= NORMAL, frame);
    }

    private void mixWater(BufferedImage body, int x, int y, String other, IntPredicate isOther, int frame) {
        TerrainArt.Edge mix = TerrainArt.getEdge("mix_" + other);
        int column = getColumn((dx, dy) -> !isOther.test(getDepth(getName(ground, x + dx, y + dy))));
        if (mix != null && column != TerrainArt.getColumn(ALL_NEIGHBOURS)) {
            Graphics2D g = body.createGraphics();
            g.drawImage(cut(mix.sheet, column * TILE, mix.y + frame % mix.frames * TILE), 0, 0, null);
            g.dispose();
        }
    }

    private static int getDepth(String name) {
        if (name == null) {
            return NO_WATER;
        }
        switch (name) {
            case "tidal_flat":
                return TIDAL;
            case "shallow_water":
            case "reed_shallows":        // reeds stand in shallow water
                return SHALLOW;
            case "water":
            case "waterfall":
                return NORMAL;
            case "deep_water":
                return DEEP;
            default:
                return NO_WATER;
        }
    }

    // ==================== Small helpers ====================

    private int getColumn(NeighbourTest test) {
        int bits = 0;
        for (int i = 0; i < NEAR_X.length; i++) {
            if (test.isSame(NEAR_X[i], NEAR_Y[i])) {
                bits |= 1 << i;
            }
        }
        return TerrainArt.getColumn(bits);
    }

    // A tile without edges. The variant depends on the place, so the ground does not look repeated
    private BufferedImage getFullTile(String name, int x, int y, int frame) {
        TerrainArt art = TerrainArt.get(name);
        if (art.kind.equals("cliff")) {
            return getFullTile(art.top, x, y, frame);
        }
        int variant;
        if (art.kind.equals("blob")) {
            variant = TerrainArt.getColumn(ALL_NEIGHBOURS);
        } else {
            variant = (((x * 73856093) ^ (y * 19349663)) & 0x7fffffff) / 16 % art.variants;
        }
        return cut(art.sheet, art.x + variant * TILE, art.y + frame % art.frames * TILE);
    }

    private static BufferedImage cut(BufferedImage sheet, int x, int y) {
        BufferedImage tile = new BufferedImage(TILE, TILE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = tile.createGraphics();
        g.drawImage(sheet, -x, -y, null);
        g.dispose();
        return tile;
    }

    private static BufferedImage getMissingPicture() {
        BufferedImage tile = new BufferedImage(TILE, TILE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = tile.createGraphics();
        g.setColor(Color.MAGENTA);
        g.fillRect(0, 0, TILE, TILE);
        g.dispose();
        return tile;
    }

    private boolean isInside(int x, int y) {
        return y >= 0 && y < ground.length && x >= 0 && x < ground[y].length;
    }

    // Outside the map, the ground at the border simply goes on
    private static String getName(String[][] layer, int x, int y) {
        if (layer == null || layer.length == 0) {
            return null;
        }
        int row = Math.max(0, Math.min(layer.length - 1, y));
        int column = Math.max(0, Math.min(layer[row].length - 1, x));
        return layer[row][column];
    }

    private static TerrainArt getArt(String[][] layer, int x, int y) {
        String name = getName(layer, x, y);
        return name == null ? null : TerrainArt.get(name);
    }

    private static String getFamily(String[][] layer, int x, int y) {
        TerrainArt art = getArt(layer, x, y);
        return art == null ? null : art.family;
    }
}
