/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Knows which picture number belongs to each Pokémon

 * Most Pokémon use the picture with the same number as their id (e.g. 25 for Pikachu)
 * Some Pokémon in pokemon_dataBase.json have the types and stats of a regional form, e.g. Rattata is dark/normal, which is the Alolan Rattata
 * sprite_dataBase.json lists the picture numbers of these forms, so that the picture always matches the types

 * Method Descriptions:
 * SpriteIds: Constructor that reads sprite_dataBase.json
 * getSpriteId: Returns the picture number of a Pokémon id
 **/


package BattleView;

import java.util.HashMap;

import Engine.JsonLoader;


public class SpriteIds
{

    // -------------------- FIELDS -------------------- //


    private HashMap<Integer, Integer> formPictures = new HashMap<Integer, Integer>(); // pokemon id -> picture number (only for the forms)


    // -------------------- JSON DATA -------------------- //


    // one entry of sprite_dataBase.json (field names must be the same as the names in the file)
    private static class SpriteData
    {
        int id;       // id of the pokemon in pokemon_dataBase.json
        int spriteId; // number of its picture
    }


    // -------------------- CONSTRUCTORS -------------------- //


    public SpriteIds ()
    {

        SpriteData[] forms = JsonLoader.load("Data_Base_files/sprite_dataBase.json", SpriteData[].class);
        if (forms == null) return; // file is missing or broken => every pokemon uses its own id

        for (SpriteData data : forms) formPictures.put(data.id, data.spriteId);

    }


    // -------------------- GETTERS -------------------- //


    public int getSpriteId (int pokemonId)
    {
        return formPictures.getOrDefault(pokemonId, pokemonId);
    }

}
