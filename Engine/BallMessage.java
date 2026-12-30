/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Stores the messages that are shown when a Pokémon breaks out of a ball (both versions of the game use them)

 * Method Descriptions:
 * getBreakFree: Returns the message for the number of times that the ball shook (0 -> 3)
 **/


package Engine;


public class BallMessage
{

    private static final String[] BREAK_FREE = {
        "Oh no! The Pokémon broke free!",
        "Aww! It appeared to be caught!",
        "Aaargh! Almost had it!",
        "Gaaarrhhhh! So close!"
    };


    public static String getBreakFree (int shakes)
    {
        return BREAK_FREE[shakes];
    }

}
