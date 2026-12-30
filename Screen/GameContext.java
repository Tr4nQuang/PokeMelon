/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Holds everything that the screens of the 2D game share: the player, the map, the pictures and the pile of screens

 * Method Descriptions:
 * startNewGame: Creates a new player with a name and a starter Pokémon
 * loadGame: Loads the save file. Returns false if it is missing or damaged
 * saveGame: Writes the save file. Returns false if it did not work
 * enterWorld: Fades to the map
 * openDialog: Shows a text box
 * requestExit: Called when the player closes the window. Asks to save first
 * askToSave: Opens the "Save before leaving?" question
 * quit: Closes the game
 **/


package Screen;

import BattleView.PokemonSprites;
import Engine.*;
import Map.GameMap;
import MenuView.*;
import Player.Player;
import Pokemon.Pokedex;
import World.*;


public class GameContext
{

    // -------------------- FIELDS -------------------- //


    // the options of the "Save before leaving?" question
    private static final String[] EXIT_OPTIONS = {"Save and exit", "Exit without saving", "Go back"};
    private static final int EXIT_SAVE = 0;
    private static final int EXIT_WITHOUT_SAVING = 1;

    public final ScreenManager screens = new ScreenManager();
    public final Assets assets = new Assets();
    public final PokemonSprites sprites = new PokemonSprites();

    public final GameMap map = new GameMap();
    public final FileManager fileManager = new FileManager();
    public final SpawningMachine spawner = new SpawningMachine();
    public final Pokedex pokedex = Pokedex.getShared();

    public Player player;                          // null until a game is started or loaded
    public MapState position = new MapState();     // where the player stands
    public WorldScreen world;                      // null until the player is on the map

    private Runnable whenQuit = () -> System.exit(0);
    private GameScreen exitQuestion = null;        // the "Save before leaving?" question, if it is open


    // -------------------- STARTING -------------------- //


    // starterId: 1 (Bulbasaur), 4 (Charmander) or 7 (Squirtle)
    public void startNewGame (String name, int starterId)
    {
        this.player = NewGameEngine.createPlayer(name, starterId, this.map, this.pokedex);
        this.position = new MapState();
    }

    public boolean loadGame ()
    {

        if (!this.fileManager.checkSaveFile()) return false;

        Player loaded = this.fileManager.loadGame(this.map);
        if (loaded == null) return false; // the save file is damaged

        this.player = loaded;
        this.position = MapState.fromText(loaded.getPositionX(), loaded.getPositionY(), loaded.getMapPosition());
        return true;

    }

    public boolean saveGame ()
    {
        if (this.player == null) return false;
        this.player.setPosition(this.position.x, this.position.y, this.position.toText());
        return this.fileManager.saveGame(this.player);
    }

    public void enterWorld ()
    {
        this.screens.fade(() ->
        {
            this.world = new WorldScreen(this);
            this.screens.replaceAll(this.world);
        });
    }


    // -------------------- OPERATIONS -------------------- //


    // speaker: null if nobody is talking | whenDone: what happens after the last page (can be null)
    public void openDialog (String speaker, String[] lines, Runnable whenDone)
    {

        String[] finalLines = new String[lines.length];
        String name = this.player == null ? "" : this.player.getName();

        for (int i = 0; i < lines.length; i++) finalLines[i] = lines[i].replace("{player}", name);

        this.screens.open(new DialogScreen(this, speaker, finalLines, whenDone == null ? () -> {} : whenDone));

    }

    public void openDialog (String line)
    {
        openDialog(null, new String[] {line}, null);
    }

    public void requestExit ()
    {

        // the question is already open (for example, after a double click on the close button)
        if (this.exitQuestion != null && this.screens.contains(this.exitQuestion)) return;

        // not on the map yet => there is nothing to save
        if (this.world == null)
        {
            quit();
            return;
        }

        this.screens.runAfterFade(this::askToSave);

    }

    private void askToSave ()
    {

        this.exitQuestion = new ChoiceScreen(this, "Save before leaving?", EXIT_OPTIONS, (choice) ->
        {
            if (choice == EXIT_SAVE && !saveGame()) openDialog("The game could not be saved!");
            else if (choice == EXIT_SAVE || choice == EXIT_WITHOUT_SAVING) quit();
        });

        this.screens.open(this.exitQuestion);

    }

    public void setWhenQuit (Runnable inputWhenQuit)
    {
        this.whenQuit = inputWhenQuit;
    }

    public void quit ()
    {
        this.whenQuit.run();
    }

}
