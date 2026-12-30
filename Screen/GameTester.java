/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Plays the 2D game without a window, by following a list of commands, and saves pictures of the screen. Only for testing

 * How to use it (run it in a copy of the project folder, because it can write player_save.txt):
 * java -cp "lib/*:bin" Screen.GameTester <output folder> "newgame James 4; hold RIGHT 60; press A; shot test"

 * Commands:
 * title | newgame <name> <1, 4 or 7> | load | save | goto <map> [x y] | press <BUTTON> [times] | hold <BUTTON> <updates> | type <text> | wait <updates>
 * shot <name> | map <name> | wild <pokemon id> <level> [now] (now: does not wait for the flashes) | trainer | gift | hurt | faint | nopp (the first move has no PP) | level <n> | add <pokemon id> <level>
 * random <updates> <seed> (presses random buttons, sometimes closes the window, prints how long each screen was open, and warns if one never closes)
 * fight (presses A until the battle or the dialog is over; walk and exit do this by themselves)
 * walk <x> <y> (finds the way and walks there) | exit <north, south, west or east> (walks out of the area)
 * closewindow (the same as a click on the close button of the window)
 * download <milliseconds> (really waits, so that the pictures of the Pokemon can be downloaded)
 * speed <updates> (prints how long it takes to update and draw the screen)
 * open <party, bag, boxes, bus, save, gift, pause> | encounters <on, off> | heal | state

 * Method Descriptions:
 * main: Reads the commands and runs them one after another
 * run: Runs one command
 * tick: Does some updates of the game
 * shot: Saves the screen as a PNG file (3x bigger)
 **/


package Screen;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;

import javax.imageio.ImageIO;

import MenuView.*;
import Pokemon.Pokemon;
import World.*;


public class GameTester
{

    // -------------------- FIELDS -------------------- //


    private static final int SCALE = 3;
    private static final int PRESS_TIME = 3;     // updates that a button is held by "press"
    private static final int PAUSE_TIME = 6;     // updates after "press"
    private static final int CLOSE_CHANCE = 60;   // "random" closes the window about once in this many button presses
    private static final int STUCK_TIME = 20000; // updates on the same screen, until "random" says that it is stuck
    private static final int FADE_LIMIT = 200;   // updates to wait for a fade to end

    private final GameContext game = new GameContext();
    private final Keys keys = new Keys();
    private final File folder;
    private boolean isOver = false;


    // -------------------- MAIN -------------------- //


    public static void main (String[] args) throws IOException
    {

        if (args.length < 2)
        {
            System.out.println("Usage: GameTester <output folder> \"command; command; ...\"");
            return;
        }

        GameTester tester = new GameTester(new File(args[0]));

        for (String command : args[1].split("[;\n]"))
        {
            if (command.trim().isEmpty() || tester.isOver) continue;
            tester.run(command.trim().split("\\s+"));
        }

        System.out.println(tester.isOver ? "The game was closed" : "Done");
        System.exit(0); // pictures can still be downloading in the background

    }

    private GameTester (File inputFolder)
    {
        this.folder = inputFolder;
        this.folder.mkdirs();
        this.game.setWhenQuit(() -> this.isOver = true);
        this.game.screens.open(new TitleScreen(this.game));
    }


    // -------------------- COMMANDS -------------------- //


    private void run (String[] words) throws IOException
    {

        String command = words[0];

        // some species are not in the data base
        if ((command.equals("wild") || command.equals("add")) && this.game.pokedex.getPokemon(Integer.parseInt(words[1])) == null)
        {
            System.out.println("There is no Pokemon with the id " + words[1]);
            return;
        }

        if (command.equals("title")) this.game.screens.replaceAll(new TitleScreen(this.game));

        else if (command.equals("newgame"))
        {
            this.game.startNewGame(words[1], Integer.parseInt(words[2]));
            enterWorld();
        }

        else if (command.equals("load"))
        {
            System.out.println("load: " + this.game.loadGame());
            enterWorld();
        }

        else if (command.equals("save")) System.out.println("save: " + this.game.saveGame());

        else if (command.equals("goto"))
        {
            AreaMap map = AreaMap.load(words[1]);
            int x = words.length > 3 ? Integer.parseInt(words[2]) : map.spawn.x;
            int y = words.length > 3 ? Integer.parseInt(words[3]) : map.spawn.y;
            if (map.area != null && this.game.map.getArea(map.area) != null) this.game.player.setCurrentArea(this.game.map.getArea(map.area));
            this.game.world.setMap(map, x, y, Facing.fromName(map.spawn.facing));
        }

        else if (command.equals("press"))
        {
            int times = words.length > 2 ? Integer.parseInt(words[2]) : 1;

            for (int i = 0; i < times; i++)
            {
                this.keys.press(Button.valueOf(words[1]));
                tick(PRESS_TIME);
                this.keys.release(Button.valueOf(words[1]));
                tick(PAUSE_TIME);
            }
        }

        else if (command.equals("hold"))
        {
            this.keys.press(Button.valueOf(words[1]));
            tick(Integer.parseInt(words[2]));
            this.keys.release(Button.valueOf(words[1]));
            tick(1);
        }

        else if (command.equals("type"))
        {
            for (char c : words[1].toCharArray())
            {
                this.keys.type(String.valueOf(c));
                tick(2);
            }
        }

        else if (command.equals("wait")) tick(Integer.parseInt(words[1]));
        else if (command.equals("random")) playRandom(Integer.parseInt(words[1]), Long.parseLong(words[2]));
        else if (command.equals("closewindow")) this.game.requestExit();
        else if (command.equals("speed")) measureSpeed(Integer.parseInt(words[1]));
        else if (command.equals("walk")) walkTo(Integer.parseInt(words[1]), Integer.parseInt(words[2]));
        else if (command.equals("fight")) fight();
        else if (command.equals("exit")) walkOut(words[1]);
        else if (command.equals("download")) waitForDownloads(Integer.parseInt(words[1]));
        else if (command.equals("shot")) shot(words[1]);
        else if (command.equals("map")) ImageIO.write(this.game.world.getPainter().drawWholeMap(), "png", new File(this.folder, words[1] + ".png"));
        else if (command.equals("encounters")) this.game.world.setEncountersOn(words[1].equals("on"));
        else if (command.equals("state")) printState();
        else if (command.equals("heal")) Map.PokemonCentre.healParty(this.game.player);

        else if (command.equals("wild"))
        {
            this.game.world.getBattles().startWildBattle(new Pokemon(this.game.pokedex, Integer.parseInt(words[1]), Integer.parseInt(words[2])));
            if (words.length < 4) waitForFade();
        }

        else if (command.equals("trainer"))
        {
            AreaMap.PersonData data = new AreaMap.PersonData();
            data.id = "tester";
            data.name = "Henry Pineapple";
            data.sprite = "bug_catcher";
            this.game.world.getBattles().startTrainerBattle(new MapPerson(data, true));
            waitForFade();
        }

        else if (command.equals("gift")) for (int i = 1; i <= 15; i++) this.game.player.getInventory().addItem(i, 20);

        else if (command.equals("hurt") || command.equals("faint"))
        {
            for (Pokemon pokemon : this.game.player.getParty().getParty())
            {
                if (pokemon != null) pokemon.setHp(command.equals("hurt") ? Math.max(1, pokemon.getMaxHp() / 4) : 0);
            }
        }

        else if (command.equals("nopp")) this.game.player.getParty().getPokemon(0).getMoveActivated()[0].setCurrentPP(0);

        // a new pokemon with the same id, so that it also has the right moves
        else if (command.equals("level"))
        {
            Pokemon old = this.game.player.getParty().getPokemon(0);
            this.game.player.getParty().getParty()[0] = new Pokemon(this.game.pokedex, old.getId(), Integer.parseInt(words[1]));
        }

        else if (command.equals("add"))
        {
            Pokemon pokemon = new Pokemon(this.game.pokedex, Integer.parseInt(words[1]), Integer.parseInt(words[2]));
            if (this.game.player.getParty().isFull()) this.game.player.getBoxes().addPokemon(pokemon);
            else this.game.player.getParty().addPokemon(pokemon);
        }

        else if (command.equals("open"))
        {
            GameScreen screen = null;
            if (words[1].equals("party")) screen = new PartyScreen(this.game, PartyScreen.MANAGE, (index) -> {});
            if (words[1].equals("bag")) screen = new BagScreen(this.game, null, null);
            if (words[1].equals("boxes")) screen = new BoxesScreen(this.game);
            if (words[1].equals("bus")) screen = new BusScreen(this.game);
            if (words[1].equals("save")) screen = new SaveScreen(this.game);
            if (words[1].equals("gift")) screen = new GiftCodeScreen(this.game);
            if (words[1].equals("pause")) screen = new PauseMenuScreen(this.game);
            this.game.screens.open(screen);
            tick(2);
        }

        else System.out.println("Unknown command: " + command);

    }

    private void enterWorld ()
    {
        this.game.enterWorld();
        waitForFade();
    }

    private void waitForFade ()
    {
        for (int i = 0; i < FADE_LIMIT && this.game.screens.isFading(); i++) tick(1);
        tick(16); // fade in
    }

    // draws after every update too, so that a bug in a draw method is also found
    private void tick (int updates)
    {
        for (int i = 0; i < updates && !this.isOver; i++)
        {
            this.game.screens.update(this.keys);
            this.keys.endUpdate();
            drawScreen();
        }
    }

    // the player can also stand between 2 cells
    private static boolean isOnWholeCell (PlayerWalker player)
    {
        return player.getPixelX() % Walker.TILE == 0 && player.getPixelY() % Walker.TILE == 0;
    }

    // walk step by step, until the player arrives or something else happens (a door, a trainer, a wild Pokemon)
    private boolean walkTo (int goalX, int goalY)
    {

        WorldScreen world = this.game.world;
        AreaMap map = world.getMap();

        for (int tries = 0; tries < 1000; tries++)
        {

            PlayerWalker player = world.getPlayer();
            if (player.getX() == goalX && player.getY() == goalY && !player.isMoving()) return true;

            Facing next = PathWalker.findNextStep(world, goalX, goalY);
            if (next != null)
            {
                int startX = player.getX();
                int startY = player.getY();
                this.keys.press(next.button);
                for (int i = 0; i < 40 && (player.getX() == startX && player.getY() == startY || !isOnWholeCell(player)); i++) tick(1);
                this.keys.release(next.button);
            }
            tick(next == null ? 30 : 1); // no way: somebody can be in the way, wait until they walk on

            // a trainer or a wild Pokemon is in the way => fight
            if (this.game.screens.getTop() != world || this.game.screens.isFading() || world.getBattles().isTrainerComing())
            {
                fight();
                if (world.getMap() != map || this.game.world != world) break;
            }

        }

        if (world.getMap() == map) System.out.println("walk: there is no way to (" + goalX + ", " + goalY + ")");
        else System.out.println("walk: arrived on another map: " + this.game.position.mapId);
        return false;

    }

    // press A until the player can walk again
    private void fight ()
    {

        int presses = 0;

        while (this.game.screens.getTop() != this.game.world || this.game.screens.isFading() || this.game.world.getBattles().isTrainerComing())
        {
            // sometimes move the cursor, because a move can have no PP left
            Button button = presses % 60 == 58 ? Button.RIGHT : presses % 60 == 59 && presses % 120 > 60 ? Button.DOWN : Button.A;
            this.keys.press(button);
            tick(PRESS_TIME);
            this.keys.release(button);
            tick(PAUSE_TIME);

            if (++presses > 5000)
            {
                System.out.println("fight: stuck on " + this.game.screens.getTop().getClass().getSimpleName());
                printState();
                try { shot("stuck"); } catch (IOException e) { e.printStackTrace(); }
                System.exit(1);
            }
        }

        tick(16); // fade in
        System.out.println("fight: over after " + presses + " presses");

    }

    private void walkOut (String side)
    {

        AreaMap map = this.game.world.getMap();

        for (AreaMap.Exit exit : map.exits)
        {
            if (!exit.side.equals(side)) continue;

            int middle = (exit.from + exit.to) / 2;
            int x = side.equals("west") ? 0 : side.equals("east") ? map.width - 1 : middle;
            int y = side.equals("north") ? 0 : side.equals("south") ? map.height - 1 : middle;
            if (!walkTo(x, y)) return;

            for (Facing facing : Facing.values())
            {
                if (!facing.side.equals(side)) continue;
                this.keys.press(facing.button);
                tick(10);
                this.keys.release(facing.button);
            }
            waitForFade();
            return;
        }

        System.out.println("exit: there is no exit in the " + side);

    }

    private void waitForDownloads (int milliseconds)
    {
        try
        {
            Thread.sleep(milliseconds);
        }

        catch (InterruptedException e)
        {
            return;
        }
    }

    // hold a random button for a random time, again and again
    private void playRandom (int updates, long seed)
    {

        java.util.Random random = new java.util.Random(seed);
        Button[] buttons = Button.values();
        java.util.TreeMap<String, Integer> visits = new java.util.TreeMap<String, Integer>();

        int restarts = 0;
        GameScreen lowest = null; // the screen on top of the map
        int timeOnScreen = 0;

        for (int done = 0; done < updates;)
        {

            // walk and press A more often than the other buttons, otherwise the game never gets far
            int luck = random.nextInt(100);
            Button button = luck < 50 ? buttons[random.nextInt(4)] : luck < 85 ? Button.A : buttons[random.nextInt(buttons.length)];
            int time = button.ordinal() < 4 ? 1 + random.nextInt(70) : 1 + random.nextInt(4);

            this.keys.press(button);
            if (random.nextInt(20) == 0) this.keys.type("" + (char) (32 + random.nextInt(95)));
            tick(time);
            this.keys.release(button);
            if (random.nextInt(CLOSE_CHANCE) == 0 || (this.game.screens.isFading() && random.nextInt(4) == 0)) this.game.requestExit();
            tick(1);
            done += time + 1;

            // the random player has chosen to exit => start again
            if (this.isOver)
            {
                this.isOver = false;
                restarts++;
                if (!this.game.loadGame()) this.game.startNewGame("Random", 1);
                enterWorld();
            }

            // a screen that never closes, whatever the player presses, is a bug
            GameScreen now = this.game.screens.getAbove(this.game.world);
            timeOnScreen = now == lowest && now != null ? timeOnScreen + time + 1 : 0;
            lowest = now;

            if (timeOnScreen > STUCK_TIME)
            {
                System.out.println("random " + seed + ": STUCK on " + now.getClass().getSimpleName());
                return;
            }

            String place = this.game.screens.getTop().getClass().getSimpleName();
            if (place.equals("WorldScreen")) place += " " + this.game.position.mapId;
            visits.merge(place, time + 1, Integer::sum);

        }

        System.out.println("random " + seed + ": " + visits + " | closed and started again: " + restarts);

    }

    // print the average and the slowest times (the slowest 1% are left out)
    private void measureSpeed (int updates)
    {

        long[] times = new long[updates];
        long total = 0;

        for (int i = 0; i < updates; i++)
        {
            long start = System.nanoTime();
            tick(1);
            times[i] = System.nanoTime() - start;
            total += times[i];
        }

        java.util.Arrays.sort(times);
        System.out.printf("speed: average %.2f ms, 99%% faster than %.2f ms\n", total / 1e6 / updates, times[updates * 99 / 100] / 1e6);

    }

    private BufferedImage drawScreen ()
    {
        BufferedImage picture = new BufferedImage(GameScreen.WIDTH, GameScreen.HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = picture.createGraphics();
        this.game.screens.draw(g);
        g.dispose();
        return picture;
    }

    private void shot (String name) throws IOException
    {
        BufferedImage big = new BufferedImage(GameScreen.WIDTH * SCALE, GameScreen.HEIGHT * SCALE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = big.createGraphics();
        g.drawImage(drawScreen(), 0, 0, big.getWidth(), big.getHeight(), null);
        g.dispose();
        ImageIO.write(big, "png", new File(this.folder, name + ".png"));
    }

    private void printState ()
    {

        MapState position = this.game.position;
        String area = this.game.player == null ? "-" : this.game.player.getCurrentArea().getName();

        System.out.println("map " + position.mapId + " (" + position.x + ", " + position.y + ") " + position.facing + " | area " + area
            + " | back " + position.backMap + " (" + position.backX + ", " + position.backY + ") | screen " + this.game.screens.getTop().getClass().getSimpleName());

        if (this.game.player == null) return;

        for (Pokemon pokemon : this.game.player.getParty().getParty())
        {
            if (pokemon != null) System.out.println("  " + pokemon.getName() + " Lv" + pokemon.getLevel() + " HP " + pokemon.getHp() + "/" + pokemon.getMaxHp() + " EXP " + pokemon.getExp());
        }

    }

}
