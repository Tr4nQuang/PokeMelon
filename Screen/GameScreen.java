/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: The parent of every screen in the 2D game (title, map, battle, menus, dialogs)

 * Method Descriptions:
 * onOpen: Called once, when the screen is opened
 * onReturn: Called when the screen above it was closed, so this one is on top again
 * update: Called 60 times a second while the screen is on top. Reads the keys and moves things
 * draw: Paints the screen. The size is always WIDTH x HEIGHT, the window makes it bigger
 * isOverlay: Returns true if the screen below is still visible (for example, a dialog on top of the map)
 **/


package Screen;

import java.awt.Graphics2D;


public abstract class GameScreen
{

    public static final int WIDTH = 320;   // 20 tiles
    public static final int HEIGHT = 240;  // 15 tiles

    protected final GameContext game;


    public GameScreen (GameContext inputGame)
    {
        this.game = inputGame;
    }


    public void onOpen () {}

    public void onReturn () {}

    public abstract void update (Keys keys);

    public abstract void draw (Graphics2D g);

    public boolean isOverlay ()
    {
        return false;
    }

}
