/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class shows the 6 places of the party. It is used to manage the party, and to choose a Pokémon (for an item, or in a battle)

 * Method Descriptions:
 * PartyScreen: mode is MANAGE, CHOOSE_ANY or CHOOSE_FIGHTER. whenDone receives the place in the party (0-5), or -1 when the player goes back
 * setActive: Marks the Pokémon that is fighting now (is used by the battle)
 * update: Moves the cursor, and does the action that fits the mode
 * openOptions: Shows what can be done with a Pokémon (MANAGE only)
 * movePokemon: Swaps 2 places of the party
 **/


package MenuView;

import java.awt.Graphics2D;
import java.util.function.IntConsumer;

import Player.Party;
import Pokemon.Pokemon;
import Screen.Button;
import Screen.GameContext;
import Screen.GameScreen;
import Screen.Keys;
import Screen.PixelFont;


public class PartyScreen extends GameScreen
{

    // -------------------- FIELDS -------------------- //


    // modes
    public static final int MANAGE = 0;
    public static final int CHOOSE_ANY = 1;
    public static final int CHOOSE_FIGHTER = 2; // only a Pokémon that has HP left

    // options of the MANAGE mode
    private static final String[] OPTIONS = {"View details", "Move", "Change moves", "Back"};
    private static final int OPTION_DETAILS = 0;
    private static final int OPTION_MOVE = 1;
    private static final int OPTION_CHANGE_MOVES = 2;

    private static final int PLACES = 6;
    private static final int NONE = -1;

    private final int mode;
    private final IntConsumer whenDone;
    private final MenuCursor cursor = new MenuCursor(PLACES, 2);

    private Pokemon active = null; // the Pokémon that is fighting now
    private int movingFrom = NONE; // the place that is being moved
    private int time = 0;


    // -------------------- CONSTRUCTORS -------------------- //


    public PartyScreen (GameContext game, int mode, IntConsumer whenDone)
    {
        super(game);
        this.mode = mode;
        this.whenDone = whenDone;
    }

    public PartyScreen setActive (Pokemon pokemon)
    {
        this.active = pokemon;
        return this;
    }


    // -------------------- GAME LOOP -------------------- //


    @Override
    public void update (Keys keys)
    {

        this.time++;
        this.cursor.update(keys);

        if (keys.isPressed(Button.B))
        {
            if (this.movingFrom != NONE) this.movingFrom = NONE; // stop moving
            else finish(NONE);
        }

        else if (keys.isPressed(Button.A)) choose();

    }

    private void choose ()
    {

        int index = this.cursor.getIndex();
        Pokemon pokemon = game.player.getParty().getPokemon(index);

        if (this.movingFrom != NONE)
        {
            movePokemon(this.movingFrom, index);
            this.movingFrom = NONE;
            return;
        }

        if (pokemon == null) return; // empty place

        if (this.mode == MANAGE) openOptions(index, pokemon);

        else if (this.mode == CHOOSE_FIGHTER && pokemon.getHp() <= 0)
        {
            game.screens.open(new DialogScreen(game, null, new String[] {PokemonText.name(pokemon) + " has fainted and cannot fight!"}, null));
        }

        else if (this.mode == CHOOSE_FIGHTER && pokemon == this.active)
        {
            game.screens.open(new DialogScreen(game, null, new String[] {PokemonText.name(pokemon) + " is already fighting!"}, null));
        }

        else finish(index);

    }

    private void finish (int index)
    {
        game.screens.close();
        if (this.whenDone != null) this.whenDone.accept(index);
    }

    private void openOptions (int index, Pokemon pokemon)
    {

        game.screens.open(new ChoiceScreen(game, "What do you want to do with " + PokemonText.name(pokemon) + "?", OPTIONS, answer ->
        {
            if (answer == OPTION_DETAILS) game.screens.open(new PokemonDetailScreen(game, index));
            if (answer == OPTION_MOVE) this.movingFrom = index;
            if (answer == OPTION_CHANGE_MOVES) game.screens.open(new ChangeMovesScreen(game, pokemon));
        }));

    }

    // the same rule as in the text version: swap the 2 places, then pile up the party to the front
    private void movePokemon (int from, int to)
    {

        Party party = game.player.getParty();
        Pokemon[] places = party.getParty();

        Pokemon temp = places[from];
        places[from] = places[to];
        places[to] = temp;

        party.pileUp();

    }


    // -------------------- DRAWING -------------------- //


    @Override
    public void draw (Graphics2D g)
    {

        UiBox.drawBackground(g, 320, 240);
        UiBox.drawHeader(g, 320, this.mode == MANAGE ? "YOUR PARTY" : "CHOOSE A POKÉMON");
        PixelFont.drawRight(g, game.player.getParty().getSize() + " / " + PLACES, 312, 5, UiBox.WHITE, UiBox.HEADER_DARK);

        for (int i = 0; i < PLACES; i++) drawPlace(g, i);

        String help = "Arrows: Choose    Z: Select    X: Back";
        if (this.movingFrom != NONE) help = "Choose the new place    Z: Put here    X: Cancel";
        UiBox.drawFooter(g, 320, 240, help);

    }

    private void drawPlace (Graphics2D g, int i)
    {

        int x = 6 + (i % 2) * 156;
        int y = 28 + (i / 2) * 64;
        boolean isSelected = i == this.cursor.getIndex();
        Pokemon pokemon = game.player.getParty().getPokemon(i);

        UiBox.drawCard(g, x, y, 152, 58, isSelected);

        if (i == this.movingFrom) UiBox.drawPanel(g, x, y, 152, 58, UiBox.FRAME_LIGHT, UiBox.FRAME);

        if (pokemon == null)
        {
            // a question would cut the word in half => leave it out
            if (game.screens.getTop() == this) PixelFont.drawCenter(g, "Empty", x + 76, y + 25, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);
            return;
        }

        // the selected Pokémon jumps up and down
        int bounce = isSelected && this.time / 12 % 2 == 0 ? 2 : 0;
        PokemonText.drawSmall(g, game, pokemon, x + 4, y + 6, bounce);

        String tag = "";
        if (pokemon == this.active) tag = "FIGHTING NOW";
        else if (i == this.movingFrom) tag = "MOVING…";
        else if (i == 0 && this.active == null) tag = "GOES FIRST";
        PixelFont.draw(g, tag, x + 42, y + 45, UiBox.TEXT_BLUE);

    }

}
