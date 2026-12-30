/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Asks the player which move is replaced by a new one, and waits for the answer

 * Method Descriptions:
 * start: Opens the screen with the moves
 * update: Is finished when the player has chosen and the message about it was shown
 **/


package BattleView;

import MenuView.MoveChoiceScreen;
import Move.Move;
import Pokemon.Pokemon;
import Screen.GameContext;
import Screen.Keys;


public class ReplaceMoveStep extends BattleStep
{

    private static final int NO_ANSWER = -2;
    private static final int KEEP_MOVES = -1;

    private GameContext game;
    private Pokemon pokemon;
    private Move newMove;

    private int slot = NO_ANSWER;
    private MessageStep result = null;


    public ReplaceMoveStep (GameContext game, Pokemon pokemon, Move newMove)
    {
        this.game = game;
        this.pokemon = pokemon;
        this.newMove = newMove;
    }

    @Override
    public void start (BattleScene scene)
    {
        this.game.screens.open(new MoveChoiceScreen(this.game, this.pokemon, this.newMove, answer -> this.slot = answer));
    }

    @Override
    public boolean canBeSpedUp ()
    {
        return false;
    }

    @Override
    public boolean update (BattleScene scene, Keys keys)
    {

        if (this.slot == NO_ANSWER) return false;

        if (this.result == null)
        {

            String name = PokemonNames.ofPokemon(this.pokemon.getName());
            String moveName = PokemonNames.ofMove(this.newMove);

            if (this.slot == KEEP_MOVES)
            {
                this.result = new MessageStep(name + " did not learn " + moveName + ". You can still teach it in the party menu.", 0, true);
            }

            else
            {
                String oldMoveName = PokemonNames.ofMove(this.pokemon.getMoveActivated()[this.slot]);
                this.pokemon.replaceMoveAt(this.slot, this.newMove);
                this.result = new MessageStep(name + " put away " + oldMoveName + " and learned " + moveName + "!", 0, true);
            }

        }

        return this.result.update(scene, keys);

    }

}
