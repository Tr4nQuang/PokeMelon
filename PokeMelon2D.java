/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Starts the 2D version of the game. (PokeMelon.java starts the text version. Both use the same rules and the same save file)

 * Method Descriptions:
 * main: Creates the game, opens the title screen and shows the window

 * Where to find things:
 * Screen folder:     the window, the keys, and the pile of screens
 * World folder:      the map, walking, people, trainers and wild grass
 * BattleView folder: the battle screen and the pictures of the Pokémon
 * MenuView folder:   title, menus, dialogs and what happens inside of buildings
 **/


import javax.swing.SwingUtilities;

import BattleView.PokemonSprites;
import MenuView.TitleScreen;
import Screen.*;


class PokeMelon2D
{

    public static void main (String[] args)
    {

        System.setProperty("apple.awt.application.name", "PokeMelon"); // the name in the menu bar of macOS

        // Swing wants everything about windows to happen on its own thread
        SwingUtilities.invokeLater(() ->
        {
            GameContext game = new GameContext();
            game.screens.open(new TitleScreen(game));
            new GameWindow(game).open();
            PokemonSprites.downloadEverything(); // in the background, so that the game can be played without internet later
        });

    }

}
