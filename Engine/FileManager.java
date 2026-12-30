/**
 * Project: PokeMelon
 * Date: June 2026
 * Description: This class manages the saving and loading of player data, including inventory, party Pokémon, box storage, and badge progress, to a text file

 * Method Descriptions:
 * writePokemon: Writes individual Pokémon data, including stats and moves, to the file
 * readPokemon: Parses a text line to reconstruct a full Pokémon object
 * parseInt: Converts string tokens to integers, and reports an error if a token is missing or is not a number
 * recoverSave: Uses the temporary file if the save file is missing or damaged
 * isComplete: Checks if a save file can be loaded and was written to the end
 * replaceSave: Puts the temporary file in the place of the save file
 * checkSaveFile: Verifies if a valid save file exists for loading
 * keepDamagedSave: Renames a damaged save file so that a new game cannot overwrite it
 * saveGame: Iterates through all player attributes and writes them to player_save.txt, and returns whether it worked
 * loadGame: Returns the Player of the save file, or null if the file is damaged
 * readPlayer: Reads a save file to instantiate a new Player object with restored state
 **/


package Engine;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import Map.Area;
import Map.GameMap;

import Inventory.Inventory;
import Move.Move;
import Move.Movedex;
import Player.Player;
import Player.Party;
import Player.Boxes;
import Pokemon.Pokedex;
import Pokemon.Pokemon;


public class FileManager {

    // -------------------- FIELDS -------------------- //


    private static final String FLAGS_START = "flags:"; // how the last line of the save file starts

    File saveFile = GameFiles.getPlayerFile("player_save.txt");
    File newFile = GameFiles.getPlayerFile("player_save.txt.tmp"); // a new save is written here first


    // -------------------- HELPERS -------------------- //


    private void writePokemon(BufferedWriter writer, Pokemon p) throws IOException
    {

        writer.write(p.getId() + "," + p.getLevel() + "," + p.getExp() + "," + p.getHp() + ","
            + p.getIvHp() + "," + p.getIvAtk() + "," + p.getIvDfs() + "," + p.getIvSpd());

        Move[] activatedMoves = p.getMoveActivated();
        int activatedCount = 0;
        for (Move m : activatedMoves) if (m != null) activatedCount++;

        writer.write("," + activatedCount);

        for (Move m : activatedMoves)
        {
            if (m != null) writer.write("," + m.getId() + "," + m.getUnlockedLevel() + "," + m.getCurrentPP());
        }

        ArrayList<Move> moveList = p.getMoveList();
        writer.write("," + moveList.size());

        for (Move m : moveList) writer.write("," + m.getId() + "," + m.getUnlockedLevel() + "," + m.getCurrentPP());

        writer.newLine();

    }


    private Pokemon readPokemon(String line, Pokedex pokedex, Movedex movedex)
    {

        String[] token = line.split(",");
        int index = 0;

        int id = parseInt(token[index++]);
        int level = parseInt(token[index++]);
        if (level < 1 || level > 100) throw new NumberFormatException("invalid level");

        int exp = parseInt(token[index++]);
        int hp = parseInt(token[index++]);
        int ivHp = parseInt(token[index++]);
        int ivAtk = parseInt(token[index++]);
        int ivDfs = parseInt(token[index++]);
        int ivSpd = parseInt(token[index++]);

        Pokemon pokemon = new Pokemon(pokedex, id, level, exp, hp, ivHp, ivAtk, ivDfs, ivSpd);

        int activatedCount = parseInt(token[index++]);

        for (int j = 0; j < activatedCount; j++)
        {
            int moveId = parseInt(token[index++]);
            int unlockedLevel = parseInt(token[index++]);
            int currentPP = parseInt(token[index++]);

            Move move = new Move(movedex.getMove(moveId), unlockedLevel);
            move.setCurrentPP(currentPP);
            pokemon.getMoveActivated()[j] = move;
        }

        int moveListCount = parseInt(token[index++]);

        for (int j = 0; j < moveListCount; j++)
        {
            int moveId = parseInt(token[index++]);
            int unlockedLevel = parseInt(token[index++]);
            int currentPP = parseInt(token[index++]);

            Move move = new Move(movedex.getMove(moveId), unlockedLevel);
            move.setCurrentPP(currentPP);
            pokemon.getMoveList().add(move);
        }

        pokemon.updateMoveList(pokedex); // older save files can still have the move list of the form before evolving

        return pokemon;

    }

    // convert from string to int (throw an error if the string is not a number, so loadGame knows that the save file is damaged)
    public int parseInt (String inpuString)
    {
        if (inpuString == null) throw new NumberFormatException("a line is missing");
        return Integer.parseInt(inpuString);
    }


    // -------------------- OPERATIONS -------------------- //


    // The save file is missing or damaged, but a new one was already written completely => use that one
    private void recoverSave()
    {

        if (!newFile.exists() || !isComplete(newFile) || isComplete(saveFile)) return;
        if (saveFile.exists() && keepDamagedSave() == null) return; // never throw away the damaged file

        try
        {
            replaceSave();
        }

        catch (IOException e)
        {
            System.out.println("❌ Error: The saved game could not be recovered!!!");
        }

    }


    private boolean isComplete(File file)
    {

        try
        {
            // every line ends with a line break, so the file is cut off if there is none at the end
            String text = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            if (!text.endsWith("\n")) return false;

            // a save of the 2D version always ends with the line of the flags
            Player player = readPlayer(file, new GameMap());
            return player.getMapPosition().isEmpty() || text.contains("\n" + FLAGS_START);
        }

        // it is missing or damaged
        catch (IOException | RuntimeException e)
        {
            return false;
        }

    }


    // The new file takes the place of the old one in a single step, so there is always one complete save file
    private void replaceSave() throws IOException
    {
        try
        {
            Files.move(newFile.toPath(), saveFile.toPath(), StandardCopyOption.ATOMIC_MOVE);
        }

        // not every disk can do that in a single step
        catch (AtomicMoveNotSupportedException e)
        {
            Files.move(newFile.toPath(), saveFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }


    // check if the save file exists and has data or not
    public boolean checkSaveFile()
    {
        recoverSave();
        return saveFile.exists() && saveFile.length() > 0;
    }


    // rename the damaged save file, so that a new game does not overwrite it. Return the new name (null if it cannot be renamed)
    public String keepDamagedSave()
    {

        // find a name that is not used yet
        int number = 1;
        while (GameFiles.getPlayerFile("player_save_damaged_" + number + ".txt").exists()) number++;

        File damagedFile = GameFiles.getPlayerFile("player_save_damaged_" + number + ".txt");

        if (saveFile.renameTo(damagedFile)) return damagedFile.getName();
        return null;

    }


    // save the Player data to the text file
    public boolean saveGame(Player player)
    {

        // write into another file first, so that the old save is not lost if something goes wrong in the middle
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(newFile), StandardCharsets.UTF_8)))
        {

            // write basic stats
            writer.write(player.getName());
            writer.newLine();
            writer.write(Integer.toString(player.getMoney()));
            writer.newLine();

            // save current location and position
            if (player.getCurrentArea() != null) writer.write(player.getCurrentArea().getName());
            else writer.write("🏡 Kiwi Village");

            writer.newLine();
            writer.write(Integer.toString(player.getPositionX()) + "," + Integer.toString(player.getPositionY()));
            if (!player.getMapPosition().isEmpty()) writer.write("," + player.getMapPosition()); // position in the 2D version
            writer.newLine();

            // save badges as a list that is seperated by comma (indexes 1..8)
            boolean[] badges = player.getBadgeCount();
            
            for (int i = 1; i <= 8; i++)
            {
                writer.write(Boolean.toString(badges[i]));
                if (i < 8) writer.write(",");
            }

            writer.newLine();

            // save inventory counts
            int[] inventoryCounts = player.getInventory().getInventory();

            for (int i = 0; i < inventoryCounts.length; i++)
            {
                writer.write(Integer.toString(inventoryCounts[i]));
                if (i < inventoryCounts.length - 1) writer.write(",");
            }

            writer.newLine();

            // save party
            Pokemon[] partyPokemon = player.getParty().getParty();
            int partySize = 0;

            for (Pokemon p : partyPokemon) if (p != null) partySize++;

            writer.write(Integer.toString(partySize));
            writer.newLine();

            for (Pokemon p : partyPokemon)
            {
                if (p != null) writePokemon(writer, p);
            }

            // Save box list
            ArrayList<Pokemon> boxList = player.getBoxes().getBoxes();
            writer.write(Integer.toString(boxList.size()));
            writer.newLine();

            for (Pokemon p : boxList) writePokemon(writer, p);

            // save the things that can only happen once (2D version). This is always the last line, so a file without it was cut off
            if (!player.getFlags().isEmpty() || !player.getMapPosition().isEmpty())
            {
                writer.write(FLAGS_START + String.join(",", player.getFlags()));
                writer.newLine();
            }

        }

        catch (IOException e)
        {
            System.out.println("❌ Error: The game could not be saved!!!");
            e.printStackTrace();
            return false;
        }

        // everything is written => the new file takes the place of the old one
        try
        {
            replaceSave();
            System.out.println("💾 Game saved successfully!");
            return true;
        }

        catch (IOException e)
        {
            System.out.println("❌ Error: The game could not be saved!!!");
            e.printStackTrace();
            return false;
        }

    }


    // load the Player data from the text file using BufferedReader
    public Player loadGame(GameMap gameMap)
    {

        try
        {
            return readPlayer(saveFile, gameMap);
        }

        // RuntimeException: a damaged file can have wrong numbers, missing lines, or pokemon & moves that do not exist
        catch (IOException | RuntimeException e)
        {
            System.out.println("❌ Error: Save file is corrupted or missing!!!");
            return null;
        }

    }


    private Player readPlayer(File file, GameMap gameMap) throws IOException
    {

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)))
        {

            // read basic stats
            String name = reader.readLine();
            int money = parseInt(reader.readLine());
            String areaName = reader.readLine();

            // read position
            String positionLine = reader.readLine();
            int positionX = 0;
            int positionY = 0;
            String mapPosition = "";

            if (positionLine != null && positionLine.contains(","))
            {
                String[] positionParts = positionLine.split(",", 3); // x, y, and the rest (only if the 2D version saved it)

                positionX = parseInt(positionParts[0]);
                positionY = parseInt(positionParts[1]);
                if (positionParts.length > 2) mapPosition = positionParts[2];
            }

            // read badges
            boolean[] badges = new boolean[9];
            String badgeLine = reader.readLine();

            if (badgeLine != null)
            {
                String[] badgeStrings = badgeLine.split(",");
                int savedBadges = Math.min(badgeStrings.length, 8);

                for (int i = 1; i <= savedBadges; i++) badges[i] = Boolean.parseBoolean(badgeStrings[i - 1]);
            }

            // read inventory
            Inventory inventory = new Inventory();
            String inventoryLine = reader.readLine();

            if (inventoryLine != null)
            {
                String[] inventoryStrings = inventoryLine.split(",");
                int[] inventoryCounts = inventory.getInventory();
                int savedItems = Math.min(inventoryStrings.length, inventoryCounts.length);

                for (int i = 0; i < savedItems; i++) inventoryCounts[i] = Integer.parseInt(inventoryStrings[i]);
            }

            // read party
            Pokedex pokedex = Pokedex.getShared();
            Movedex movedex = new Movedex();
            int partySize = parseInt(reader.readLine());
            if (partySize < 0 || partySize > 6) throw new NumberFormatException("invalid party size");

            ArrayList<Pokemon> partyList = new ArrayList<Pokemon>();

            for (int i = 0; i < partySize; i++)
            {
                String pokemonLine = reader.readLine();
                Pokemon pokemon = readPokemon(pokemonLine, pokedex, movedex);
                partyList.add(pokemon);
            }

            // read boxes
            int boxSize = parseInt(reader.readLine());
            Boxes boxes = new Boxes();

            for (int i = 0; i < boxSize; i++)
            {
                String pokemonLine = reader.readLine();
                Pokemon pokemon = readPokemon(pokemonLine, pokedex, movedex);
                boxes.addPokemon(pokemon);
            }

            Area currentArea = gameMap.getArea(areaName);
            if (currentArea == null) currentArea = gameMap.getArea("🏡 Kiwi Village"); // unknown area => go back to the first area
            Party party = new Party(partyList);
            Player loadedPlayer = new Player(name, party, money, badges, boxes, inventory, currentArea, positionX, positionY);

            loadedPlayer.setPosition(positionX, positionY, mapPosition);

            // read the things that already happened (older save files do not have this line)
            String flagLine = reader.readLine();

            if (flagLine != null && flagLine.startsWith(FLAGS_START))
            {
                for (String flag : flagLine.substring(FLAGS_START.length()).split(","))
                {
                    if (!flag.isEmpty()) loadedPlayer.getFlags().add(flag);
                }
            }

            return loadedPlayer;

        }

    }

}
