package World;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

import Engine.GameFiles;

/**
 * The pictures of one person: 4 rows (down, up, left, right) with 4 walking pictures each.
 */
public class CharacterArt {
    private static final String FOLDER = "Assets/characters/";
    private static final int WIDTH = 16;
    private static final int HEIGHT = 24;
    private static final int TILE = 16;
    private static final int FEET_LIFT = 2;      // people stand a little above the bottom of their cell
    private static final Map<String, CharacterArt> ALL = new HashMap<>();

    private BufferedImage sheet;

    private CharacterArt(String name) {
        File file = GameFiles.getGameFile(FOLDER + name + ".png");
        if (file.exists()) {
            try {
                sheet = ImageIO.read(file);
            } catch (IOException e) {
                System.out.println("Could not load " + file + ": " + e.getMessage());
            }
        }
    }

    public static CharacterArt get(String name) {
        return ALL.computeIfAbsent(String.valueOf(name), CharacterArt::new);
    }

    // screenX, screenY: the top left pixel of the cell the person stands on
    public void draw(Graphics2D g, int screenX, int screenY, int facing, int frame) {
        int top = screenY + TILE - HEIGHT - FEET_LIFT;
        if (sheet == null) {
            g.setColor(Color.MAGENTA);
            g.fillRect(screenX + 3, top + 4, WIDTH - 6, HEIGHT - 4);
            return;
        }
        int x = frame % 4 * WIDTH;
        int y = facing % 4 * HEIGHT;
        g.drawImage(sheet, screenX, top, screenX + WIDTH, top + HEIGHT, x, y, x + WIDTH, y + HEIGHT, null);
    }
}
