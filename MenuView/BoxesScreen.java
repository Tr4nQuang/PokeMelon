/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class shows the Pokémon that are stored in the boxes next to the party, moves Pokémon between them, and sorts the boxes

 * Method Descriptions:
 * update: Moves the cursor through the party (left side) and the boxes (right side)
 * moveCursor: Moves inside one side, or jumps to the other side
 * openOptions: Shows what can be done with the selected Pokémon
 * store & take: Move a Pokémon from the party to the boxes, and back
 * openSortMenu: Asks how the boxes will be sorted, and in which direction
 **/


package MenuView;

import java.awt.Graphics2D;
import java.util.ArrayList;

import Menu.MenuOption;
import Pokemon.Pokemon;
import Screen.Button;
import Screen.GameContext;
import Screen.GameScreen;
import Screen.Keys;
import Screen.PixelFont;


public class BoxesScreen extends GameScreen
{

    // -------------------- FIELDS -------------------- //


    // size of the 2 sides
    private static final int BOX_COLUMNS = 6;
    private static final int BOX_ROWS = 4;
    private static final int PER_BOX = BOX_COLUMNS * BOX_ROWS;
    private static final int PARTY_COLUMNS = 2;
    private static final int PARTY_ROWS = 3;
    private static final int CELL = 34;

    private static final int BOX_X = 101;
    private static final int PARTY_X = 14;
    private static final int GRID_Y = 43;

    // the sorting options, in the order of MenuOption.SORT_BY_...
    private static final String[] SORT_NAMES = {"Number", "Name", "Generation", "Rarity", "Level", "HP", "Attack", "Defense", "Speed"};
    private static final int[] SORT_OPTIONS = {MenuOption.SORT_BY_ID, MenuOption.SORT_BY_NAME, MenuOption.SORT_BY_GEN, MenuOption.SORT_BY_RARITY,
        MenuOption.SORT_BY_LEVEL, MenuOption.SORT_BY_HP, MenuOption.SORT_BY_ATTACK, MenuOption.SORT_BY_DEFENSE, MenuOption.SORT_BY_SPEED};

    private static final int LOWEST_FIRST = 0; // the other order is "Highest first"

    // options of a Pokémon
    private static final int OPTION_MOVE = 0;  // store it, or move it to the party
    private static final int OPTION_DETAILS = 1;

    private boolean isInParty = false; // which side the cursor is on
    private int column = 0;
    private int row = 0;
    private int box = 0;               // page of the boxes (24 Pokémon each)
    private int time = 0;


    // -------------------- CONSTRUCTORS -------------------- //


    public BoxesScreen (GameContext game)
    {
        super(game);
        this.isInParty = stored().isEmpty();
    }

    private ArrayList<Pokemon> stored ()
    {
        return game.player.getBoxes().getBoxes();
    }

    // there is always 1 more place than needed, so a full box is followed by an empty one
    private int boxCount ()
    {
        return stored().size() / PER_BOX + 1;
    }

    private int selectedIndex ()
    {
        if (this.isInParty) return this.row * PARTY_COLUMNS + this.column;
        return this.box * PER_BOX + this.row * BOX_COLUMNS + this.column;
    }

    private Pokemon selected ()
    {
        int index = selectedIndex();
        if (this.isInParty) return game.player.getParty().getPokemon(index);
        return index < stored().size() ? stored().get(index) : null;
    }


    // -------------------- GAME LOOP -------------------- //


    @Override
    public void update (Keys keys)
    {

        this.time++;

        if (keys.isPressed(Button.B)) game.screens.close();
        else if (keys.isPressed(Button.MENU)) openSortMenu();
        else if (keys.isPressed(Button.A)) openOptions();
        else moveCursor(keys);

    }

    private void moveCursor (Keys keys)
    {

        int lastRow = (this.isInParty ? PARTY_ROWS : BOX_ROWS) - 1;

        if (keys.isRepeated(Button.UP)) this.row = Math.max(0, this.row - 1);
        if (keys.isRepeated(Button.DOWN)) this.row = Math.min(lastRow, this.row + 1);

        if (keys.isRepeated(Button.LEFT))
        {

            if (this.column > 0) this.column--;

            // left edge of the first box => go to the party. Left edge of another box => go to the box before
            else if (!this.isInParty && this.box == 0)
            {
                this.isInParty = true;
                this.column = PARTY_COLUMNS - 1;
                this.row = Math.min(this.row, PARTY_ROWS - 1);
            }

            else if (!this.isInParty)
            {
                this.box--;
                this.column = BOX_COLUMNS - 1;
            }

        }

        if (keys.isRepeated(Button.RIGHT))
        {

            int lastColumn = (this.isInParty ? PARTY_COLUMNS : BOX_COLUMNS) - 1;

            if (this.column < lastColumn) this.column++;

            else if (this.isInParty)
            {
                this.isInParty = false;
                this.column = 0;
            }

            else if (this.box + 1 < boxCount())
            {
                this.box++;
                this.column = 0;
            }

        }

    }


    // -------------------- MOVING POKEMON -------------------- //


    private void openOptions ()
    {

        Pokemon pokemon = selected();
        if (pokemon == null) return; // empty place

        String move = this.isInParty ? "Store in the boxes" : "Move to the party";
        boolean fromParty = this.isInParty;

        game.screens.open(new ChoiceScreen(game, "What do you want to do with " + PokemonText.name(pokemon) + "?", new String[] {move, "View details", "Back"}, answer ->
        {
            if (answer == OPTION_MOVE && fromParty) store(pokemon);
            if (answer == OPTION_MOVE && !fromParty) take(pokemon);
            if (answer == OPTION_DETAILS) game.screens.open(new PokemonDetailScreen(game, pokemon));
        }));

    }

    private void store (Pokemon pokemon)
    {

        // the player needs somebody to walk through the grass with
        if (game.player.getParty().getSize() <= 1)
        {
            showMessage("You need at least one Pokémon in your party!");
            return;
        }

        int index = selectedIndex();
        game.player.getBoxes().addPokemon(pokemon);
        game.player.getParty().removePokemon(index);
        showMessage(PokemonText.name(pokemon) + " has been stored in your boxes!");

    }

    private void take (Pokemon pokemon)
    {

        if (game.player.getParty().isFull())
        {
            showMessage("Your party is full!");
            return;
        }

        game.player.getParty().addPokemon(pokemon);
        game.player.getBoxes().removePokemon(pokemon);
        this.box = Math.min(this.box, boxCount() - 1);
        showMessage(PokemonText.name(pokemon) + " has been moved to your party!");

    }

    private void openSortMenu ()
    {

        game.screens.open(new ChoiceScreen(game, "Sort the boxes by…", SORT_NAMES, sortIndex ->
        {
            if (sortIndex == ChoiceScreen.CANCELLED) return;

            game.screens.open(new ChoiceScreen(game, "In which order?", new String[] {"Lowest first (A to Z)", "Highest first (Z to A)"}, order ->
            {
                if (order != ChoiceScreen.CANCELLED) game.player.getBoxes().sortList(SORT_OPTIONS[sortIndex], order == LOWEST_FIRST);
            }));
        }));

    }

    private void showMessage (String text)
    {
        game.screens.open(new DialogScreen(game, null, new String[] {text}, null));
    }


    // -------------------- DRAWING -------------------- //


    @Override
    public void draw (Graphics2D g)
    {

        UiBox.drawBackground(g, 320, 240);
        UiBox.drawHeader(g, 320, "POKÉMON BOXES");
        PixelFont.drawRight(g, stored().size() + " stored", 312, 5, UiBox.WHITE, UiBox.HEADER_DARK);

        // left side: the party
        UiBox.drawBox(g, 6, 26, 84, 156);
        PixelFont.drawCenter(g, "Party", 48, 33, UiBox.TEXT_BLUE, UiBox.TEXT_SHADOW);

        for (int i = 0; i < PARTY_COLUMNS * PARTY_ROWS; i++)
        {
            boolean isSelected = this.isInParty && i == selectedIndex();
            drawCell(g, game.player.getParty().getPokemon(i), PARTY_X + i % PARTY_COLUMNS * CELL, GRID_Y + 4 + i / PARTY_COLUMNS * 42, isSelected);
        }

        // right side: the box
        UiBox.drawBox(g, 93, 26, 221, 156);
        PixelFont.drawCenter(g, "Box " + (this.box + 1) + " of " + boxCount(), 203, 32, UiBox.TEXT_BLUE, UiBox.TEXT_SHADOW);
        if (this.box > 0) PixelFont.draw(g, "◀", 150, 32, UiBox.TEXT_RED);
        if (this.box + 1 < boxCount()) PixelFont.draw(g, "▶", 252, 32, UiBox.TEXT_RED);

        for (int i = 0; i < PER_BOX; i++)
        {
            int index = this.box * PER_BOX + i;
            boolean isSelected = !this.isInParty && index == selectedIndex();
            drawCell(g, index < stored().size() ? stored().get(index) : null, BOX_X + i % BOX_COLUMNS * CELL, GRID_Y + i / BOX_COLUMNS * CELL - 1, isSelected);
        }

        drawInformation(g);
        UiBox.drawFooter(g, 320, 240, "Arrows: Choose    Z: Select    M: Sort    X: Back");

    }

    private void drawCell (Graphics2D g, Pokemon pokemon, int x, int y, boolean isSelected)
    {

        UiBox.drawCard(g, x, y, CELL - 1, CELL - 1, isSelected);
        if (pokemon == null) return;

        int bounce = isSelected && this.time / 12 % 2 == 0 ? 1 : 0;
        g.drawImage(game.sprites.getIcon(pokemon.getId()), x, y - bounce, null);

    }

    private void drawInformation (Graphics2D g)
    {

        UiBox.drawBox(g, 6, 185, 308, 38);

        Pokemon pokemon = selected();

        if (pokemon == null)
        {
            PixelFont.drawShadow(g, "This place is empty.", 18, 200, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);
            return;
        }

        PixelFont.drawShadow(g, PokemonText.name(pokemon), 18, 193, UiBox.TEXT, UiBox.TEXT_SHADOW);
        PixelFont.drawShadow(g, "Lv. " + pokemon.getLevel() + "   " + PokemonText.rarity(pokemon), 18, 207, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);

        UiBox.drawType(g, pokemon.getType1(), 200, 192);
        UiBox.drawType(g, pokemon.getType2(), 253, 192);
        UiBox.drawHpBar(g, 168, 209, 84, pokemon.getHp(), pokemon.getMaxHp());
        PixelFont.drawRight(g, pokemon.getHp() + "/" + pokemon.getMaxHp(), 303, 207, UiBox.TEXT, UiBox.TEXT_SHADOW);

    }

}
