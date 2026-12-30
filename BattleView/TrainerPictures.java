/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Finds the big picture of a trainer for the start of a battle

 * Method Descriptions:
 * get: Returns the picture of a character. Without a character, the name of the trainer decides, so the same trainer always looks the same
 **/


package BattleView;

import java.awt.image.BufferedImage;

import Engine.GameFiles;


public class TrainerPictures
{

    // pictures in Assets/battle for trainers without a character
    private static final String[] DEFAULT_PICTURES = {"youngster", "lass", "hiker", "sailor", "scientist", "gentleman", "ace_trainer", "fisherman"};


    public static BufferedImage get (String character, String trainerName)
    {

        if (character != null && GameFiles.getGameFile("Assets/battle/trainer_" + character + ".png").exists()) return PictureTools.load("trainer_" + character);

        int index = Math.floorMod(trainerName == null ? 0 : trainerName.hashCode(), DEFAULT_PICTURES.length);
        return PictureTools.load("trainer_" + DEFAULT_PICTURES[index]);

    }

}
