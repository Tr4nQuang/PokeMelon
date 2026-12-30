/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Writes the names of the data base the way they are written in the games, e.g. "mr-rime" becomes "MR. RIME"

 * Method Descriptions:
 * ofPokemon: Returns the name of a Pokémon in capital letters
 * ofMove: Returns the name of a move, e.g. "karate-chop" becomes "Karate Chop"
 **/


package BattleView;

import java.util.HashMap;
import java.util.Map;

import Move.Move;


public class PokemonNames
{

    // names that are not simply the data base name in capital letters
    private static final Map<String, String> SPECIAL_NAMES = createSpecialNames();


    private static Map<String, String> createSpecialNames ()
    {

        Map<String, String> names = new HashMap<String, String>();

        names.put("nidoran-f", "NIDORAN (F)");
        names.put("nidoran-m", "NIDORAN (M)");
        names.put("galarian-weezing", "WEEZING");
        names.put("sirfetchd", "SIRFETCH'D");
        names.put("farfetchd", "FARFETCH'D");
        names.put("mr-mime", "MR. MIME");
        names.put("mr-rime", "MR. RIME");
        names.put("mime-jr", "MIME JR.");
        names.put("type-null", "TYPE: NULL");
        names.put("tapu-koko", "TAPU KOKO");
        names.put("tapu-lele", "TAPU LELE");
        names.put("tapu-bulu", "TAPU BULU");
        names.put("tapu-fini", "TAPU FINI");

        return names;

    }

    public static String ofPokemon (String name)
    {
        return SPECIAL_NAMES.getOrDefault(name, name.toUpperCase());
    }

    public static String ofMove (Move move)
    {

        String result = "";

        for (String word : move.getName().split("-"))
        {
            if (word.isEmpty()) continue;
            result += (result.isEmpty() ? "" : " ") + word.substring(0, 1).toUpperCase() + word.substring(1);
        }

        return result;

    }

}
