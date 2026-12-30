/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class lets the player teach a Pokémon any move that it has unlocked (the same rules as changeMoves in PartyMenu)

 * Method Descriptions:
 * update: Moves through the move list. A teaches the selected move
 * learn: Puts the move into an empty place, or asks which move will be replaced
 **/


package MenuView;

import java.awt.Graphics2D;
import java.util.ArrayList;

import Move.Move;
import Pokemon.Pokemon;
import Screen.Button;
import Screen.GameContext;
import Screen.GameScreen;
import Screen.Keys;
import Screen.PixelFont;


public class ChangeMovesScreen extends GameScreen
{

    // -------------------- FIELDS -------------------- //


    private static final int LIST_ROWS = 6;

    private final Pokemon pokemon;
    private final MenuCursor cursor;


    // -------------------- CONSTRUCTORS -------------------- //


    public ChangeMovesScreen (GameContext game, Pokemon pokemon)
    {
        super(game);
        this.pokemon = pokemon;
        this.cursor = new MenuCursor(pokemon.getMoveList().size(), 1);
    }


    // -------------------- GAME LOOP -------------------- //


    @Override
    public void update (Keys keys)
    {

        if (keys.isPressed(Button.B))
        {
            game.screens.close();
            return;
        }

        this.cursor.setCount(this.pokemon.getMoveList().size());
        this.cursor.update(keys);

        if (keys.isPressed(Button.A) && !this.pokemon.getMoveList().isEmpty()) learn(this.pokemon.getMoveList().get(this.cursor.getIndex()));

    }

    private void learn (Move move)
    {

        String name = PokemonText.name(this.pokemon);
        String moveName = PokemonText.title(move.getName());

        // the level is not high enough
        if (move.getUnlockedLevel() > this.pokemon.getLevel())
        {
            showMessage(name + " can learn " + moveName + " at Lv. " + move.getUnlockedLevel() + ".");
            return;
        }

        // there is an empty place
        if (this.pokemon.hasFreeMoveSlot())
        {
            this.pokemon.addMoveActivated(move);
            showMessage(name + " learned " + moveName + "!");
            return;
        }

        // all 4 places are used => ask which move will be replaced
        game.screens.open(new MoveChoiceScreen(game, this.pokemon, move, slot ->
        {
            if (slot == MoveChoiceScreen.KEEP_MOVES) return;

            String oldName = PokemonText.title(this.pokemon.getMoveActivated()[slot].getName());
            this.pokemon.replaceMoveAt(slot, move);
            showMessage(name + " put away " + oldName + " and learned " + moveName + "!");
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

        ArrayList<Move> moves = this.pokemon.getMoveList();

        UiBox.drawBackground(g, 320, 240);
        UiBox.drawHeader(g, 320, "CHANGE MOVES");
        PixelFont.drawRight(g, PokemonText.name(this.pokemon) + "  Lv. " + this.pokemon.getLevel(), 312, 5, UiBox.WHITE, UiBox.HEADER_DARK);

        // left side: the 4 activated moves
        UiBox.drawBox(g, 4, 26, 116, 196);
        PixelFont.drawShadow(g, "Uses in battle", 14, 34, UiBox.TEXT_BLUE, UiBox.TEXT_SHADOW);

        for (int i = 0; i < 4; i++)
        {

            int y = 47 + i * 42;
            UiBox.drawCard(g, 11, y, 102, 39, false);

            Move move = this.pokemon.getMoveActivated()[i];

            if (move == null)
            {
                PixelFont.drawCenter(g, "Empty", 62, y + 15, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);
                continue;
            }

            PixelFont.drawShadow(g, PixelFont.fit(PokemonText.title(move.getName()), 94), 15, y + 5, UiBox.TEXT, UiBox.TEXT_SHADOW);
            UiBox.drawType(g, move.getType(), 15, y + 21);
            PixelFont.drawRight(g, "Pow " + move.getPower(), 109, y + 23, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);

        }

        // right side: the move list
        UiBox.drawBox(g, 122, 26, 194, 196);

        if (moves.isEmpty()) PixelFont.drawCenter(g, "No other moves to learn.", 219, 118, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);

        int first = this.cursor.getFirstVisible(LIST_ROWS);

        for (int i = first; i < Math.min(moves.size(), first + LIST_ROWS); i++)
        {
            int y = 33 + (i - first) * 30;
            boolean isUnlocked = moves.get(i).getUnlockedLevel() <= this.pokemon.getLevel();
            UiBox.drawCard(g, 128, y, 182, 29, i == this.cursor.getIndex());
            PokemonDetailScreen.drawMoveRow(g, moves.get(i), 132, y + 3, isUnlocked, true);
            PixelFont.drawRight(g, "Lv. " + moves.get(i).getUnlockedLevel(), 306, y + 18, isUnlocked ? UiBox.TEXT_BLUE : UiBox.TEXT_RED, UiBox.TEXT_SHADOW);
        }

        UiBox.drawScrollMarks(g, 219, 29, 213, first > 0, first + LIST_ROWS < moves.size());
        UiBox.drawFooter(g, 320, 240, "▲▼ Choose a move    Z: Learn    X: Back");

    }

}
