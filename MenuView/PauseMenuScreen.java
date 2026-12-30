/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: PLACEHOLDER. Pause menu
 **/


package MenuView;

import java.awt.Graphics2D;
import Screen.*;

public class PauseMenuScreen extends ChoiceScreen
{
    public PauseMenuScreen (GameContext game) { super(game, "MENU", new String[] {"Party", "Bag", "Save", "Gift code", "Exit"}, (c) -> {
        if (c == 0) game.screens.open(new PartyScreen(game, PartyScreen.MANAGE, (i) -> {}));
        if (c == 1) game.screens.open(new BagScreen(game, null, null));
        if (c == 2) game.screens.open(new SaveScreen(game));
        if (c == 3) game.screens.open(new GiftCodeScreen(game));
        if (c == 4) game.requestExit(); }); }
}
