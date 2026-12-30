/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class remembers which option of a list or a grid is selected, and moves the selection with the arrow keys

 * Method Descriptions:
 * MenuCursor: Creates a cursor for a grid with a number of columns (1 column = a normal list)
 * update: Moves the selection when an arrow key is pressed. Returns true if it moved
 * getIndex & setIndex: Read and change the selected option (0 is the first one)
 * setCount: Changes the number of options (the selection stays inside the list)
 * getFirstVisible: Returns the first row to draw when only some of the rows fit on the screen
 **/


package MenuView;

import Screen.Button;
import Screen.Keys;


public class MenuCursor
{

    // -------------------- FIELDS -------------------- //


    private final int columns;
    private int count;
    private int index = 0;
    private int firstVisible = 0;


    // -------------------- CONSTRUCTORS -------------------- //


    public MenuCursor (int count, int columns)
    {
        this.count = count;
        this.columns = columns;
    }


    // -------------------- GETTERS & SETTERS -------------------- //


    public int getIndex ()
    {
        return this.index;
    }

    public void setIndex (int index)
    {
        this.index = Math.max(0, Math.min(index, this.count - 1));
    }

    public void setCount (int count)
    {
        this.count = count;
        setIndex(this.index);
    }


    // -------------------- OPERATIONS -------------------- //


    public boolean update (Keys keys)
    {

        if (this.count <= 1) return false;

        int before = this.index;

        if (keys.isRepeated(Button.DOWN)) move(this.columns);
        if (keys.isRepeated(Button.UP)) move(-this.columns);

        if (this.columns > 1)
        {
            if (keys.isRepeated(Button.RIGHT)) move(1);
            if (keys.isRepeated(Button.LEFT)) move(-1);
        }

        return this.index != before;

    }

    private void move (int step)
    {

        int next = this.index + step;

        if (next >= 0 && next < this.count) this.index = next;

        // a list goes around: after the last option comes the first one
        else if (this.columns == 1) this.index = (next + this.count) % this.count;

        // a grid whose last row is not full: go down to the last option
        else if (step == this.columns && this.index / this.columns < (this.count - 1) / this.columns) this.index = this.count - 1;

    }

    // rows: how many rows fit on the screen
    public int getFirstVisible (int rows)
    {

        int row = this.index / this.columns;

        if (row < this.firstVisible) this.firstVisible = row;
        if (row >= this.firstVisible + rows) this.firstVisible = row - rows + 1;

        int totalRows = (this.count + this.columns - 1) / this.columns;
        this.firstVisible = Math.max(0, Math.min(this.firstVisible, totalRows - rows));

        return this.firstVisible;

    }

}
