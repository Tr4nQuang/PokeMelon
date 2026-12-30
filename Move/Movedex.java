/**
 * Project: PokeMelon
 * Date: June 2026
 * Description: Acts as the central database for all combat moves, loading move data from a JSON file and storing them in an accessible array

 * Method Descriptions:
 * Movedex: Constructor that reads move_dataBase.json and populates the movedex array
 * getSize: Returns the total number of moves currently stored in the database
 * getMove: Retrieves a specific Move object by its unique ID
 * getMovedex: Returns the full array of all loaded moves
 **/


package Move;

import Engine.JsonLoader;

public class Movedex
{

    // -------------------- FIELDS -------------------- //

    private Move[] movedex = new Move [1000];   // dictionary of all moves in the game (using index as move id)
    private int size = 0;                       // amount of move in the movedex


    // -------------------- JSON DATA -------------------- //


    // one entry of move_dataBase.json (field names must be the same as the names in the file)
    private static class MoveData
    {
        int id;
        String name;
        String type;     // type of skill
        int power;       // damage of skill
        int maxPP;       // limit usage of skill
        double accuracy; // percent that skill will hit enemy (null in the file = the move has no accuracy value => stays 0)
    }


    // -------------------- CONSTRUCTORS -------------------- //


    public Movedex ()
    {

        // read every move from the data base file
        MoveData[] moves = JsonLoader.load("Data_Base_files/move_dataBase.json", MoveData[].class);

        if (moves == null) return; // file is missing or broken

        // create each move and put it into the movedex
        for (MoveData data : moves)
        {
            movedex[data.id] = new Move(data.id, data.name, data.type, data.power, data.maxPP, data.accuracy);
            this.size++;
        }

    }


    // -------------------- GETTERS -------------------- //


    // get number of move in movedex
    public int getSize ()
    {
        return this.size;
    }

    // get a specific move (using id)
    public Move getMove (int inputId)
    {
        return this.movedex[inputId];
    }

    // get list of moves
    public Move[] getMovedex ()
    {
        return this.movedex;
    }

}
