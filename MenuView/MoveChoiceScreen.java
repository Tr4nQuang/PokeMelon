/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class asks which of the 4 activated moves will be replaced by a new move

 * Method Descriptions:
 * MoveChoiceScreen: whenDone receives the place of the move to replace (0-3), or KEEP_MOVES (-1) if nothing changes
 * update: Moves through the 4 moves and the option "Keep the current moves"
 **/


package MenuView;

import java.awt.Graphics2D;
import java.util.function.IntConsumer;

import Move.Move;
import Pokemon.Pokemon;
import Screen.Button;
import Screen.GameContext;
import Screen.GameScreen;
import Screen.Keys;
import Screen.PixelFont;


public class MoveChoiceScreen extends GameScreen
{

    // -------------------- FIELDS -------------------- //


    public static final int KEEP_MOVES = -1;

    private static final int MOVES = 4;

    private final Pokemon pokemon;
    private final Move newMove;
    private final IntConsumer whenDone;
    private final MenuCursor cursor = new MenuCursor(MOVES + 1, 1); // the 5th option keeps the current moves


    // -------------------- CONSTRUCTORS -------------------- //


    public MoveChoiceScreen (GameContext game, Pokemon pokemon, Move newMove, IntConsumer whenDone)
    {
        super(game);
        this.pokemon = pokemon;
        this.newMove = newMove;
        this.whenDone = whenDone;
    }


    // -------------------- GAME LOOP -------------------- //


    @Override
    public void update (Keys keys)
    {

        this.cursor.update(keys);

        int index = this.cursor.getIndex();

        if (keys.isPressed(Button.B)) finish(KEEP_MOVES);
        else if (keys.isPressed(Button.A)) finish(index < MOVES ? index : KEEP_MOVES);

    }

    private void finish (int slot)
    {
        game.screens.close();
        this.whenDone.accept(slot);
    }


    // -------------------- DRAWING -------------------- //


    @Override
    public void draw (Graphics2D g)
    {

        UiBox.drawBackground(g, 320, 240);
        UiBox.drawHeader(g, 320, "A NEW MOVE");

        // left side: the Pokémon and the new move
        UiBox.drawBox(g, 4, 26, 118, 196);
        g.drawImage(game.sprites.getFront(this.pokemon.getId()), 15, 30, null);
        PixelFont.drawCenter(g, PokemonText.name(this.pokemon), 63, 128, UiBox.TEXT, UiBox.TEXT_SHADOW);
        PixelFont.drawCenter(g, "wants to learn", 63, 141, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);
        PixelFont.drawCenter(g, PokemonText.title(this.newMove.getName()), 63, 156, UiBox.TEXT_BLUE, UiBox.TEXT_SHADOW);
        UiBox.drawType(g, this.newMove.getType(), 38, 170);
        PixelFont.drawCenter(g, "Pow " + this.newMove.getPower() + "   Acc " + PokemonDetailScreen.accuracy(this.newMove), 63, 187, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);
        PixelFont.drawCenter(g, "PP " + this.newMove.getMaxPP(), 63, 200, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);

        // right side: the 4 moves
        UiBox.drawBox(g, 124, 26, 192, 196);
        PixelFont.drawShadow(g, "Which move will be replaced?", 134, 35, UiBox.TEXT, UiBox.TEXT_SHADOW);

        for (int i = 0; i < MOVES; i++)
        {
            int y = 49 + i * 35;
            Move move = this.pokemon.getMoveActivated()[i];
            UiBox.drawCard(g, 130, y, 180, 32, i == this.cursor.getIndex());
            if (move != null) PokemonDetailScreen.drawMoveRow(g, move, 136, y + 5, true, false);
        }

        UiBox.drawCard(g, 130, 191, 180, 23, this.cursor.getIndex() == MOVES);
        PixelFont.drawCenter(g, "Keep the current moves", 220, 198, UiBox.TEXT, UiBox.TEXT_SHADOW);

        UiBox.drawFooter(g, 320, 240, "▲▼ Choose    Z: Replace    X: Keep the current moves");

    }

}
