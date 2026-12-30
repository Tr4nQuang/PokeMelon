/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class shows the trainer card: name, money, area, number of Pokémon and the 8 badges

 * Method Descriptions:
 * drawBadge: Draws the badge in colour when the player has it, and as a dark shape when it is still missing
 **/


package MenuView;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import Player.Player;
import Screen.Button;
import Screen.GameContext;
import Screen.GameScreen;
import Screen.Keys;
import Screen.PixelFont;


public class TrainerCardScreen extends GameScreen
{

    // the 8 badges, in the order of the text version (badge 1 is the first one, index 0 is not used)
    private static final String[] BADGES = {"rock", "water", "electric", "grass", "poison", "psychic", "fire", "ground"};


    public TrainerCardScreen (GameContext game)
    {
        super(game);
    }

    @Override
    public void update (Keys keys)
    {
        if (keys.isPressed(Button.A) || keys.isPressed(Button.B)) game.screens.close();
    }


    // -------------------- DRAWING -------------------- //


    // 10000 => "10,000"
    public static String number (int value)
    {
        return String.format(java.util.Locale.US, "%,d", value);
    }

    private boolean hasBadge (int badge)
    {
        boolean[] badges = game.player.getBadgeCount();
        return badges != null && badge < badges.length && badges[badge];
    }

    private void drawPair (Graphics2D g, String label, String value, int y)
    {
        PixelFont.drawShadow(g, label, 18, y, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);
        PixelFont.drawShadow(g, PixelFont.fit(value, 126), 92, y, UiBox.TEXT, UiBox.TEXT_SHADOW);
    }

    @Override
    public void draw (Graphics2D g)
    {

        Player player = game.player;

        UiBox.drawBackground(g, 320, 240);
        UiBox.drawHeader(g, 320, "TRAINER CARD");
        UiBox.drawBox(g, 6, 26, 308, 104);

        drawPair(g, "Name", PixelFont.clean(player.getName()), 40);
        drawPair(g, "PokéCoins", number(player.getMoney()), 56);
        drawPair(g, "Area", player.getCurrentArea() == null ? "Unknown" : PixelFont.clean(player.getCurrentArea().getName()), 72);
        drawPair(g, "Party", player.getParty().getSize() + " of 6", 88);
        drawPair(g, "In the boxes", "" + player.getBoxes().getSize(), 104);

        // picture of the first Pokémon
        UiBox.drawPanel(g, 224, 34, 82, 88, UiBox.CARD, UiBox.CARD_EDGE);
        if (player.getParty().getPokemon(0) != null)
        {
            java.awt.Shape oldClip = g.getClip();
            g.clipRect(226, 36, 78, 84);
            g.drawImage(game.sprites.getFront(player.getParty().getPokemon(0).getId()), 217, 28, null);
            g.setClip(oldClip);
        }

        // badges
        UiBox.drawBox(g, 6, 134, 308, 88);
        int count = 0;

        for (int badge = 1; badge <= BADGES.length; badge++)
        {
            if (hasBadge(badge)) count++;
            drawBadge(g, badge, 15 + (badge - 1) * 37, 158);
        }

        PixelFont.drawShadow(g, "BADGES", 18, 143, UiBox.TEXT_BLUE, UiBox.TEXT_SHADOW);
        PixelFont.drawRight(g, count + " of " + BADGES.length, 302, 143, UiBox.TEXT_GREY, UiBox.TEXT_SHADOW);

        UiBox.drawFooter(g, 320, 240, "X: Back");

    }

    private void drawBadge (Graphics2D g, int badge, int x, int y)
    {

        String type = BADGES[badge - 1];
        boolean isOwned = hasBadge(badge);

        UiBox.drawCard(g, x, y, 32, 34, isOwned);

        BufferedImage icon = game.assets.getIcon("badge_" + type);

        if (icon != null)
        {
            Composite old = g.getComposite();
            if (!isOwned) g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.28f));
            g.drawImage(icon, x + 16 - icon.getWidth() / 2, y + 17 - icon.getHeight() / 2, null);
            g.setComposite(old);
        }

        PixelFont.draw(g, type.substring(0, 1).toUpperCase() + type.substring(1), x + 16 - PixelFont.width(type) / 2, y + 40, isOwned ? UiBox.TEXT : UiBox.TEXT_GREY);

    }

}
