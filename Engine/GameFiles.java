/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Knows where the files of the game are

 * There are two ways to start the game:
 * From VS Code or the terminal: everything is in the project folder, also the saved game
 * As the app that friends download: the pictures and the data are inside of the app, but the app may not write there.
 *    So the saved game is in the folder that the computer has for this. It also stays there when a newer version is downloaded

 * Method Descriptions:
 * getGameFile: Returns a file that belongs to the game and is only read (Assets and Data_Base_files)
 * getPlayerFile: Returns a file that the game writes on this computer (the saved game and the downloaded pictures)
 * isApp: Checks if the game was started as the downloaded app
 * findPlayerFolder: Finds the folder for the saved game of the app
 **/


package Engine;

import java.io.File;


public class GameFiles
{

    // -------------------- CONSTANTS -------------------- //


    private static final String APP_NAME = "PokeMelon";

    // the app is started with -Dpokemelon.app=<folder inside of the app> (see packaging/build.sh). It is null in VS Code
    private static final String APP_FOLDER = System.getProperty("pokemelon.app");
    private static final File PLAYER_FOLDER = isApp() ? findPlayerFolder() : null;


    // -------------------- FILES -------------------- //


    // path: for example "Assets/effects/shadow.png"
    public static File getGameFile (String path)
    {
        return isApp() ? new File(APP_FOLDER, path) : new File(path);
    }

    // path: for example "player_save.txt"
    public static File getPlayerFile (String path)
    {
        return isApp() ? new File(PLAYER_FOLDER, path) : new File(path);
    }


    // -------------------- HELPERS -------------------- //


    private static boolean isApp ()
    {
        return APP_FOLDER != null;
    }

    private static File findPlayerFolder ()
    {

        String system = System.getProperty("os.name").toLowerCase();
        String home = System.getProperty("user.home");
        String windowsFolder = System.getenv("APPDATA"); // for example C:\Users\Sam\AppData\Roaming

        File parent = new File(home, ".local/share"); // Linux

        if (system.startsWith("mac")) parent = new File(home, "Library/Application Support");
        else if (system.startsWith("windows")) parent = new File(windowsFolder != null ? windowsFolder : home);

        File folder = new File(parent, APP_NAME);
        folder.mkdirs();
        return folder;

    }

}
