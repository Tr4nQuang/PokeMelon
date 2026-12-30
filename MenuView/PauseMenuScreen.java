/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class shows the main menu of the game while the player is walking around

 * Method Descriptions:
 * update: Moves through the options. A opens one, B or MENU closes the menu
 * openOption: Opens the screen that belongs to an option
 * askExit: Asks to save before leaving, like the text version
 **/


package MenuView;

import java.awt.Graphics2D;

import Screen.Button;
import Screen.GameContext;
import Screen.GameScreen;
import Screen.Keys;
import Screen.PixelFont;


public class PauseMenuScreen extends GameScreen
{

    // -------------------- FIELDS -------------------- //


    // options of the menu
    private static final int PARTY = 0;
    private static final int BAG = 1;
    private static final int TRAINER_CARD = 2;
    private static final int MAP = 3;
    private static final int SAVE = 4;
    private static final int GIFT_CODE = 5;
    private static final int CONTROLS = 6;
    private static final int EXIT = 7;

    private static final String[] NAMES = {"Party", "Bag", "Trainer card", "Map", "Save", "Gift code", "Controls", "Exit game"};
    private static final String[] TEXTS = {
        "Look at your Pokémon, change their order and their moves.",
        "Use potions, revives and candies.",
        "See your money and your badges.",
        "See where you are. Take a bus at a bus stop to travel.",
        "Write your adventure to the save file.",
        "Enter a code to receive a gift.",
        "See which keys the game uses.",
        "Leave the game. You can save first.",
    };

    private static int lastIndex = 0; // the menu opens at the option that was used last

    private final MenuCursor cursor = new MenuCursor(NAMES.length, 1);


    // -------------------- CONSTRUCTORS -------------------- //


    public PauseMenuScreen (GameContext game)
    {
        super(game);
        this.cursor.setIndex(lastIndex);
    }


    // -------------------- GAME LOOP -------------------- //


    @Override
    public boolean isOverlay ()
    {
        return true;
    }

    @Override
    public void update (Keys keys)
    {

        this.cursor.update(keys);
        lastIndex = this.cursor.getIndex();

        if (keys.isPressed(Button.B) || keys.isPressed(Button.MENU)) game.screens.close();
        else if (keys.isPressed(Button.A)) openOption(this.cursor.getIndex());

    }

    private void openOption (int option)
    {

        if (option == PARTY) game.screens.open(new PartyScreen(game, PartyScreen.MANAGE, null));
        if (option == BAG) game.screens.open(new BagScreen(game, null, null));
        if (option == TRAINER_CARD) game.screens.open(new TrainerCardScreen(game));
        if (option == MAP) game.screens.open(new BusScreen(game, false));
        if (option == SAVE) game.screens.open(new SaveScreen(game));
        if (option == GIFT_CODE) game.screens.open(new GiftCodeScreen(game));
        if (option == CONTROLS) game.screens.open(new ControlsScreen(game));
        if (option == EXIT) askExit();

    }

    private void askExit ()
    {

        String[] answers = {"Save and exit", "Exit without saving", "Go back"};

        game.screens.open(new ChoiceScreen(game, "Save before leaving?", answers, answer ->
        {

            if (answer == 1) game.quit();
            if (answer != 0) return;

            // only leave when the game is saved successfully
            if (game.saveGame()) game.quit();
            else game.screens.open(new DialogScreen(game, null, new String[] {SaveScreen.FAILED}, null));

        }));

    }


    // -------------------- DRAWING -------------------- //


    @Override
    public void draw (Graphics2D g)
    {

        // a little darker behind the menu
        g.setColor(new java.awt.Color(20, 30, 50, 90));
        g.fillRect(0, 0, 320, 240);

        int h = NAMES.length * 16 + 16;
        UiBox.drawBox(g, 204, 6, 110, h);

        for (int i = 0; i < NAMES.length; i++)
        {
            int y = 17 + i * 16;
            if (i == this.cursor.getIndex()) UiBox.drawCursor(g, 215, y);
            PixelFont.drawShadow(g, NAMES[i], 227, y, UiBox.TEXT, UiBox.TEXT_SHADOW);
        }

        // where, who and how much money
        String area = game.player.getCurrentArea() == null ? "" : PixelFont.clean(game.player.getCurrentArea().getName());
        UiBox.drawBox(g, 6, 6, 142, 52);
        PixelFont.drawShadow(g, PixelFont.clean(PixelFont.fit(game.player.getName(), 118)), 18, 15, UiBox.TEXT, UiBox.TEXT_SHADOW);
        PixelFont.drawShadow(g, area, 18, 28, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);
        PixelFont.drawShadow(g, TrainerCardScreen.number(game.player.getMoney()) + " PokéCoins", 18, 41, UiBox.TEXT_BLUE, UiBox.TEXT_SHADOW);

        UiBox.drawBox(g, 6, 204, 308, 30);
        PixelFont.drawShadow(g, TEXTS[this.cursor.getIndex()], 18, 215, UiBox.TEXT, UiBox.TEXT_SHADOW);

    }

}
