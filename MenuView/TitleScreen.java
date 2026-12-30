/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class shows the title picture and the first menu (continue, new game, quit). It also asks what to do with a damaged save file

 * Method Descriptions:
 * TitleScreen: Creates the menu. "Continue" is only there when a save file exists
 * drawSavedGame: Draws whose game "Continue" opens (name, area, number of Pokémon)
 * update: Waits for a key first, then moves through the menu
 * continueGame: Loads the save file, or asks about it when it is damaged
 * askNewGame: Warns the player before a new game when there is already a save file (another question comes when it is damaged)
 * askDamagedSave: The same question as in the text version. The damaged file is kept under another name
 **/


package MenuView;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;

import Player.Player;
import Screen.Button;
import Screen.GameContext;
import Screen.GameScreen;
import Screen.Keys;
import Screen.PixelFont;


public class TitleScreen extends GameScreen
{

    // -------------------- FIELDS -------------------- //


    private static final String CONTINUE = "Continue";
    private static final String NEW_GAME = "New game";
    private static final String CONTROLS = "Controls";
    private static final String QUIT = "Quit";

    // answers of the question about a damaged save file
    private static final int DAMAGED_NEW_GAME = 0;
    private static final int DAMAGED_EXIT = 1;

    private static final Color SHADOW = new Color(0x1c2440);

    private final ArrayList<String> options = new ArrayList<>();
    private MenuCursor cursor;
    private Player savedPlayer;             // only to show whose game it is (null if there is no save, or a damaged one)
    private boolean isMenuOpen = false;
    private int time = 0;


    // -------------------- CONSTRUCTORS -------------------- //


    public TitleScreen (GameContext game)
    {
        super(game);
        createOptions();
    }

    private void createOptions ()
    {

        boolean hasSave = game.fileManager.checkSaveFile();
        this.savedPlayer = hasSave ? game.fileManager.loadGame(game.map) : null;

        this.options.clear();
        if (hasSave) this.options.add(CONTINUE);
        this.options.add(NEW_GAME);
        this.options.add(CONTROLS);
        this.options.add(QUIT);

        this.cursor = new MenuCursor(this.options.size(), 1);

    }


    // -------------------- GAME LOOP -------------------- //


    @Override
    public void update (Keys keys)
    {

        this.time++;

        if (!this.isMenuOpen)
        {
            if (keys.isPressed(Button.A) || keys.isPressed(Button.MENU)) this.isMenuOpen = true;
            return;
        }

        this.cursor.update(keys);

        if (keys.isPressed(Button.B)) this.isMenuOpen = false;

        else if (keys.isPressed(Button.A))
        {
            String option = this.options.get(this.cursor.getIndex());

            if (option.equals(CONTINUE)) continueGame();
            if (option.equals(NEW_GAME)) askNewGame();
            if (option.equals(CONTROLS)) game.screens.open(new ControlsScreen(game));
            if (option.equals(QUIT)) game.quit();
        }

    }

    private void continueGame ()
    {
        if (game.loadGame()) game.enterWorld();
        else askDamagedSave();
    }

    private void askNewGame ()
    {

        if (!game.fileManager.checkSaveFile())
        {
            openNewGame();
            return;
        }

        // only look at the file, the saved game must not be opened here
        if (game.fileManager.loadGame(game.map) == null)
        {
            askDamagedSave();
            return;
        }

        String question = "You already have a saved game. It will be replaced when you save the new game. Start again?";
        game.screens.open(new ChoiceScreen(game, question, new String[] {"Yes, start a new game", "No"}, answer ->
        {
            if (answer == ChoiceScreen.YES) openNewGame();
        }).setStart(ChoiceScreen.NO));

    }

    private void openNewGame ()
    {
        game.screens.fade(() -> game.screens.open(new NewGameScreen(game)));
    }

    private void askDamagedSave ()
    {

        String question = "Your save file is damaged and cannot be loaded. What do you want to do?";
        String[] answers = {"Start a new game (the old file is kept)", "Exit without changing anything"};

        game.screens.open(new ChoiceScreen(game, question, answers, answer ->
        {

            if (answer == DAMAGED_EXIT) game.quit();
            if (answer != DAMAGED_NEW_GAME) return;

            String newName = game.fileManager.keepDamagedSave();

            if (newName == null)
            {
                game.screens.open(new DialogScreen(game, null, new String[] {"The damaged file could not be renamed, so no new game was started."}, null));
                return;
            }

            createOptions(); // there is no save file anymore
            game.screens.open(new DialogScreen(game, null, new String[] {"The damaged file is now called " + newName + "."}, this::openNewGame));

        }));

    }


    // -------------------- DRAWING -------------------- //


    @Override
    public void draw (Graphics2D g)
    {

        UiImages.draw(g, "title", 0, 0);

        if (!this.isMenuOpen)
        {
            UiBox.drawPanel(g, 82, 212, 156, 19, SHADOW, UiBox.FRAME_LIGHT);
            boolean isBright = this.time / 30 % 3 != 2;
            PixelFont.drawCenter(g, "Press Z or Enter to start", 160, 218, isBright ? UiBox.WHITE : UiBox.TEXT_GREY, SHADOW);
            return;
        }

        if (game.screens.getTop() != this) return; // a question is open => hide the menu behind it

        int h = this.options.size() * 15 + 15;
        int y = 232 - h;
        UiBox.drawBox(g, 110, y, 100, h);
        if (this.savedPlayer != null && this.options.get(this.cursor.getIndex()).equals(CONTINUE)) drawSavedGame(g, y - 19);

        for (int i = 0; i < this.options.size(); i++)
        {
            int rowY = y + 10 + i * 15;
            if (i == this.cursor.getIndex()) UiBox.drawCursor(g, 122, rowY);
            PixelFont.drawShadow(g, this.options.get(i), 134, rowY, UiBox.TEXT, UiBox.TEXT_SHADOW);
        }

    }

    private void drawSavedGame (Graphics2D g, int y)
    {

        String area = this.savedPlayer.getCurrentArea() == null ? "" : PixelFont.clean(this.savedPlayer.getCurrentArea().getName()).trim() + " - ";
        String text = PixelFont.fit(this.savedPlayer.getName() + " - " + area + this.savedPlayer.getParty().getSize() + " Pokémon", 290);
        int width = PixelFont.width(text) + 16;

        UiBox.drawPanel(g, 160 - width / 2, y, width, 16, SHADOW, UiBox.FRAME_LIGHT);
        PixelFont.drawCenter(g, text, 160, y + 5, UiBox.WHITE, SHADOW);

    }

}
