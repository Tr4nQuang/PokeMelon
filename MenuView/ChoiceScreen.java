/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: PLACEHOLDER. Question with options
 **/


package MenuView;

import java.awt.Graphics2D;
import java.util.function.IntConsumer;
import Screen.*;

public class ChoiceScreen extends GameScreen
{
    private String question; private String[] options; private IntConsumer whenDone; private int choice = 0;
    public ChoiceScreen (GameContext game, String question, String[] options, IntConsumer whenDone) { super(game); this.question = question; this.options = options; this.whenDone = whenDone; }
    @Override public boolean isOverlay () { return true; }
    @Override public void update (Keys keys)
    {
        if (keys.isRepeated(Button.UP)) choice = (choice + options.length - 1) % options.length;
        if (keys.isRepeated(Button.DOWN)) choice = (choice + 1) % options.length;
        if (keys.isPressed(Button.A)) { game.screens.close(); whenDone.accept(choice); }
        else if (keys.isPressed(Button.B)) { game.screens.close(); whenDone.accept(-1); }
    }
    @Override public void draw (Graphics2D g)
    {
        int h = 30 + options.length * 14; UiBox.drawBox(g, 60, 60, 200, h); PixelFont.draw(g, question, 72, 70, UiBox.TEXT);
        for (int i = 0; i < options.length; i++) PixelFont.draw(g, (i == choice ? "> " : "  ") + options[i], 76, 84 + i * 14, UiBox.TEXT);
    }
}
