/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Starts the battles on the map (wild Pokémon and trainers), and decides what happens after them

 * Method Descriptions:
 * rollWildPokemon: Decides by luck if a wild Pokémon appears. Returns true if a battle starts
 * startWildBattle: Starts a battle against a wild Pokémon
 * lookForPlayer: Checks if a trainer can see the player. Returns true if a trainer comes over
 * updateTrainer: Lets the trainer notice the player, walk over and talk
 * talkToTrainer: Is called when the player talks to a trainer
 * startTrainerBattle: Starts a battle against a trainer with a random party (same rule as in the text version)
 * isDefeated: Checks if a trainer has already lost since the game was started
 **/


package World;

import java.util.*;

import BattleView.BattleScreen;
import Engine.Battle;
import Engine.BattleResult;
import MenuView.ChoiceScreen;
import Menu.BattleMenu;
import Player.*;
import Pokemon.Pokemon;
import Screen.GameContext;


public class WorldBattles
{

    // -------------------- FIELDS -------------------- //


    private static final int EXCLAIM_TIME = 45; // updates that the "!" is shown
    private static final int SAFE_STEPS = 4;    // steps in the grass without a wild Pokémon after a battle

    private final GameContext game;
    private final WorldScreen world;
    private final Random random = new Random();

    private static HashSet<String> defeatedTrainers = new HashSet<String>(); // ids of the trainers that lost (it is not saved)

    private MapPerson comingTrainer = null; // the trainer who has seen the player
    private int exclaimTime = 0;
    private int safeSteps = SAFE_STEPS;


    // -------------------- CONSTRUCTORS -------------------- //


    public WorldBattles (GameContext inputGame, WorldScreen inputWorld)
    {
        this.game = inputGame;
        this.world = inputWorld;
    }


    // -------------------- WILD POKEMON -------------------- //


    // rate: the chance in %
    public boolean rollWildPokemon (int rate)
    {

        // the first steps after a battle are always safe
        if (this.safeSteps > 0)
        {
            this.safeSteps--;
            return false;
        }

        if (this.random.nextInt(100) >= rate) return false;
        if (this.game.player.getLeadPokemon() == null) return false; // nobody can fight

        startWildBattle(this.game.spawner.spawnPokemon(this.game.player, true));
        return true;

    }

    public void startWildBattle (Pokemon wildPokemon)
    {
        ArrayList<Pokemon> team = new ArrayList<Pokemon>();
        team.add(wildPokemon);
        startBattle(new Battle(this.game.player, new Trainer("Wild", new Party(team)), true), null);
    }


    // -------------------- TRAINERS -------------------- //


    public boolean lookForPlayer ()
    {

        if (this.game.player.getLeadPokemon() == null) return false;

        for (MapPerson person : this.world.getPeople())
        {
            if (person.canSee(this.world, this.world.getPlayer().getX(), this.world.getPlayer().getY()))
            {
                this.comingTrainer = person;
                this.exclaimTime = EXCLAIM_TIME;
                return true;
            }
        }

        return false;

    }

    public boolean isTrainerComing ()
    {
        return this.comingTrainer != null;
    }

    // the trainer that shows a "!" right now (null: nobody)
    public MapPerson getExclaimingTrainer ()
    {
        return this.exclaimTime > 0 ? this.comingTrainer : null;
    }

    public void updateTrainer ()
    {

        // 1. show the "!"
        if (this.exclaimTime > 0)
        {
            this.exclaimTime--;
            return;
        }

        MapPerson trainer = this.comingTrainer;
        PlayerWalker player = this.world.getPlayer();

        if (trainer.isMoving() && !trainer.updateStep()) return;

        // 2. walk until the trainer stands next to the player
        int distance = Math.abs(trainer.getX() - player.getX()) + Math.abs(trainer.getY() - player.getY());

        if (distance > 1)
        {
            trainer.startStep(Walker.WALK_TIME);
            return;
        }

        // 3. talk, then fight
        this.comingTrainer = null;
        player.setFacing(trainer.getFacing().opposite());
        this.game.openDialog(trainer.data.name, trainer.getText(), () -> startTrainerBattle(trainer));

    }

    public void talkToTrainer (MapPerson trainer)
    {

        if (this.game.player.getLeadPokemon() == null)
        {
            this.game.openDialog(trainer.data.name, new String[] {"You don't have any Pokémon left! Head to the nearest Pokémon Centre."}, null);
            return;
        }

        if (!trainer.isDefeated)
        {
            this.game.openDialog(trainer.data.name, trainer.getText(), () -> startTrainerBattle(trainer));
            return;
        }

        // a trainer who has already lost asks for a rematch
        this.game.openDialog(trainer.data.name, trainer.getText(), () ->
            this.game.screens.open(new ChoiceScreen(this.game, "Battle again?", ChoiceScreen.YES_NO, (choice) ->
            {
                if (choice == ChoiceScreen.YES) startTrainerBattle(trainer);
            })));

    }

    public void startTrainerBattle (MapPerson trainer)
    {
        Party party = BattleMenu.createTrainerParty(this.game.player, this.game.spawner);
        startBattle(new Battle(this.game.player, new Trainer(trainer.data.name, party), false), trainer);
    }

    public boolean isDefeated (MapPerson trainer)
    {
        return defeatedTrainers.contains(this.world.getMap().id + "/" + trainer.data.id);
    }

    public static void forgetDefeatedTrainers ()
    {
        defeatedTrainers.clear();
    }


    // -------------------- BATTLE -------------------- //


    // trainer: null if it is a wild pokemon
    private void startBattle (Battle battle, MapPerson trainer)
    {
        String picture = trainer == null ? null : trainer.data.sprite; // the trainer looks the same as on the map

        // the second null: the background fits the area of the player
        this.game.screens.battleFlash(() ->
            this.game.screens.open(new BattleScreen(this.game, battle, picture, null, (result) -> finishBattle(result, trainer))));
    }

    private void finishBattle (BattleResult result, MapPerson trainer)
    {

        this.game.screens.fadeIn();
        this.safeSteps = SAFE_STEPS;
        if (trainer != null) trainer.isResting = true;

        if (result == BattleResult.WON && trainer != null)
        {
            trainer.isDefeated = true;
            defeatedTrainers.add(this.world.getMap().id + "/" + trainer.data.id);
            if (trainer.data.after != null) this.game.openDialog(trainer.data.name, trainer.data.after, null);
        }

        // every pokemon has fainted => wake up in the Pokemon Centre (the nurse heals the party, like in the text version)
        if (this.game.player.getLeadPokemon() == null)
        {
            this.game.openDialog(null, new String[] {"All your Pokémon have fainted!", "{player} hurried to the Pokémon Centre..."}, () ->
                this.game.screens.fade(() ->
                {
                    this.world.getTravel().goToPokemonCentre();
                    this.game.openDialog("Talk to the nurse to heal your Pokémon.");
                }));
        }

    }

}
