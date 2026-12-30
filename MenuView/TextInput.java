/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class holds a text that the player is typing (the name, or a gift code)

 * Method Descriptions:
 * TextInput: Creates an empty text with a maximum length
 * waitForRelease: Ignores the keyboard until every button is up. The keyboard repeats the letter of a held key, so holding Z to close a text would type "zzz"
 * update: Adds the typed letters, and removes the last one with Backspace
 **/


package MenuView;

import Screen.Button;
import Screen.Keys;
import Screen.PixelFont;


public class TextInput
{

    // -------------------- FIELDS -------------------- //


    private final int maxLength;
    private String text = "";
    private boolean isWaiting = true;


    // -------------------- CONSTRUCTORS -------------------- //


    public TextInput (int maxLength)
    {
        this.maxLength = maxLength;
    }


    // -------------------- TYPING -------------------- //


    public void waitForRelease ()
    {
        this.isWaiting = true;
    }

    public void update (Keys keys)
    {

        if (this.isWaiting)
        {
            this.isWaiting = isAnyHeld(keys);
            if (this.isWaiting) return;
        }

        for (char c : keys.getTyped().toCharArray())
        {
            if (this.text.length() < this.maxLength && PixelFont.canDraw(c)) this.text += c;
        }

        if (keys.isRepeated(Button.BACKSPACE) && !this.text.isEmpty()) this.text = this.text.substring(0, this.text.length() - 1);

    }

    private static boolean isAnyHeld (Keys keys)
    {
        for (Button button : Button.values())
        {
            if (keys.isHeld(button)) return true;
        }
        return false;
    }


    // -------------------- GETTERS & SETTERS -------------------- //


    public String getText ()
    {
        return this.text;
    }

    public void setText (String text)
    {
        this.text = text;
    }

}
