/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: The map screen: the player walks around, talks to people, meets wild Pokémon and trainers

 * Method Descriptions:
 * setMap: Changes the map and places the player on it
 * makeRoomForPlayer: Moves a person away who stands on the cell of the player when the map opens
 * isBlocked: Checks if nobody can walk on a cell (walls, water, people, cars)
 * isBlockedForCar: Checks if somebody or another car is on a cell of the road
 * update: Does one step of the game (60 times a second)
 * arrive: Is called when the player arrives on a new cell: doors, trainers
 * walkThroughGrass: Gives wild Pokémon a chance to appear after every 16 pixels in tall grass
 * interact: Is called when the player presses A: people, signs, items on the ground
 * getMap, getPlayer, getPeople, getCars, getTravel: Return the parts of the map screen
 * setEncountersOn: Turns the wild Pokémon off and on (is only used for testing)

 * The drawing is done by WorldPainter, the battles are started by WorldBattles, and changing the map is done by Travel
 **/


package World;

import java.awt.Graphics2D;
import java.util.ArrayList;

import Inventory.Item;
import MenuView.*;
import Screen.*;


public class WorldScreen extends GameScreen
{

    // -------------------- FIELDS -------------------- //


    private static final int FARTHEST_ROOM = 3; // how far (in cells) a person is moved to make room for the player

    private AreaMap map;
    private PlayerWalker player;
    private ArrayList<MapPerson> people = new ArrayList<MapPerson>();
    private ArrayList<MapCar> cars = new ArrayList<MapCar>();

    private final Travel travel;
    private final WorldBattles battles;
    private final WorldPainter painter;

    private long time = 0;                   // updates since the map screen was opened (for the animations)
    private int grassDistance = 0;           // pixels walked in tall grass since the last chance to meet a wild Pokémon
    private boolean isEncountersOn = true;


    // -------------------- CONSTRUCTORS -------------------- //


    public WorldScreen (GameContext inputGame)
    {
        super(inputGame);
        this.travel = new Travel(inputGame, this);
        this.battles = new WorldBattles(inputGame, this);
        this.painter = new WorldPainter(inputGame, this);
        this.travel.findStart();
    }


    // -------------------- MAP -------------------- //


    public void setMap (AreaMap inputMap, int x, int y, Facing facing)
    {

        boolean isNewMap = this.map == null || !this.map.id.equals(inputMap.id);

        this.map = inputMap;
        this.player = new PlayerWalker(x, y, facing);

        this.people.clear();
        for (AreaMap.PersonData data : inputMap.people) this.people.add(new MapPerson(data, false));

        for (AreaMap.PersonData data : inputMap.trainers)
        {
            MapPerson trainer = new MapPerson(data, true);
            trainer.isDefeated = this.battles.isDefeated(trainer);
            this.people.add(trainer);
        }

        this.cars.clear();
        makeRoomForPlayer();
        addCars();
        savePosition();
        if (isNewMap) this.painter.showTitle(inputMap.indoor ? null : inputMap.title); // rooms have no sign

    }

    // somebody can stand on the cell of the player (for example, after loading a game that was saved there) => move them to the nearest free cell
    private void makeRoomForPlayer ()
    {

        int playerX = this.player.getX();
        int playerY = this.player.getY();
        MapPerson person = getPersonAt(playerX, playerY);

        for (int distance = 1; person != null && distance <= FARTHEST_ROOM; distance++)
        {
            for (int y = playerY - distance; y <= playerY + distance; y++)
            {
                for (int x = playerX - distance; x <= playerX + distance; x++)
                {
                    if (Math.abs(x - playerX) + Math.abs(y - playerY) != distance) continue; // look at the nearest cells first
                    if (isBlocked(x, y) || this.map.getDoor(x, y) != null) continue;
                    person.placeAt(x, y);
                    return;
                }
            }
        }

    }

    // nobody can stand on the place where a car starts => the car starts a little bit farther on its way
    private void addCars ()
    {
        for (AreaMap.CarData data : this.map.cars)
        {
            MapCar car = new MapCar(data);
            car.moveToFreePlace(this);
            this.cars.add(car);
        }
    }

    // copy the position into the game, so that saving works at any time
    private void savePosition ()
    {
        this.game.position.mapId = this.map.id;
        this.game.position.x = this.player.getX();
        this.game.position.y = this.player.getY();
        this.game.position.facing = this.player.getFacing();
    }

    public boolean isBlocked (int x, int y)
    {
        return this.player.isOn(x, y) || isBlockedForPlayer(x, y);
    }

    public boolean isBlockedForPlayer (int x, int y)
    {
        return this.map.isSolid(x, y) || getPersonAt(x, y) != null || getItemAt(x, y) != null || isCarOn(x, y, null);
    }

    public MapPerson getPersonAt (int x, int y)
    {
        for (MapPerson person : this.people) if (person.isOn(x, y)) return person;
        return null;
    }

    public boolean isBlockedForCar (MapCar car, int x, int y)
    {
        return this.player.isOn(x, y) || getPersonAt(x, y) != null || isCarOn(x, y, car);
    }

    // ignored: the car that is asking (null: look at all cars)
    private boolean isCarOn (int x, int y, MapCar ignored)
    {
        for (MapCar car : this.cars) if (car != ignored && car.isOn(x, y)) return true;
        return false;
    }

    // an item on the ground that was not picked up yet
    private AreaMap.GroundItem getItemAt (int x, int y)
    {
        for (AreaMap.GroundItem item : this.map.items) if (item.x == x && item.y == y && !isPickedUp(item)) return item;
        return null;
    }

    public boolean isPickedUp (AreaMap.GroundItem item)
    {
        return this.game.player.getFlags().contains(item.id);
    }


    // -------------------- UPDATE -------------------- //


    @Override
    public void update (Keys keys)
    {

        this.time++;
        this.painter.update();
        this.player.stand();

        // a trainer has seen the player => the player has to wait
        if (this.battles.isTrainerComing())
        {
            this.player.settle();
            this.battles.updateTrainer();
            return;
        }

        for (MapPerson person : this.people) person.update(this);
        for (MapCar car : this.cars) car.update(this);

        if (this.player.isJumping())
        {
            if (!this.player.updateJump()) return;
            savePosition();
            if (arrive()) return;
        }

        // trainers can also turn around and see the player who is standing still
        if (this.battles.lookForPlayer()) return;

        if (keys.isPressed(Button.MENU))
        {
            this.game.screens.open(new PauseMenuScreen(this.game));
            return;
        }

        if (keys.isPressed(Button.A))
        {
            interact();
            return;
        }

        boolean hasArrived = this.player.updateWalking(keys, this);
        savePosition();
        if (hasArrived && arrive()) return;
        walkThroughGrass();

    }

    // return true if something happened
    private boolean arrive ()
    {

        AreaMap.Door door = this.map.getDoor(this.player.getX(), this.player.getY());

        if (door != null)
        {
            this.travel.useDoor(door);
            return true;
        }

        if (this.battles.lookForPlayer()) return true;

        if (this.map.isEncounter(this.player.getX(), this.player.getY())) this.painter.showGrassRustle(this.player.getX(), this.player.getY());
        return false;

    }

    // Only the distance counts, not the cells. So a wild Pokémon also finds a player who walks in small circles or makes very short steps
    private void walkThroughGrass ()
    {

        if (!this.map.isEncounter(this.player.getX(), this.player.getY())) return;

        this.grassDistance += this.player.getLastDistance();
        if (this.grassDistance < Walker.TILE) return;

        this.grassDistance -= Walker.TILE;
        if (this.isEncountersOn) this.battles.rollWildPokemon(this.map.encounterRate);

    }

    private void interact ()
    {

        int x = this.player.getX() + this.player.getFacing().dx;
        int y = this.player.getY() + this.player.getFacing().dy;

        AreaMap.GroundItem item = getItemAt(x, y);

        if (item != null)
        {
            pickUp(item);
            return;
        }

        AreaMap.PlacedObject object = this.map.getObjectAt(x, y);

        // talk to the person behind a counter
        if (object != null && ObjectArt.get(object.name).isCounter() && getPersonAt(x, y) == null)
        {
            MapPerson clerk = getPersonAt(x + this.player.getFacing().dx, y + this.player.getFacing().dy);
            if (clerk != null)
            {
                talkTo(clerk);
                return;
            }
        }

        MapPerson person = getPersonAt(x, y);
        if (person != null) talkTo(person);
        else if (object != null) useObject(object);

    }

    private void pickUp (AreaMap.GroundItem groundItem)
    {

        Item item = this.game.player.getInventory().getItem(groundItem.item);

        this.game.player.getInventory().addItem(groundItem.item, groundItem.amount);
        this.game.player.getFlags().add(groundItem.id);

        String name = PixelFont.clean(item.getName()).trim();
        String amount = groundItem.amount > 1 ? groundItem.amount + "x " : name.matches("[AEIOU].*") ? "an " : "a ";
        this.game.openDialog("{player} found " + amount + name + "!");

    }

    private void talkTo (MapPerson person)
    {

        if (person.isMoving()) return; // wait until the person stands still
        person.setFacing(this.player.getFacing().opposite());

        if (person.isTrainer)
        {
            this.battles.talkToTrainer(person);
            return;
        }

        runAction(person.data.name, person.getText(), person.data.action);

    }

    private void useObject (AreaMap.PlacedObject object)
    {
        ObjectArt art = ObjectArt.get(object.name);
        String[] lines = object.lines != null ? object.lines : art.getLines();
        String action = object.action != null ? object.action : art.getAction();
        runAction(null, lines, action);
    }

    // show the text first, then do the action
    private void runAction (String name, String[] lines, String action)
    {

        Runnable doAction = () ->
        {
            if (action != null) WorldActions.run(action, this.game, name);
        };

        if (lines != null && lines.length > 0) this.game.openDialog(name, lines, doAction);
        else doAction.run();

    }


    // -------------------- DRAW -------------------- //


    @Override
    public void draw (Graphics2D g)
    {
        this.painter.draw(g);
    }


    // -------------------- GETTERS & SETTERS -------------------- //


    public AreaMap getMap ()
    {
        return this.map;
    }

    public PlayerWalker getPlayer ()
    {
        return this.player;
    }

    public ArrayList<MapPerson> getPeople ()
    {
        return this.people;
    }

    public ArrayList<MapCar> getCars ()
    {
        return this.cars;
    }

    public Travel getTravel ()
    {
        return this.travel;
    }

    public WorldBattles getBattles ()
    {
        return this.battles;
    }

    public WorldPainter getPainter ()
    {
        return this.painter;
    }

    public long getTimeMs ()
    {
        return this.time * 1000 / 60;
    }

    public void setEncountersOn (boolean inputIsEncountersOn)
    {
        this.isEncountersOn = inputIsEncountersOn;
    }

}
