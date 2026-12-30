/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class turns the information of a Pokémon into the texts and drawings that several menus need

 * Method Descriptions:
 * name: Returns a name in capital letters, as in the text version ("bulbasaur" => "BULBASAUR")
 * title: Returns a name with only capital first letters ("razor-leaf" => "Razor Leaf")
 * rarity: Returns the rarity as a readable text ("super_rare" => "Super Rare")
 * unlockLevel: Returns when a move is unlocked ("Lv. 17", or "Evolve" for a move that comes with the evolution)
 * expPart: Returns how far the Pokémon is on its way to the next level (0.0 to 1.0)
 * expLeft: Returns the EXP that is missing for the next level
 * drawSmall: Draws the icon, the name, the level and the HP bar on a card
 **/


package MenuView;

import BattleView.PokemonNames;
import java.awt.Color;
import java.awt.Graphics2D;

import Move.Move;
import Pokemon.Pokemon;
import Screen.GameContext;
import Screen.PixelFont;


public class PokemonText
{

    public static final int MAX_LEVEL = 100;
    private static final int EVOLUTION_MOVE = 0;    // level of the moves that a Pokémon learns when it evolves


    // -------------------- TEXTS -------------------- //


    public static String name (Pokemon pokemon)
    {
        return PokemonNames.ofPokemon(pokemon.getName()); // the same names as in the battle
    }

    public static String title (String text)
    {

        String result = "";

        for (String word : text.split("[-_ ]"))
        {
            if (!word.isEmpty()) result += word.substring(0, 1).toUpperCase() + word.substring(1) + " ";
        }

        return result.trim();

    }

    public static String rarity (Pokemon pokemon)
    {
        return title(pokemon.getRarity());
    }

    public static String unlockLevel (Move move)
    {
        if (move.getUnlockedLevel() == EVOLUTION_MOVE) return "Evolve";
        return "Lv. " + move.getUnlockedLevel();
    }


    // -------------------- EXP -------------------- //


    public static double expPart (Pokemon pokemon)
    {

        if (pokemon.getLevel() >= MAX_LEVEL) return 1.0;

        // nextLevelCalculator adds 1 to the level it receives
        double start = pokemon.getGrowthRate().nextLevelCalculator(pokemon.getLevel() - 1);
        double end = pokemon.getGrowthRate().nextLevelCalculator(pokemon.getLevel());

        return Math.max(0, Math.min(1, (pokemon.getExp() - start) / Math.max(1, end - start)));

    }

    public static int expLeft (Pokemon pokemon)
    {
        if (pokemon.getLevel() >= MAX_LEVEL) return 0;
        return Math.max(0, pokemon.getGrowthRate().nextLevelCalculator(pokemon.getLevel()) - pokemon.getExp());
    }


    // -------------------- DRAWING -------------------- //


    // a part of a list: icon on the left, texts on the right (needs 148 x 42 pixels)
    public static void drawSmall (Graphics2D g, GameContext game, Pokemon pokemon, int x, int y, int bounce)
    {

        boolean isFainted = pokemon.getHp() <= 0;
        Color color = isFainted ? UiBox.TEXT_RED : UiBox.TEXT;

        g.drawImage(game.sprites.getIcon(pokemon.getId()), x, y + 4 - bounce, null);

        PixelFont.drawShadow(g, PixelFont.fit(name(pokemon), 106), x + 38, y + 1, color, UiBox.TEXT_SHADOW);
        PixelFont.drawShadow(g, "Lv. " + pokemon.getLevel(), x + 38, y + 14, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);

        String right = isFainted ? "FAINTED" : pokemon.getHp() + "/" + pokemon.getMaxHp();
        PixelFont.drawRight(g, right, x + 142, y + 14, color, UiBox.TEXT_SHADOW);

        PixelFont.draw(g, "HP", x + 38, y + 28, UiBox.TEXT_GREY);
        UiBox.drawHpBar(g, x + 52, y + 29, 90, pokemon.getHp(), pokemon.getMaxHp());

    }

}
