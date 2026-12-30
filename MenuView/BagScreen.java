/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class shows the bag, with one pocket per item category. It works outside of a battle (items are used at once) and in a battle

 * Method Descriptions:
 * BagScreen: Outside of a battle, battle and whenDone are null. In a battle, whenDone receives the item and its target, and BattleScreen uses the item
 * update: Left & right change the pocket, up & down change the item, A uses the item
 * useItem: Checks if the item makes sense here, and asks for the Pokémon
 * isRefused: Checks if the item did nothing (for example a Potion at full HP). Then there is no animation, only a message
 * finish: Uses the item (outside of a battle), or gives the choice to the battle
 **/


package MenuView;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.function.BiConsumer;

import BattleView.EventScreen;
import Engine.Battle;
import Engine.EventType;
import Engine.GameEvent;
import Inventory.Inventory;
import Inventory.Item;
import Pokemon.Pokemon;
import Screen.Button;
import Screen.GameContext;
import Screen.GameScreen;
import Screen.Keys;
import Screen.PixelFont;


public class BagScreen extends GameScreen
{

    // -------------------- FIELDS -------------------- //


    public static final int NO_ITEM = 0; // whenDone receives this when the player goes back

    // categories of the items (same numbers as in item_dataBase.json)
    private static final int CATEGORY_CAPTURE = 3;
    private static final int CATEGORY_EXP = 4;
    private static final int LAST_ITEM = 15;

    private static final String[] POCKETS = {"HEAL", "REVIVE", "BALLS", "CANDY"};

    private static int lastPocket = 0; // the bag opens at the pocket that was used last

    private final Battle battle;                           // null outside of a battle
    private final BiConsumer<Integer, Pokemon> whenDone;   // null outside of a battle

    private int pocket = lastPocket;
    private ArrayList<Integer> items = new ArrayList<>();  // ids of the items in the pocket
    private final MenuCursor cursor = new MenuCursor(1, 1);


    // -------------------- CONSTRUCTORS -------------------- //


    public BagScreen (GameContext game, Battle battle, BiConsumer<Integer, Pokemon> whenDone)
    {
        super(game);
        this.battle = battle;
        this.whenDone = whenDone;
        openPocket(this.pocket);
    }

    private void openPocket (int pocket)
    {

        this.pocket = pocket;
        lastPocket = pocket;
        this.items.clear();

        for (int id = 1; id <= LAST_ITEM; id++)
        {
            Item item = bag().getItem(id);
            if (item != null && item.getCategory() == pocket + 1) this.items.add(id); // categories start at 1
        }

        this.cursor.setCount(this.items.size());
        this.cursor.setIndex(0);

    }

    private Inventory bag ()
    {
        return game.player.getInventory();
    }

    private int selectedId ()
    {
        return this.items.get(this.cursor.getIndex());
    }


    // -------------------- GAME LOOP -------------------- //


    @Override
    public void update (Keys keys)
    {

        if (keys.isPressed(Button.B))
        {
            game.screens.close();
            if (this.whenDone != null) this.whenDone.accept(NO_ITEM, null);
            return;
        }

        if (keys.isPressed(Button.LEFT)) openPocket((this.pocket + POCKETS.length - 1) % POCKETS.length);
        if (keys.isPressed(Button.RIGHT)) openPocket((this.pocket + 1) % POCKETS.length);

        this.cursor.update(keys);

        if (keys.isPressed(Button.A)) useItem(selectedId());

    }

    private void useItem (int id)
    {

        Item item = bag().getItem(id);
        String name = PixelFont.clean(item.getName());

        if (bag().getItemAmount(id) <= 0)
        {
            showMessage("You don't have any " + name + ".");
            return;
        }

        if (item.getCategory() == CATEGORY_CAPTURE)
        {
            if (this.battle == null) showMessage("There is no wild Pokémon to catch here.");
            else if (!this.battle.getIsWildPokemon()) showMessage("You cannot catch the Pokémon of another trainer!");
            else finish(id, this.battle.getEnemyPokemon());
            return;
        }

        if (item.getCategory() == CATEGORY_EXP && this.battle != null)
        {
            showMessage(name + " cannot be used in a battle.");
            return;
        }

        // the other items need a Pokémon of the party
        PartyScreen party = new PartyScreen(game, PartyScreen.CHOOSE_ANY, index ->
        {
            if (index >= 0) finish(id, game.player.getParty().getPokemon(index));
        });

        if (this.battle != null) party.setActive(this.battle.getPlayerPokemon());
        game.screens.open(party);

    }

    private void finish (int id, Pokemon target)
    {

        if (this.battle != null)
        {
            game.screens.close();
            this.whenDone.accept(id, target);
        }

        else
        {
            ArrayList<GameEvent> events = Battle.playItemOutside(game.player, id, target);

            if (isRefused(events)) showMessage(events.get(0).text);
            else game.screens.open(new EventScreen(game, events, () -> {}));
        }

    }

    private static boolean isRefused (ArrayList<GameEvent> events)
    {
        return events.size() == 1 && events.get(0).type == EventType.MESSAGE && events.get(0).pokemon == null;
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
        UiBox.drawHeader(g, 320, "BAG");
        PixelFont.drawRight(g, "◀ Pocket ▶", 312, 5, UiBox.WHITE, UiBox.HEADER_DARK);

        // the 4 pockets
        for (int i = 0; i < POCKETS.length; i++)
        {
            boolean isOpen = i == this.pocket;
            UiBox.drawPanel(g, 6 + i * 46, 26, 44, isOpen ? 20 : 16, isOpen ? UiBox.HEADER : UiBox.CARD, UiBox.FRAME_DARK);
            PixelFont.draw(g, POCKETS[i], 6 + i * 46 + 22 - PixelFont.width(POCKETS[i]) / 2, 31, isOpen ? UiBox.WHITE : UiBox.TEXT_GREY);
        }

        UiBox.drawBox(g, 4, 43, 188, 142);

        for (int i = 0; i < this.items.size(); i++) drawItem(g, i);

        // the party, to see who needs help
        UiBox.drawBox(g, 194, 26, 122, 159);

        for (int i = 0; i < 6; i++)
        {
            Pokemon pokemon = game.player.getParty().getPokemon(i);
            if (pokemon == null) continue;

            int y = 34 + i * 24;
            boolean isFainted = pokemon.getHp() <= 0;
            PixelFont.drawShadow(g, PixelFont.fit(PokemonText.name(pokemon), 74), 203, y, isFainted ? UiBox.TEXT_RED : UiBox.TEXT, UiBox.TEXT_SHADOW);
            PixelFont.drawRight(g, "Lv" + pokemon.getLevel(), 308, y, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);
            UiBox.drawHpBar(g, 203, y + 12, 50, pokemon.getHp(), pokemon.getMaxHp());
            PixelFont.drawRight(g, pokemon.getHp() + "/" + pokemon.getMaxHp(), 308, y + 11, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);
        }

        // description of the item
        UiBox.drawBox(g, 4, 187, 312, 36);
        String[] lines = PixelFont.wrap(PixelFont.clean(bag().getItem(selectedId()).getDescription()) + ".", 286);
        for (int i = 0; i < Math.min(2, lines.length); i++)
        {
            PixelFont.drawShadow(g, lines[i], 16, (lines.length > 1 ? 194 : 201) + i * PixelFont.LINE, UiBox.TEXT, UiBox.TEXT_SHADOW);
        }

        UiBox.drawFooter(g, 320, 240, "◀▶ Pocket    ▲▼ Item    Z: Use    X: Back");

    }

    private void drawItem (Graphics2D g, int i)
    {

        int id = this.items.get(i);
        int amount = bag().getItemAmount(id);
        int y = 51 + i * 26;

        UiBox.drawCard(g, 11, y, 174, 24, i == this.cursor.getIndex());

        BufferedImage icon = game.assets.getIcon("item_" + id);
        if (icon != null) g.drawImage(icon, 16, y + 4, null);

        PixelFont.drawShadow(g, PixelFont.clean(bag().getItem(id).getName()), 38, y + 8, amount > 0 ? UiBox.TEXT : UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);
        PixelFont.drawRight(g, "×" + amount, 179, y + 8, amount > 0 ? UiBox.TEXT : UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);

    }

}
