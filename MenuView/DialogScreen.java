/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: PLACEHOLDER. Text box
 **/


package MenuView;

import java.awt.Graphics2D;
import Screen.*;

public class DialogScreen extends GameScreen
{
    private String speaker; private String[] lines; private Runnable whenDone; private int page = 0;
    public DialogScreen (GameContext game, String speaker, String[] lines, Runnable whenDone) { super(game); this.speaker = speaker; this.lines = lines; this.whenDone = whenDone; }
    @Override public boolean isOverlay () { return true; }
    @Override public void update (Keys keys)
    {
        if (page >= lines.length || keys.isPressed(Button.A) || keys.isPressed(Button.B)) page++;
        if (page >= lines.length) { game.screens.close(); if (whenDone != null) whenDone.run(); }
    }
    @Override public void draw (Graphics2D g)
    {
        if (page >= lines.length) return;
        UiBox.drawBox(g, 4, 184, 312, 52); int y = 196;
        for (String line : PixelFont.wrap((speaker == null ? "" : speaker + ": ") + lines[page], 288)) { PixelFont.draw(g, line, 16, y, UiBox.TEXT); y += PixelFont.LINE; }
    }
}
