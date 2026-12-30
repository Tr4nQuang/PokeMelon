/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class starts a new journey: Professor Melon says hello, the player types a name and chooses the starter Pokémon

 * Method Descriptions:
 * onOpen: Starts the talk of Professor Melon
 * update: Reads the name, or moves between the 3 starters (it depends on the step)
 * updateName & confirmName: Read the typed letters, and use the default name when nothing is typed
 * updateStarter & chooseStarter: Move between the 3 Poké Balls, and ask before the choice is final
 * startJourney: Creates the player, shows the gifts, and goes to Kiwi Village
 **/


package MenuView;

import java.awt.Graphics2D;

import Pokemon.Pokemon;
import Screen.Button;
import Screen.GameContext;
import Screen.GameScreen;
import Screen.Keys;
import Screen.PixelFont;


public class NewGameScreen extends GameScreen
{

    // -------------------- FIELDS -------------------- //


    // steps of this screen
    private static final int STEP_TALK = 0;
    private static final int STEP_NAME = 1;
    private static final int STEP_STARTER = 2;

    private static final String PROFESSOR = "Professor Melon";
    private static final String DEFAULT_NAME = "Watermelon";
    private static final int MAX_NAME_LENGTH = 14;

    // ids of the starters in the Pokedex: Bulbasaur, Charmander, Squirtle
    private static final int[] STARTERS = {1, 4, 7};
    private static final String[] STARTER_TEXTS = {"A calm friend with a seed on its back.", "A brave friend with a flame on its tail.", "A clever friend with a hard shell."};

    private int step = STEP_TALK;
    private String name = "";
    private final MenuCursor starter = new MenuCursor(STARTERS.length, STARTERS.length);
    private int time = 0;


    // -------------------- CONSTRUCTORS -------------------- //


    public NewGameScreen (GameContext game)
    {
        super(game);
        this.starter.setIndex(1);
    }


    // -------------------- GAME LOOP -------------------- //


    @Override
    public void onOpen ()
    {
        talk(() -> this.step = STEP_NAME,
            "Hello there! Welcome to the world of POKEMELON!",
            "My name is PROFESSOR MELON. I study Pokémon, and I grow the best melons of the region.",
            "First, tell me… what shall I call you?");
    }

    private void talk (Runnable whenDone, String... lines)
    {
        game.screens.open(new DialogScreen(game, PROFESSOR, lines, whenDone));
    }

    @Override
    public void update (Keys keys)
    {
        this.time++;
        if (this.step == STEP_NAME) updateName(keys);
        else if (this.step == STEP_STARTER) updateStarter(keys);
    }


    // -------------------- NAME -------------------- //


    private void updateName (Keys keys)
    {

        for (char c : keys.getTyped().toCharArray())
        {
            if (this.name.length() < MAX_NAME_LENGTH && PixelFont.canDraw(c)) this.name += c;
        }

        if (keys.isRepeated(Button.BACKSPACE) && !this.name.isEmpty()) this.name = this.name.substring(0, this.name.length() - 1);

        if (keys.isPressed(Button.ENTER)) confirmName();

    }

    private void confirmName ()
    {

        this.name = this.name.trim();
        if (this.name.isEmpty()) this.name = DEFAULT_NAME;

        this.step = STEP_TALK;

        game.screens.open(new ChoiceScreen(game, "So your name is " + this.name + "?", new String[] {"Yes", "No"}, answer ->
        {

            if (answer != 0)
            {
                this.step = STEP_NAME;
                return;
            }

            talk(() -> this.step = STEP_STARTER,
                "Ah, right! " + this.name + "! Your very own legend is about to unfold!",
                "Now choose your first partner Pokémon!");

        }));

    }


    // -------------------- STARTER -------------------- //


    private Pokemon starterPokemon (int index)
    {
        return game.pokedex.getPokedex()[STARTERS[index]];
    }

    private void updateStarter (Keys keys)
    {
        this.starter.update(keys);
        if (keys.isPressed(Button.A)) chooseStarter(this.starter.getIndex());
    }

    private void chooseStarter (int index)
    {

        String pokemonName = PokemonText.name(starterPokemon(index));

        game.screens.open(new ChoiceScreen(game, "Do you want " + pokemonName + ", the " + starterPokemon(index).getType1().toUpperCase() + " Pokémon?", new String[] {"Yes", "No"}, answer ->
        {
            if (answer == 0) startJourney(index, pokemonName);
        }));

    }

    private void startJourney (int index, String pokemonName)
    {

        game.startNewGame(this.name, STARTERS[index]);

        talk(() -> game.enterWorld(),
            "You received " + pokemonName + "!",
            "Take these gifts too: 10,000 PokéCoins, 10 Potions and 10 Poké Balls.",
            "Your epic journey starts in Kiwi Village. Walk through the tall grass to meet wild Pokémon. Good luck!");

        this.step = STEP_TALK;

    }


    // -------------------- DRAWING -------------------- //


    @Override
    public void draw (Graphics2D g)
    {

        UiBox.drawBackground(g, 320, 240);

        if (this.step == STEP_STARTER || isChoosingStarter()) drawStarters(g);
        else drawProfessor(g);

    }

    // the starters stay visible while a question is shown above them
    private boolean isChoosingStarter ()
    {
        return this.step == STEP_STARTER && game.screens.getTop() != this;
    }

    private void drawProfessor (Graphics2D g)
    {

        // a round light behind the professor
        g.setColor(UiBox.FRAME_LIGHT);
        g.fillOval(70, 128, 180, 40);

        UiImages.draw(g, "professor", 120, 40);

        if (this.step != STEP_NAME) return;

        UiBox.drawBox(g, 40, 170, 240, 52);
        PixelFont.drawShadow(g, "Your name:", 54, 181, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);

        g.setColor(UiBox.CARD_EDGE);
        g.fillRect(120, 192, 146, 1);
        int end = PixelFont.drawShadow(g, this.name, 122, 181, UiBox.TEXT, UiBox.TEXT_SHADOW);
        if (this.name.endsWith(" ")) end = Math.max(end, 122);

        if (this.time / 25 % 2 == 0)
        {
            g.setColor(UiBox.TEXT_RED);
            g.fillRect(end + 1, 181, 1, 8);
        }

        PixelFont.draw(g, "Type a name, then press Enter", 54, 203, UiBox.TEXT_BLUE);

    }

    private void drawStarters (Graphics2D g)
    {

        UiBox.drawHeader(g, 320, "CHOOSE YOUR FIRST PARTNER");

        for (int i = 0; i < STARTERS.length; i++)
        {

            int x = 5 + i * 104;
            boolean isSelected = i == this.starter.getIndex();
            Pokemon pokemon = starterPokemon(i);

            UiBox.drawCard(g, x, 30, 102, 148, isSelected);
            int bounce = isSelected && this.time / 15 % 2 == 0 ? 2 : 0;
            g.drawImage(game.sprites.getFront(STARTERS[i]), x + 3, 36 - bounce, null);

            PixelFont.drawCenter(g, PokemonText.name(pokemon), x + 51, 140, UiBox.TEXT, UiBox.TEXT_SHADOW);
            UiBox.drawType(g, pokemon.getType1(), x + 26, 157);

            if (isSelected) PixelFont.draw(g, "▲", x + 48, 180, UiBox.TEXT_RED);

        }

        UiBox.drawBox(g, 6, 190, 308, 32);
        PixelFont.drawCenter(g, STARTER_TEXTS[this.starter.getIndex()], 160, 201, UiBox.TEXT, UiBox.TEXT_SHADOW);
        UiBox.drawFooter(g, 320, 240, "◀▶ Choose    Z: Take this one");

    }

}
