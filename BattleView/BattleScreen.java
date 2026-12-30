/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: The battle against a wild Pokémon or a trainer. It is the ONE entry point for every battle of the 2D game

 * How to start a battle (for example against a Gym leader):
 *   Battle battle = new Battle(game.player, leader, false);              // leader is a Trainer, false: it is not a wild pokemon
 *   game.screens.open(new BattleScreen(game, battle, result -> {
 *       if (result == BattleResult.WON) { ... give the badge ... }
 *   }));

 * The rules are in Engine/Battle.java. This class asks the player what to do, calls the rules, and shows the events that they return

 * Method Descriptions:
 * BattleScreen: Constructors, with an optional picture of the enemy trainer and an optional background
 * update: Plays the waiting animations. When there are none left, it is the turn of the player or the enemy
 * chooseAction & chooseMove: Handle the 2 menus
 * openBag & openParty: Open the screens for items and for changing the Pokémon
 * finish: Closes the screen and tells the result to the caller
 **/


package BattleView;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

import Engine.Battle;
import Engine.BattleResult;
import Map.Area;
import Menu.MenuOption;
import MenuView.BagScreen;
import MenuView.PartyScreen;
import Player.Trainer;
import Pokemon.Pokemon;
import Screen.GameContext;
import Screen.GameScreen;
import Screen.Keys;


public class BattleScreen extends GameScreen
{

    // -------------------- CONSTANTS -------------------- //


    private static final String GYM_TOWER = "Gym Tower";     // name of the background
    private static final String GYM_TOWER_MAP = "gym_tower"; // the id of every map of the tower begins with this


    // -------------------- FIELDS -------------------- //


    private Battle battle;
    private Consumer<BattleResult> whenDone;

    private BattleScene scene;
    private EventPlayer eventPlayer;

    private ActionMenu actionMenu = new ActionMenu();
    private MoveMenu moveMenu = new MoveMenu();
    private boolean isChoosingAction = false;
    private boolean isChoosingMove = false;
    private boolean isFinished = false;


    // -------------------- CONSTRUCTORS -------------------- //


    public BattleScreen (GameContext game, Battle battle, Consumer<BattleResult> whenDone)
    {
        this(game, battle, null, null, whenDone);
    }

    // trainerPicture: name of the trainer's character (e.g. "bug_catcher"), null: chosen by the name of the trainer
    // backgroundName: name of a place (e.g. "Gym Tower"), null: the Gym Tower or the area where the player stands
    public BattleScreen (GameContext game, Battle battle, String trainerPicture, String backgroundName, Consumer<BattleResult> whenDone)
    {

        super(game);
        this.battle = battle;
        this.whenDone = whenDone;

        Trainer trainer = battle.getIsWildPokemon() ? null : battle.getEnemy();
        Area area = game.player.getCurrentArea();
        String place = backgroundName;
        if (place == null && isInGymTower(game)) place = GYM_TOWER;
        if (place == null && area != null) place = area.getName();

        this.scene = new BattleScene(place, area == null ? -1 : area.getType(), trainer);
        this.eventPlayer = new EventPlayer(game, this.scene);

        // there is nobody to fight => update closes the screen at once
        if (!battle.checkBattleStatus()) return;

        preloadPictures();
        addIntro(trainer, trainerPicture);

    }

    // the Gym Tower is a building of Fruit City, so its area alone would show the city
    private static boolean isInGymTower (GameContext game)
    {
        return game.position.mapId != null && game.position.mapId.startsWith(GYM_TOWER_MAP);
    }

    // start downloading the pictures of all pokemon that can appear
    private void preloadPictures ()
    {

        for (Pokemon pokemon : this.battle.getEnemy().getParty().getParty())
        {
            if (pokemon != null) PokemonSprites.preload(pokemon.getId());
        }

        for (Pokemon pokemon : this.battle.getPlayer().getParty().getParty())
        {
            if (pokemon != null) PokemonSprites.preload(pokemon.getId());
        }

    }

    private void addIntro (Trainer trainer, String trainerPicture)
    {

        Pokemon enemy = this.battle.getEnemyPokemon();
        Pokemon own = this.battle.getPlayerPokemon();
        String enemyName = PokemonNames.ofPokemon(enemy.getName());
        BufferedImage playerPicture = PictureTools.load("player_back");

        if (trainer == null)
        {
            this.scene.getBattler(false).show(enemy, enemy.getHp(), enemy.getMaxHp());
            this.eventPlayer.add(new IntroStep(playerPicture, null));
            this.eventPlayer.add(new ShowInfoStep());
            this.eventPlayer.add(new MessageStep("A wild " + enemyName + " appeared!"));
        }

        else
        {
            this.eventPlayer.add(new IntroStep(playerPicture, TrainerPictures.get(trainerPicture, trainer.getName())));
            this.eventPlayer.add(new MessageStep(trainer.getName() + " wants to battle!", 0, true));
            this.eventPlayer.add(new PersonLeavesStep(false, false));
            this.eventPlayer.addFirstPokemon(false, enemy);
        }

        this.eventPlayer.add(new PersonLeavesStep(true, false));
        this.eventPlayer.addFirstPokemon(true, own);

    }


    // -------------------- UPDATE -------------------- //


    @Override
    public void update (Keys keys)
    {

        if (this.isFinished) return;
        this.scene.isWaiting = !this.eventPlayer.isBusy();
        this.scene.update();

        // 1. there is something to show
        if (this.eventPlayer.isBusy())
        {
            this.eventPlayer.update(keys);
            return;
        }

        // 2. the battle is over
        if (this.battle.getResult() != null || !this.battle.checkBattleStatus())
        {
            finish();
            return;
        }

        this.scene.isPartyVisible = true;

        // 3. it is somebody's turn
        if (!this.battle.isPlayerTurn()) this.eventPlayer.play(this.battle.playEnemyTurn());
        else if (this.isChoosingMove) chooseMove(keys);
        else chooseAction(keys);

    }

    private void chooseAction (Keys keys)
    {

        // write the question, then wait for the next update (so that one key press is not used twice)
        if (!this.isChoosingAction)
        {
            this.scene.message[0] = "What will";
            this.scene.message[1] = this.scene.getBattler(true).getName() + " do?";
            this.isChoosingAction = true;
            return;
        }

        int choice = this.actionMenu.update(keys);

        if (choice == MenuOption.BATTLE_FIGHT)
        {
            // no move has PP left => the rules use Struggle
            if (this.battle.hasUsableMove(this.battle.getPlayerPokemon())) this.isChoosingMove = true;
            else
            {
                endTurn();
                this.eventPlayer.add(new MessageStep(this.scene.getBattler(true).getName() + " has no moves left!"));
                this.eventPlayer.play(this.battle.playMove(Battle.STRUGGLE));
            }
        }

        if (choice == MenuOption.BATTLE_BAG) openBag();
        if (choice == MenuOption.BATTLE_POKEMON) openParty();

        if (choice == MenuOption.BATTLE_RUN)
        {
            endTurn();
            this.eventPlayer.play(this.battle.playRun());
        }

    }

    private void chooseMove (Keys keys)
    {

        int choice = this.moveMenu.update(keys, this.battle.getPlayerPokemon());

        if (choice == MoveMenu.BACK) this.isChoosingMove = false;

        // costs no turn, and the moves come back after the message
        else if (choice != MoveMenu.NOTHING && this.battle.getPlayerPokemon().getMoveActivated()[choice].getCurrentPP() <= 0)
        {
            this.eventPlayer.add(new MessageStep("There is no PP left for this move!"));
        }

        else if (choice != MoveMenu.NOTHING)
        {
            endTurn();
            this.eventPlayer.play(this.battle.playMove(choice));
        }

    }

    // close the menus
    private void endTurn ()
    {
        this.isChoosingAction = false;
        this.isChoosingMove = false;
    }


    // -------------------- OTHER SCREENS -------------------- //


    private void openBag ()
    {

        this.game.screens.open(new BagScreen(this.game, this.battle, (itemId, target) -> {

            if (itemId == MenuOption.BACK) return; // nothing was chosen

            endTurn();
            this.eventPlayer.play(this.battle.playItem(itemId, target));

        }));

    }

    private void openParty ()
    {

        this.game.screens.open(new PartyScreen(this.game, PartyScreen.CHOOSE_FIGHTER, index -> {

            if (index < 0) return; // nothing was chosen

            Pokemon next = this.battle.getPlayer().getParty().getPokemon(index);
            endTurn();

            if (next == this.battle.getPlayerPokemon()) this.eventPlayer.add(new MessageStep(PokemonNames.ofPokemon(next.getName()) + " is already in battle!"));
            else if (next.getHp() <= 0) this.eventPlayer.add(new MessageStep(PokemonNames.ofPokemon(next.getName()) + " has fainted and cannot fight!"));
            else this.eventPlayer.play(this.battle.playSwitch(next));

        }).setActive(this.battle.getPlayerPokemon()));

    }

    private void finish ()
    {

        this.isFinished = true;

        this.game.screens.fade(() -> {
            this.game.screens.close(this); // not the top one: the player can have opened something else during the fade
            this.whenDone.accept(this.battle.getResult());
        });

    }


    // -------------------- DRAW -------------------- //


    @Override
    public void draw (Graphics2D g)
    {

        this.scene.draw(g);
        this.eventPlayer.draw(g);
        this.scene.drawBoxes(g);

        boolean isMenuOpen = !this.isFinished && !this.eventPlayer.isBusy();
        if (isMenuOpen && this.isChoosingMove) this.moveMenu.draw(g, this.battle.getPlayerPokemon(), this.battle.getEnemyPokemon());
        else if (isMenuOpen && this.isChoosingAction) this.actionMenu.draw(g);

        this.eventPlayer.drawOnTop(g);

    }

}
