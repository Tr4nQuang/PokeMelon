/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class connects the maps to the menus. A person or an object of a map can have an "action", and this class does it

 * Method Descriptions:
 * run: Does the action with this name. Returns false if there is no such action
 * talkToNurse: The menu of the Pokémon Centre (heal, open boxes, leave)
 * heal: Heals the whole party, with the same method as the text version
 * giveAdvice: Professor Melon repeats the goal of the game, and tells the player what to do next
 * enterGym: The Gym Tower. James's Gym code starts here
 **/


package MenuView;

import Map.PokemonCentre;
import Screen.GameContext;


public class WorldActions
{

    // -------------------- FIELDS -------------------- //


    private static final String[] NURSE_OPTIONS = {"Heal my Pokémon", "Open boxes", "Leave"};
    private static final int NURSE_HEAL = 0;
    private static final int NURSE_BOXES = 1;
    private static final String NURSE_NAME = "Nurse Melly"; // for the counter, because an object has no name

    public static final String GOAL = "Your goal: see all nine areas, build a strong team, and get ready for the Gym Tower in Fruit City!";

    // the professor's advice depends on the team
    private static final int GOOD_PARTY_SIZE = 4;
    private static final int GOOD_LEVEL = 25;


    // -------------------- ACTIONS -------------------- //


    public static boolean run (String action, GameContext game, String personName)
    {

        if (action == null) return false;

        switch (action)
        {
            case "nurse": talkToNurse(game, personName == null ? NURSE_NAME : personName, "Welcome to the Pokémon Centre!"); return true;
            case "heal": heal(game, personName, null); return true;
            case "boxes": openBoxes(game); return true;
            case "bus": game.screens.open(new BusScreen(game)); return true;
            case "map": game.screens.open(new BusScreen(game, false)); return true;
            case "professor": giveAdvice(game, personName); return true;
            case "gym": enterGym(game, personName); return true;
            default: return false;
        }

    }


    // -------------------- POKEMON CENTRE -------------------- //


    private static void talkToNurse (GameContext game, String nurse, String hello)
    {

        game.screens.open(new DialogScreen(game, nurse, new String[] {hello}, () ->
        game.screens.open(new ChoiceScreen(game, "How can we help you today?", NURSE_OPTIONS, answer ->
        {
            if (answer == NURSE_HEAL) heal(game, nurse, null);
            else if (answer == NURSE_BOXES) game.screens.open(new BoxesScreen(game));
            else game.screens.open(new DialogScreen(game, nurse, new String[] {"We hope to see you again!"}, null));
        }))));

    }

    private static void heal (GameContext game, String nurse, Runnable whenDone)
    {
        game.screens.open(new DialogScreen(game, nurse, new String[] {"I'll take your Pokémon for a few seconds."}, () ->
        game.screens.open(new HealScreen(game, () ->
        {
            PokemonCentre.healParty(game.player);
            game.screens.open(new DialogScreen(game, nurse, new String[] {"Thank you for waiting! All your Pokémon have been fully healed!"}, whenDone));
        }))));
    }

    private static void openBoxes (GameContext game)
    {
        game.screens.open(new DialogScreen(game, null, new String[] {"{player} turned on the PC."}, () -> game.screens.open(new BoxesScreen(game))));
    }


    // -------------------- PROFESSOR MELON -------------------- //


    private static void giveAdvice (GameContext game, String professor)
    {
        game.screens.open(new DialogScreen(game, professor, new String[] {"Ah, {player}! How is your adventure?", GOAL, nextStep(game)}, null));
    }

    private static String nextStep (GameContext game)
    {

        int size = game.player.getParty().getSize();

        if (size < GOOD_PARTY_SIZE) return "Your next step: catch more Pokémon of different types. Each area is home to other types.";
        if (game.player.getHighestLevel() < GOOD_LEVEL) return "Your next step: battle the trainers you meet. Pokémon learn new moves when they grow, and some of them evolve.";
        return "You have a fine team! Your next step: visit the areas you have not seen yet. The map is in your menu.";

    }


    // -------------------- GYM TOWER -------------------- //


    /*
    JAMES: YOUR GYM CODE STARTS HERE.
    This method is called when the player talks to the guide in the Gym Tower room.

    What it does today: the same as Map/GymTower.java, only a message.
    How to add your Gym: create the battle against the Gym Leader, then open the battle screen, for example:

        Battle battle = new Battle(game.player, gymLeader, false);
        game.screens.open(new BattleScreen(game, battle, result -> { ... give the badge when result is WON ... }));
    */
    private static void enterGym (GameContext game, String guide)
    {
        game.screens.open(new DialogScreen(game, guide, new String[] {
            "Welcome, {player}! This is the massive Gym Tower: 8 floors, 8 Gym Leaders, 8 badges.",
            "The Gym Leaders are still training, so the challenges are not open yet.",
            "You will need a strong team up there, so keep training until then!"}, null));
    }

}
