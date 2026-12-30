/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: The buttons of the 2D game. The class Keys decides which keys of the keyboard belong to each button
 **/


package Screen;


public enum Button
{

    UP, DOWN, LEFT, RIGHT,       // arrow keys or W A S D
    A,                           // yes, talk, choose:  Z, Enter or Space
    B,                           // no, go back:        X, Backspace or Escape
    MENU,                        // open the menu:      M, Tab or Escape
    RUN,                         // run while held:     Shift
    ENTER, BACKSPACE, ESCAPE     // only used while the player types a name

}
