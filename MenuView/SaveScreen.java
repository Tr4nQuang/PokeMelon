/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class shows what will be saved, asks the player, and writes the save file

 * Method Descriptions:
 * onOpen: Asks the question
 * save: Writes the save file and tells the player if it worked
 **/


package MenuView;

import java.awt.Graphics2D;

import Player.Player;
import Screen.GameContext;
import Screen.GameScreen;
import Screen.Keys;
import Screen.PixelFont;


public class SaveScreen extends GameScreen
{

    public static final String FAILED = "The game could not be saved! Check the folder of the game.";


    public SaveScreen (GameContext game)
    {
        super(game);
    }


    // -------------------- GAME LOOP -------------------- //


    @Override
    public boolean isOverlay ()
    {
        return true;
    }

    @Override
    public void onOpen ()
    {
        game.screens.open(new ChoiceScreen(game, "Do you want to save the game?", ChoiceScreen.YES_NO, answer ->
        {
            if (answer == ChoiceScreen.YES) save();
            else game.screens.close();
        }));
    }

    @Override
    public void update (Keys keys)
    {
        game.screens.close(); // the question and the message are done
    }

    private void save ()
    {
        String message = game.saveGame() ? "{player} saved the game!" : FAILED;
        game.screens.open(new DialogScreen(game, null, new String[] {message}, () -> game.screens.closeTo(game.world)));
    }


    // -------------------- DRAWING -------------------- //


    private void drawPair (Graphics2D g, String label, String value, int y)
    {
        PixelFont.drawShadow(g, label, 18, y, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);
        PixelFont.drawRight(g, PixelFont.fit(value, 104), 174, y, UiBox.TEXT, UiBox.TEXT_SHADOW);
    }

    @Override
    public void draw (Graphics2D g)
    {

        Player player = game.player;
        int badges = 0;
        for (boolean badge : player.getBadgeCount()) if (badge) badges++;

        // the same box covers the information box of the pause menu
        UiBox.drawBox(g, 6, 6, 180, 96);
        drawPair(g, "Name", PixelFont.clean(player.getName()), 17);
        drawPair(g, "Area", player.getCurrentArea() == null ? "Unknown" : PixelFont.clean(player.getCurrentArea().getName()), 33);
        drawPair(g, "PokéCoins", TrainerCardScreen.number(player.getMoney()), 49);
        drawPair(g, "Pokémon", "" + (player.getParty().getSize() + player.getBoxes().getSize()), 65);
        drawPair(g, "Badges", badges + " of 8", 81);

    }

}
