/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: PLACEHOLDER. Actions of the maps
 **/


package MenuView;

import Map.PokemonCentre;
import Screen.*;

public class WorldActions
{
    public static boolean run (String action, GameContext game, String personName)
    {
        if (action.equals("heal") || action.equals("nurse")) { PokemonCentre.healParty(game.player); game.openDialog("All your Pokémon have been fully healed!"); return true; }
        if (action.equals("boxes")) { game.screens.open(new BoxesScreen(game)); return true; }
        if (action.equals("bus")) { game.screens.open(new BusScreen(game)); return true; }
        return false;
    }
}
