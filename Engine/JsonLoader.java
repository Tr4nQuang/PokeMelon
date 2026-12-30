package Engine;

import java.io.*;
import java.nio.charset.StandardCharsets;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;


// reads a JSON data base file and turns it into an array of Java objects
// every data base class (Itemdex, Movedex, Pokedex, GameMap) uses this, so the file reading code is written only once
public class JsonLoader
{

    // fileName:  path of the JSON file, e.g. "Data_Base_files/item_dataBase.json"
    // arrayType: what each entry of the file should become, e.g. ItemData[].class
    //
    // <T> is a "generic": T stands for whatever type the caller asks for
    // => asking for ItemData[].class returns an ItemData[], asking for MoveData[].class returns a MoveData[]
    //
    // return null if the file is missing or cannot be read
    public static <T> T[] load (String fileName, Class<T[]> arrayType)
    {

        File file = GameFiles.getGameFile(fileName);

        // check if file exists or not
        if (!file.exists())
        {
            System.out.println (file.getName() + " does not exist!");
            return null;
        }

        // UTF-8 is needed to read the emojis correctly on every computer
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))
        {
            // Gson matches each name in the JSON file with the field that has the same name in the Java class
            return new Gson().fromJson(reader, arrayType);
        }

        // catch any IO errors, or a mistake in the JSON file (e.g. a missing comma)
        catch (IOException | JsonParseException e)
        {
            System.out.println (file.getName() + " cannot be read!");
            e.printStackTrace();
            return null;
        }

    }

}
