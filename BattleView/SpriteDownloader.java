/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Downloads the Pokémon pictures of PokeAPI (free, no account and no key needed) in the background, so the game never has to wait

 * Every picture is downloaded only once and is kept in the sprite_cache folder (PokeAPI asks for this in its fair use rules)
 * The pictures belong to The Pokémon Company, so sprite_cache is in .gitignore and must never be uploaded to GitHub

 * Method Descriptions:
 * getCacheFile: Returns the file where a picture is kept
 * request: Asks for a picture as soon as possible (is used when the picture is needed on the screen now)
 * requestLater: Asks for a picture when there is nothing more important to download
 * isMissing: Returns true if the server does not have this picture
 * getWaitingCount: Returns how many pictures still have to be downloaded
 * workLoop: Runs in the background thread, and downloads the waiting pictures one by one
 * download: Downloads one picture and puts it into the sprite_cache folder
 **/


package BattleView;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

import javax.imageio.ImageIO;

import Engine.GameFiles;


public class SpriteDownloader
{

    // -------------------- CONSTANTS -------------------- //


    private static final String SERVER = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/";
    private static final String CACHE_FOLDER = "sprite_cache";

    private static final int PAUSE_BETWEEN_DOWNLOADS = 120; // milliseconds, so that the server is not flooded with requests
    private static final int PAUSE_WHEN_OFFLINE = 20000;    // milliseconds to wait before trying again without internet
    private static final int TIMEOUT = 8000;                // milliseconds to wait for an answer from the server


    // -------------------- FIELDS -------------------- //


    private LinkedBlockingDeque<String> waiting = new LinkedBlockingDeque<String>();  // pictures to download, e.g. "back/25" (first one = next one)
    private Set<String> missing = ConcurrentHashMap.newKeySet();                      // pictures that the server does not have
    private boolean isOffline = Boolean.getBoolean("pokemelon.offline");              // for testing: run with -Dpokemelon.offline=true to never download
    private Thread worker = null;


    // -------------------- GETTERS -------------------- //


    // name: "front/25" or "back/25"
    public File getCacheFile (String name)
    {
        return GameFiles.getPlayerFile(CACHE_FOLDER + "/" + name + ".png");
    }

    public boolean isMissing (String name)
    {
        return missing.contains(name);
    }

    public int getWaitingCount ()
    {
        return waiting.size();
    }


    // -------------------- REQUESTS -------------------- //


    // put the picture at the front of the line
    public synchronized void request (String name)
    {

        if (isOffline || isMissing(name) || name.equals(waiting.peekFirst())) return;

        waiting.remove(name);
        waiting.addFirst(name);
        startWorker();

    }

    // put the picture at the end of the line
    public synchronized void requestLater (List<String> names)
    {

        if (isOffline) return;

        waiting.addAll(names);
        startWorker();

    }

    // start the background thread when it is needed for the first time
    private void startWorker ()
    {

        if (worker != null) return;

        worker = new Thread(this::workLoop, "sprite downloader");
        worker.setDaemon(true); // the game can be closed while this thread is still working
        worker.start();

    }


    // -------------------- DOWNLOADING -------------------- //


    private void workLoop ()
    {

        while (true)
        {

            try
            {

                String name = waiting.takeFirst(); // waits here while there is nothing to download
                if (getCacheFile(name).exists() || isMissing(name)) continue;

                try
                {
                    download(name);
                    Thread.sleep(PAUSE_BETWEEN_DOWNLOADS);
                }

                // no internet => try this picture again later
                catch (IOException e)
                {
                    waiting.addLast(name);
                    Thread.sleep(PAUSE_WHEN_OFFLINE);
                }

            }

            catch (InterruptedException e)
            {
                return;
            }

        }

    }

    private void download (String name) throws IOException
    {

        // on the server, the front pictures are in the main folder and the back pictures are in the "back" folder
        String address = SERVER + name.replace("front/", "") + ".png";

        HttpURLConnection connection = (HttpURLConnection) URI.create(address).toURL().openConnection();
        connection.setConnectTimeout(TIMEOUT);
        connection.setReadTimeout(TIMEOUT);

        if (connection.getResponseCode() == HttpURLConnection.HTTP_NOT_FOUND)
        {
            missing.add(name);
            return;
        }

        byte[] data;
        try (InputStream input = connection.getInputStream())
        {
            data = input.readAllBytes();
        }

        // some public Wi-Fi networks answer with a login page => only keep real pictures
        if (ImageIO.read(new ByteArrayInputStream(data)) == null) throw new IOException("not a picture: " + name);

        // write into a temporary file first, so that closing the game now does not leave half a picture
        File file = getCacheFile(name);
        file.getParentFile().mkdirs();
        Path temporary = file.toPath().resolveSibling(file.getName() + ".part");
        Files.write(temporary, data);
        Files.move(temporary, file.toPath(), StandardCopyOption.REPLACE_EXISTING);

    }

}
