/**
 * Project: PokeMelon
 * Date: June 2026
 * Description: Acts as the central database for all Pokémon, loading base statistics and move compatibility from JSON files

 * Method Descriptions:
 * Pokedex: Constructor that reads pokemon_dataBase.json to initialize Pokémon and assign moves
 * getSize: Returns the total number of Pokémon currently loaded in the database
 * getPokemon: Retrieves a specific Pokemon object by its unique ID or by its name
 * getPokedex: Returns the full array of all loaded Pokémon objects
 * display: Iterates through the Pokedex array and prints the detailed statistics for every Pokémon
 **/


package Pokemon;
import Engine.JsonLoader;
import Engine.SortingMachine;
import Move.Move;
import Move.Movedex;


public class Pokedex {
    
    // -------------------- FIELDS -------------------- //


    SortingMachine sortingMachine = new SortingMachine();
    private Pokemon[] pokedex = new Pokemon[2000]; // dictionary of pokemon
    private int size = 0;                          // amount of pokemon inside the dictionary

    private static Pokedex shared = null;          // one pokedex for the whole game, because reading the file again and again is slow


    // -------------------- JSON DATA -------------------- //


    // one entry of pokemon_dataBase.json (field names must be the same as the names in the file)
    private static class PokemonData
    {
        int id;
        String name;
        int gen;
        String rarity;

        String type1;
        String type2; // null if the pokemon has only one type

        int hp;
        int atk;
        int dfs;
        int spd;

        double catchRate;
        double baseExp;
        String growthRate;

        int evolutionLevel;   // -1 if the pokemon does not evolve
        String evolutionName; // "none" if the pokemon does not evolve

        LearnableMove[] moves; // every move that the pokemon can learn
    }

    // one entry of the "moves" list inside a pokemon
    private static class LearnableMove
    {
        int id;            // id of the move in move_dataBase.json
        int unlockedLevel; // level to unlock the move
    }


    // -------------------- CONSTRUCTORS -------------------- //


    public Pokedex ()
    {

        // Movedex for assigning moves for each pokemon
        Movedex movedex = new Movedex();

        // read every pokemon from the data base file
        PokemonData[] allPokemon = JsonLoader.load("Data_Base_files/pokemon_dataBase.json", PokemonData[].class);

        if (allPokemon == null) return; // file is missing or broken

        for (PokemonData data : allPokemon)
        {

            // create the pokemon
            Pokemon poke = new Pokemon(data.id, data.name, data.gen, data.rarity, data.type1, data.type2, data.hp, data.atk, data.dfs, data.spd, data.catchRate, data.baseExp, data.growthRate, data.evolutionLevel, data.evolutionName);

            // assign the moves to the pokemon
            for (LearnableMove learnable : data.moves)
            {
                poke.addMoveList(new Move(movedex.getMove(learnable.id), learnable.unlockedLevel));
            }

            // sort move list of pokemon (ascending base on unlocked level)
            sortingMachine.sortUnlockedLevel (poke.getMoveList(), true);

            // put the pokemon into the pokedex
            pokedex[data.id] = poke;
            this.size++;

        }

    }


    // -------------------- GETTERS -------------------- //


    // the pokedex that everyone can use (it is created the first time that somebody needs it)
    public static Pokedex getShared ()
    {
        if (shared == null) shared = new Pokedex();
        return shared;
    }


    // get number of pokemon in pokedex
    public int getSize ()
    {
        return this.size;
    }

    // get a specific pokemon (using id)
    public Pokemon getPokemon (int inputId)
    {
        return this.pokedex[inputId];
    }

    // get a specific pokemon (using name), return null if there is no pokemon with this name
    public Pokemon getPokemon (String inputName)
    {

        for (Pokemon pokemon : this.pokedex)
        {
            if (pokemon != null && pokemon.getName().equalsIgnoreCase(inputName)) return pokemon;
        }

        return null;

    }

    // get list of pokemon
    public Pokemon[] getPokedex ()
    {
        return this.pokedex;
    }


    // -------------------- DISPLAY METHODS -------------------- //


    public void display ()
    {

        for (int i = 0; i < this.pokedex.length; i++)
        {

            Pokemon tmpPokemon = this.pokedex[i];

            if (tmpPokemon != null)
            {
                System.out.println("=========================================");
                System.out.printf("      POKÉDEX: #%03d %s      \n", tmpPokemon.getId(), tmpPokemon.getName().toUpperCase());
                System.out.println("=========================================");
                System.out.println("[ GENERAL INFO ]");
                System.out.printf("Generation : %d\n", tmpPokemon.getGen());
                System.out.printf("Rarity     : %s\n", tmpPokemon.getRarity());
                System.out.printf("Type 1     : %s\n", tmpPokemon.getType1());
                System.out.printf("Type 2     : %s\n", tmpPokemon.getType2());
                System.out.println();
                System.out.println("[ BASE STATS ]");
                System.out.printf("HP         :  %3d  [████      ]\n", tmpPokemon.getHp());
                System.out.printf("Attack     :  %3d  [████      ]\n", tmpPokemon.getAtk());
                System.out.printf("Defense    :  %3d  [████      ]\n", tmpPokemon.getDfs());
                System.out.printf("Speed      :  %3d  [████      ]\n", tmpPokemon.getSpd());
                System.out.printf("Base Total : %d\n", (tmpPokemon.getHp() + tmpPokemon.getAtk() + tmpPokemon.getDfs() + tmpPokemon.getSpd()));
                System.out.println();
                System.out.println("[ TRAINING & SYSTEM ]");
                System.out.printf("Base EXP   : %.1f\n", tmpPokemon.getBaseExp());
                System.out.printf("Catch Rate : %.1f\n", tmpPokemon.getCatchRate());
                System.out.printf("Growth Rate: %s\n", tmpPokemon.getGrowthRate().getRate());
                System.out.println();
                System.out.println("[ EVOLUTION ]");
                System.out.printf("Evolves at : Level %d\n", tmpPokemon.getEvolutionLevel());
                System.out.printf("Evolves to : %s\n", tmpPokemon.getEvolutionName().toUpperCase());
                System.out.println("=========================================\n\n");
            }

        }

    }

}
