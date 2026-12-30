/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Gives the picture of any Pokémon to the rest of the game. This is the only class that other classes need for Pokémon pictures

 * How to use it:
 * BufferedImage picture = PokemonSprites.getFront(pokemon.getId());

 * The answer is always immediate and never null. If the picture is not downloaded yet, a simple creature in the colour of the Pokémon's type is returned,
 * and the real picture replaces it as soon as it arrives. So ask again every time you draw, and do not keep the picture in a field

 * Method Descriptions:
 * getFront: Returns the picture of a Pokémon seen from the front (96 x 96)
 * getBack: Returns the picture of a Pokémon seen from behind (96 x 96)
 * getIcon: Returns a small picture of a Pokémon for lists (32 x 32)
 * isReady: Returns true if the real pictures of a Pokémon are already downloaded
 * getStand: Returns where the lowest part of the Pokémon begins and ends (for its shadow)
 * preload: Downloads the pictures of a Pokémon before they are needed
 * downloadEverything: Slowly downloads all pictures in the background, so the game can be played without internet later
 * getFeet: Returns the lowest row of a picture that is not empty, so that a Pokémon can be placed on the ground
 * getHead: Returns the highest row of a picture that is not empty
 **/


package BattleView;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.*;

import javax.imageio.ImageIO;

import Pokemon.*;


public class PokemonSprites
{

    // -------------------- CONSTANTS -------------------- //


    public static final int SIZE = 96;      // width and height of every picture
    private static final int STAND_ROWS = 14; // rows above the feet that count for the shadow
    public static final int ICON_SIZE = 32; // width and height of every icon

    private static final String FRONT = "front/";
    private static final String BACK = "back/";
    private static final int MAX_LOADED = 300; // pictures to keep in the memory (the oldest one is dropped first)


    // -------------------- FIELDS -------------------- //


    private static SpriteIds spriteIds = new SpriteIds();
    private static SpriteDownloader downloader = new SpriteDownloader();

    private static LinkedHashMap<String, BufferedImage> loaded = new LinkedHashMap<String, BufferedImage>();       // real pictures
    private static HashMap<String, BufferedImage> fallbacks = new HashMap<String, BufferedImage>();                // simple creatures
    private static WeakHashMap<BufferedImage, BufferedImage> icons = new WeakHashMap<BufferedImage, BufferedImage>(); // small version of each picture
    private static WeakHashMap<BufferedImage, Integer> feet = new WeakHashMap<BufferedImage, Integer>();           // lowest row of each picture
    private static WeakHashMap<BufferedImage, Integer> heads = new WeakHashMap<BufferedImage, Integer>();          // highest row of each picture
    private static WeakHashMap<BufferedImage, int[]> stands = new WeakHashMap<BufferedImage, int[]>();          // where the lowest part of each picture begins and ends


    // -------------------- GETTERS -------------------- //


    public static synchronized BufferedImage getFront (int pokemonId)
    {

        BufferedImage picture = load(FRONT + spriteIds.getSpriteId(pokemonId));

        if (picture == null) return getFallback(pokemonId, false);
        return picture;

    }

    public static synchronized BufferedImage getBack (int pokemonId)
    {

        String name = BACK + spriteIds.getSpriteId(pokemonId);
        BufferedImage picture = load(name);

        if (picture != null) return picture;

        // there is no back picture for this pokemon => use the front picture, but looking to the other side
        if (downloader.isMissing(name)) return mirror(getFront(pokemonId));

        return getFallback(pokemonId, true);

    }

    public static synchronized BufferedImage getIcon (int pokemonId)
    {
        return icons.computeIfAbsent(getFront(pokemonId), IconMaker::shrink);
    }

    public static synchronized boolean isReady (int pokemonId)
    {

        int spriteId = spriteIds.getSpriteId(pokemonId);
        return load(FRONT + spriteId) != null && (load(BACK + spriteId) != null || downloader.isMissing(BACK + spriteId));

    }

    public static synchronized int getFeet (BufferedImage picture)
    {
        return feet.computeIfAbsent(picture, key -> findRow(key, SIZE - 1, -1));
    }

    public static synchronized int getHead (BufferedImage picture)
    {
        return heads.computeIfAbsent(picture, key -> findRow(key, 0, 1));
    }

    // the first and last column of the lowest part of the pokemon, which is the part that throws the shadow
    public static synchronized int[] getStand (BufferedImage picture)
    {
        return stands.computeIfAbsent(picture, PokemonSprites::findStand);
    }


    // -------------------- DOWNLOADING -------------------- //


    public static void preload (int pokemonId)
    {
        isReady(pokemonId); // loading a picture that is not downloaded yet also requests it
    }

    public static synchronized void downloadEverything ()
    {

        List<String> names = new ArrayList<String>();

        for (Pokemon pokemon : getPokedex().getPokedex())
        {

            if (pokemon == null) continue;

            for (String side : new String[] {FRONT, BACK})
            {
                String name = side + spriteIds.getSpriteId(pokemon.getId());
                if (!downloader.getCacheFile(name).exists()) names.add(name);
            }

        }

        downloader.requestLater(names);

    }

    public static int getWaitingCount ()
    {
        return downloader.getWaitingCount();
    }


    // -------------------- HELPERS -------------------- //


    // load a picture from the sprite_cache folder. If it is not there => return null and ask to download it
    private static BufferedImage load (String name)
    {

        BufferedImage picture = loaded.get(name);
        if (picture != null) return picture;

        File file = downloader.getCacheFile(name);

        if (!file.exists())
        {
            downloader.request(name);
            return null;
        }

        try
        {
            picture = ImageIO.read(file);
        }
        catch (IOException e)
        {
            picture = null;
        }

        // the file is damaged => delete it and download it again
        if (picture == null)
        {
            file.delete();
            downloader.request(name);
            return null;
        }

        if (loaded.size() >= MAX_LOADED) loaded.remove(loaded.keySet().iterator().next());

        picture = copy(picture, false);
        loaded.put(name, picture);
        return picture;

    }

    private static BufferedImage getFallback (int pokemonId, boolean isBack)
    {

        String name = (isBack ? BACK : FRONT) + pokemonId;

        return fallbacks.computeIfAbsent(name, key -> {
            Pokemon pokemon = getPokedex().getPokemon(pokemonId);
            if (pokemon == null) return FallbackSprite.draw(pokemonId, "normal", isBack);
            return FallbackSprite.draw(pokemonId, pokemon.getType1(), isBack);
        });

    }

    private static BufferedImage mirror (BufferedImage picture)
    {
        return loaded.computeIfAbsent("mirror/" + System.identityHashCode(picture), key -> copy(picture, true));
    }

    // copy a picture into the format that Java draws the fastest
    private static BufferedImage copy (BufferedImage picture, boolean isMirrored)
    {

        BufferedImage result = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = result.createGraphics();

        // every picture is 96 x 96, but if one is ever smaller => put it in the middle, standing at the bottom
        int x = (SIZE - picture.getWidth()) / 2;
        int y = SIZE - picture.getHeight();

        if (isMirrored) g.drawImage(picture, x + picture.getWidth(), y, -picture.getWidth(), picture.getHeight(), null);
        else g.drawImage(picture, x, y, null);

        g.dispose();
        return result;

    }

    // go up (step -1) or down (step 1) until a row that is not empty
    private static int findRow (BufferedImage picture, int start, int step)
    {

        for (int y = start; y >= 0 && y < picture.getHeight(); y += step)
        {
            for (int x = 0; x < picture.getWidth(); x++)
            {
                if ((picture.getRGB(x, y) >>> 24) > 0) return y;
            }
        }

        return start;

    }

    private static int[] findStand (BufferedImage picture)
    {

        int lowest = findRow(picture, SIZE - 1, -1);
        int left = SIZE;
        int right = 0;

        for (int y = Math.max(0, lowest - STAND_ROWS); y <= lowest; y++)
        {
            for (int x = 0; x < picture.getWidth(); x++)
            {
                if ((picture.getRGB(x, y) >>> 24) == 0) continue;
                left = Math.min(left, x);
                right = Math.max(right, x);
            }
        }

        return new int[] {left, right};

    }

    // is only needed for the types of the fallback creatures and for the list of all pokemon
    private static Pokedex getPokedex ()
    {
        return Pokedex.getShared();
    }

}
