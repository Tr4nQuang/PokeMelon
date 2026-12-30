/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: This class stores the small methods that every menu needs for reading what the player types

 * Method Descriptions:
 * parseInt: Helper method to convert string inputs into integer values (-1 if the input is not a number)
 * waitForEnter: Pauses execution and waits for player input to proceed
 **/


package Menu;

import java.util.Scanner;


public class InputHelper
{

	public static int parseInt (String inpuString)
    {

        // empty input (just pressing Enter) or a lonely "-" is not a number => invalid
        if (inpuString.isEmpty() || inpuString.equals("-")) return -1;

        int ans = 0;
        int coef = 1;

        for (int i = 0; i < inpuString.length(); i++)
        {

            char c = inpuString.charAt(i);

            if (i == 0 && c == '-') coef *= -1;

            else if ('0' <= c && c <= '9') ans = ans * 10 + (c - '0');

            else
            {
                System.out.println ("parseInt Error: this string does not contain a valid int");
                return -1;
            }

        }

        return ans * coef;

    }

	public static void waitForEnter(Scanner scan)
	{
		System.out.print("\nPress Enter to continue...");
		scan.nextLine();
	}

}
