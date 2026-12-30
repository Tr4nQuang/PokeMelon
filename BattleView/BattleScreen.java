/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: PLACEHOLDER. Battle: 1-4 are not drawn, A attacks with the first move, B runs
 **/


package BattleView;

import java.awt.*;
import java.util.ArrayList;
import java.util.function.Consumer;
import Engine.*;
import Screen.*;
import MenuView.*;
import Screen.Button;

public class BattleScreen extends GameScreen
{
    private Battle battle; private Consumer<BattleResult> whenDone; private ArrayList<GameEvent> events = new ArrayList<GameEvent>(); private String text = "";
    public BattleScreen (GameContext game, Battle battle, Consumer<BattleResult> whenDone) { super(game); this.battle = battle; this.whenDone = whenDone; }
    @Override public void update (Keys keys)
    {
        if (!events.isEmpty()) { if (keys.isPressed(Button.A)) { text = events.remove(0).text; } return; }
        if (battle.getResult() != null) { if (keys.isPressed(Button.A)) { game.screens.close(); whenDone.accept(battle.getResult()); } return; }
        if (!battle.isPlayerTurn()) { events = battle.playEnemyTurn(); return; }
        text = "What will you do?";
        if (keys.isPressed(Button.A)) events = battle.playMove(battle.hasUsableMove(battle.getPlayerPokemon()) ? 0 : Battle.STRUGGLE);
        if (keys.isPressed(Button.B)) events = battle.playRun();
    }
    @Override public void draw (Graphics2D g)
    {
        g.setColor(new Color(0x9fd8a8)); g.fillRect(0, 0, WIDTH, HEIGHT);
        if (battle.getEnemyPokemon() != null) PixelFont.draw(g, battle.getEnemyPokemon().getName() + " Lv" + battle.getEnemyPokemon().getLevel() + " HP " + battle.getEnemyPokemon().getHp(), 170, 20, Color.BLACK);
        if (battle.getPlayerPokemon() != null) PixelFont.draw(g, battle.getPlayerPokemon().getName() + " Lv" + battle.getPlayerPokemon().getLevel() + " HP " + battle.getPlayerPokemon().getHp(), 10, 140, Color.BLACK);
        UiBox.drawBox(g, 0, 190, 320, 50); PixelFont.draw(g, text, 12, 206, Color.BLACK);
    }
}
