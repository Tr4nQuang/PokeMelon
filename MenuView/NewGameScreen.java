/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: PLACEHOLDER. New game
 **/


package MenuView;

import java.awt.Graphics2D;
import Screen.*;

public class NewGameScreen extends GameScreen
{
    public NewGameScreen (GameContext game) { super(game); }
    @Override public void update (Keys keys) { game.startNewGame("James", 4); game.enterWorld(); }
    @Override public void draw (Graphics2D g) {}
}
