/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Remembers which buttons the player is holding, and which ones were pressed since the last update

 * Method Descriptions:
 * keyPressed, keyReleased, keyTyped: Called by the window whenever a key of the keyboard moves
 * press, release, type: The same, but for a Button (GameTester uses them to play the game by itself)
 * isHeld: Returns true as long as the button is down
 * isPressed: Returns true only in the first update after the button went down
 * isRepeated: Like isPressed, but it comes again and again while the button is held (for moving through a list)
 * getTyped: Returns the letters that were typed since the last update
 * endUpdate: Forgets the new presses, and counts how long each button has been held
 * releaseAll: Lets go of every button (used when the window loses the focus)
 **/


package Screen;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.EnumSet;


public class Keys extends KeyAdapter
{

    // -------------------- FIELDS -------------------- //


    private static final int REPEAT_DELAY = 20;  // updates before a held button starts to repeat
    private static final int REPEAT_SPEED = 6;   // updates between two repeats

    private EnumSet<Button> held = EnumSet.noneOf(Button.class);
    private EnumSet<Button> pressed = EnumSet.noneOf(Button.class);
    private int[] heldTime = new int[Button.values().length];
    private StringBuilder typed = new StringBuilder();


    // -------------------- KEYBOARD -------------------- //


    // find the buttons of a key (one key can be several buttons: Escape is both "go back" and "open the menu")
    private static EnumSet<Button> getButtons (int keyCode)
    {
        switch (keyCode)
        {
            case KeyEvent.VK_UP:    case KeyEvent.VK_W: return EnumSet.of(Button.UP);
            case KeyEvent.VK_DOWN:  case KeyEvent.VK_S: return EnumSet.of(Button.DOWN);
            case KeyEvent.VK_LEFT:  case KeyEvent.VK_A: return EnumSet.of(Button.LEFT);
            case KeyEvent.VK_RIGHT: case KeyEvent.VK_D: return EnumSet.of(Button.RIGHT);

            case KeyEvent.VK_Z: case KeyEvent.VK_SPACE: return EnumSet.of(Button.A);
            case KeyEvent.VK_ENTER:                     return EnumSet.of(Button.A, Button.ENTER);
            case KeyEvent.VK_X:                         return EnumSet.of(Button.B);
            case KeyEvent.VK_BACK_SPACE:                return EnumSet.of(Button.B, Button.BACKSPACE);
            case KeyEvent.VK_ESCAPE:                    return EnumSet.of(Button.B, Button.MENU, Button.ESCAPE);
            case KeyEvent.VK_M: case KeyEvent.VK_TAB:   return EnumSet.of(Button.MENU);
            case KeyEvent.VK_SHIFT:                     return EnumSet.of(Button.RUN);

            default: return EnumSet.noneOf(Button.class);
        }
    }

    @Override
    public void keyPressed (KeyEvent event)
    {
        // shortcuts of the computer (for example Cmd + S) do not belong to the game, and macOS does not always report their release
        if (event.isMetaDown() || event.isControlDown() || event.isAltDown())
        {
            releaseAll(); // also of the keys that were held before, otherwise the player could keep on walking
            return;
        }

        for (Button button : getButtons(event.getKeyCode())) press(button);
    }

    @Override
    public void keyReleased (KeyEvent event)
    {
        for (Button button : getButtons(event.getKeyCode())) release(button);
    }

    @Override
    public void keyTyped (KeyEvent event)
    {
        type(String.valueOf(event.getKeyChar()));
    }


    // -------------------- CHANGING -------------------- //


    public void press (Button button)
    {

        // the keyboard sends the same press again and again while a key is held => only count the first one
        if (this.held.contains(button)) return;

        this.held.add(button);
        this.pressed.add(button);
        this.heldTime[button.ordinal()] = 0;

    }

    public void release (Button button)
    {
        this.held.remove(button);
    }

    public void releaseAll ()
    {
        this.held.clear();
        this.pressed.clear();
        this.typed.setLength(0);
    }

    public void type (String text)
    {
        for (char c : text.toCharArray())
        {
            // skip the invisible letters (Enter, Backspace, ...)
            if (!Character.isISOControl(c) && c != KeyEvent.CHAR_UNDEFINED) this.typed.append(c);
        }
    }

    public void endUpdate ()
    {
        this.pressed.clear();
        this.typed.setLength(0);
        for (Button button : this.held) this.heldTime[button.ordinal()]++;
    }


    // -------------------- GETTERS -------------------- //


    public boolean isHeld (Button button)
    {
        return this.held.contains(button);
    }

    public boolean isPressed (Button button)
    {
        return this.pressed.contains(button);
    }

    public boolean isRepeated (Button button)
    {
        int time = this.heldTime[button.ordinal()];
        return isPressed(button) || (isHeld(button) && time >= REPEAT_DELAY && (time - REPEAT_DELAY) % REPEAT_SPEED == 0);
    }

    public int getHeldTime (Button button)
    {
        return this.heldTime[button.ordinal()];
    }

    public String getTyped ()
    {
        return this.typed.toString();
    }

}
