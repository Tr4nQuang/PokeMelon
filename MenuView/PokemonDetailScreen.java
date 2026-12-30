/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class shows everything about one Pokémon: a page with its stats, a page with its activated moves, and a page with its move list

 * Method Descriptions:
 * PokemonDetailScreen: The first version shows the Pokémon of the party (up & down go to the next one), the second version shows one Pokémon
 * update: Left & right change the page, up & down change the Pokémon (or scroll the move list)
 * drawStats: Draws the page with the rarity, EXP, stats and IVs
 * drawMoves: Draws the page with the 4 activated moves
 * drawMoveList: Draws the page with the moves that can still be learned
 * drawMoveRow: Draws the information of one move on 2 lines (is also used by the screens that change moves)
 **/


package MenuView;

import java.awt.Graphics2D;

import Move.Move;
import Pokemon.Pokemon;
import Screen.Button;
import Screen.GameContext;
import Screen.GameScreen;
import Screen.Keys;
import Screen.PixelFont;


public class PokemonDetailScreen extends GameScreen
{

    // -------------------- FIELDS -------------------- //


    private static final int PAGE_STATS = 0;
    private static final int PAGE_MOVES = 1;
    private static final int PAGE_MOVE_LIST = 2;
    private static final String[] PAGE_NAMES = {"STATS", "ACTIVATED MOVES", "MOVE LIST"};

    private static final int LIST_ROWS = 6; // moves that fit on the page

    // the window on the right
    private static final int X = 118;
    private static final int Y = 26;
    private static final int W = 196;

    private Pokemon pokemon;
    private int partyIndex;       // -1 when the Pokémon is not in the party
    private int page = PAGE_STATS;
    private MenuCursor list;      // for scrolling the move list


    // -------------------- CONSTRUCTORS -------------------- //


    public PokemonDetailScreen (GameContext game, int partyIndex)
    {
        super(game);
        this.partyIndex = partyIndex;
        show(game.player.getParty().getPokemon(partyIndex));
    }

    public PokemonDetailScreen (GameContext game, Pokemon pokemon)
    {
        super(game);
        this.partyIndex = -1;
        show(pokemon);
    }

    private void show (Pokemon pokemon)
    {
        this.pokemon = pokemon;
        this.list = new MenuCursor(pokemon.getMoveList().size(), 1);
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

        if (keys.isPressed(Button.LEFT)) this.page = (this.page + PAGE_NAMES.length - 1) % PAGE_NAMES.length;
        if (keys.isPressed(Button.RIGHT) || keys.isPressed(Button.A)) this.page = (this.page + 1) % PAGE_NAMES.length;

        if (this.page == PAGE_MOVE_LIST) this.list.update(keys);

        else if (this.partyIndex >= 0)
        {
            int size = game.player.getParty().getSize();
            int step = 0;

            if (keys.isPressed(Button.DOWN)) step = 1;
            if (keys.isPressed(Button.UP)) step = size - 1;

            if (step != 0)
            {
                this.partyIndex = (this.partyIndex + step) % size;
                show(game.player.getParty().getPokemon(this.partyIndex));
            }
        }

    }


    // -------------------- DRAWING -------------------- //


    @Override
    public void draw (Graphics2D g)
    {

        UiBox.drawBackground(g, 320, 240);
        UiBox.drawHeader(g, 320, "POKÉMON DETAILS");
        PixelFont.drawRight(g, "◀ " + PAGE_NAMES[this.page] + " ▶", 312, 5, UiBox.WHITE, UiBox.HEADER_DARK);

        // left side: the picture and the types
        UiBox.drawBox(g, 6, 26, 108, 108);
        g.drawImage(game.sprites.getFront(this.pokemon.getId()), 12, 32, null);

        UiBox.drawBox(g, 6, 138, 108, 84);
        PixelFont.drawShadow(g, PixelFont.fit(PokemonText.name(this.pokemon), 92), 15, 147, UiBox.TEXT, UiBox.TEXT_SHADOW);
        PixelFont.drawShadow(g, "Lv. " + this.pokemon.getLevel(), 15, 159, UiBox.TEXT, UiBox.TEXT_SHADOW);
        PixelFont.drawRight(g, "No. " + this.pokemon.getId(), 105, 159, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);
        UiBox.drawHpBar(g, 15, 171, 90, this.pokemon.getHp(), this.pokemon.getMaxHp());
        PixelFont.drawShadow(g, "HP", 15, 179, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);
        PixelFont.drawRight(g, this.pokemon.getHp() + "/" + this.pokemon.getMaxHp(), 105, 179, UiBox.TEXT, UiBox.TEXT_SHADOW);
        UiBox.drawType(g, this.pokemon.getType1(), 35, 192);
        UiBox.drawType(g, this.pokemon.getType2(), 35, 205);

        // right side: the page
        UiBox.drawBox(g, X, Y, W, 196);
        if (this.page == PAGE_STATS) drawStats(g);
        if (this.page == PAGE_MOVES) drawMoves(g);
        if (this.page == PAGE_MOVE_LIST) drawMoveList(g);

        String help = "◀▶ Page    X: Back";
        if (this.page == PAGE_MOVE_LIST) help = "▲▼ Scroll    " + help;
        else if (this.partyIndex >= 0) help = "▲▼ Next Pokémon    " + help;
        UiBox.drawFooter(g, 320, 240, help);

    }

    private void drawPair (Graphics2D g, String label, String value, int y)
    {
        PixelFont.drawShadow(g, label, X + 12, y, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);
        PixelFont.drawRight(g, value, X + W - 12, y, UiBox.TEXT, UiBox.TEXT_SHADOW);
    }

    private void drawStatRow (Graphics2D g, String label, int value, int iv, int y)
    {
        PixelFont.drawShadow(g, label, X + 12, y, UiBox.TEXT, UiBox.TEXT_SHADOW);
        PixelFont.drawRight(g, "" + value, X + 126, y, UiBox.TEXT, UiBox.TEXT_SHADOW);
        PixelFont.drawRight(g, "" + iv, X + W - 16, y, UiBox.TEXT_BLUE, UiBox.TEXT_SHADOW);
    }

    private void drawStats (Graphics2D g)
    {

        drawPair(g, "Rarity", PokemonText.rarity(this.pokemon), Y + 12);
        drawPair(g, "Generation", "" + this.pokemon.getGen(), Y + 26);
        // some Pokémon of level 1 have less than 0 EXP in the rules
        drawPair(g, "EXP", TrainerCardScreen.number(Math.max(0, this.pokemon.getExp())), Y + 40);
        drawPair(g, "To the next level", this.pokemon.getLevel() >= PokemonText.MAX_LEVEL ? "Max level" : TrainerCardScreen.number(PokemonText.expLeft(this.pokemon)), Y + 54);
        UiBox.drawExpBar(g, X + 12, Y + 67, W - 24, PokemonText.expPart(this.pokemon));

        g.setColor(UiBox.CARD_EDGE);
        g.fillRect(X + 10, Y + 80, W - 20, 1);

        PixelFont.drawRight(g, "STAT", X + 126, Y + 87, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);
        PixelFont.drawRight(g, "IV", X + W - 16, Y + 87, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);

        drawStatRow(g, "Max HP", this.pokemon.getMaxHp(), this.pokemon.getIvHp(), Y + 102);
        drawStatRow(g, "Attack", this.pokemon.getAtk(), this.pokemon.getIvAtk(), Y + 117);
        drawStatRow(g, "Defense", this.pokemon.getDfs(), this.pokemon.getIvDfs(), Y + 132);
        drawStatRow(g, "Speed", this.pokemon.getSpd(), this.pokemon.getIvSpd(), Y + 147);

        String evolution = this.pokemon.getEvolutionLevel() > 0 ? "Evolves at Lv. " + this.pokemon.getEvolutionLevel() : "Does not evolve by level";
        PixelFont.drawShadow(g, evolution, X + 12, Y + 172, UiBox.TEXT_BLUE, UiBox.TEXT_SHADOW);

    }

    // some moves have no accuracy in the data base: they never miss
    public static String accuracy (Move move)
    {
        return move.getAccuracy() <= 0 ? "-" : (int) move.getAccuracy() + "%";
    }

    // needs 178 x 26 pixels | isInList: leaves space on the right for the unlock level
    public static void drawMoveRow (Graphics2D g, Move move, int x, int y, boolean isUnlocked, boolean isInList)
    {

        UiBox.drawType(g, move.getType(), x, y);
        PixelFont.drawShadow(g, PokemonText.title(move.getName()), x + UiBox.TYPE_WIDTH + 5, y + 2, isUnlocked ? UiBox.TEXT : UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);

        PixelFont.draw(g, "Pow " + move.getPower(), x, y + 15, UiBox.TEXT_GREY);
        PixelFont.draw(g, "Acc " + accuracy(move), x + 48, y + 15, UiBox.TEXT_GREY);
        PixelFont.draw(g, (isInList ? "PP " + move.getMaxPP() : "PP " + move.getCurrentPP() + "/" + move.getMaxPP()), x + 98, y + 15, UiBox.TEXT_GREY);

    }

    private void drawMoves (Graphics2D g)
    {

        for (int i = 0; i < 4; i++)
        {

            int y = Y + 10 + i * 45;
            UiBox.drawCard(g, X + 8, y, W - 16, 41, false);

            Move move = this.pokemon.getMoveActivated()[i];
            if (move == null) PixelFont.drawCenter(g, "Empty", X + W / 2, y + 16, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);
            else drawMoveRow(g, move, X + 14, y + 8, true, false);

        }

    }

    private void drawMoveList (Graphics2D g)
    {

        int size = this.pokemon.getMoveList().size();

        if (size == 0)
        {
            PixelFont.drawCenter(g, "No other moves to learn.", X + W / 2, Y + 90, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);
            return;
        }

        int first = this.list.getFirstVisible(LIST_ROWS);

        for (int i = first; i < Math.min(size, first + LIST_ROWS); i++)
        {
            int y = Y + 7 + (i - first) * 30;
            Move move = this.pokemon.getMoveList().get(i);
            UiBox.drawCard(g, X + 6, y, W - 12, 29, i == this.list.getIndex());
            drawMoveRow(g, move, X + 10, y + 3, move.getUnlockedLevel() <= this.pokemon.getLevel(), true);
            PixelFont.drawRight(g, PokemonText.unlockLevel(move), X + W - 10, y + 18, UiBox.TEXT_BLUE, UiBox.TEXT_SHADOW);
        }

        UiBox.drawScrollMarks(g, X + W / 2, Y + 3, Y + 187, first > 0, first + LIST_ROWS < size);

    }

}
