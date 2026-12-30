/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Shows the information box of a wild Pokémon when it has arrived on the field

 * Method Descriptions:
 * update: Shows the box and is finished at once
 **/


package BattleView;

import Screen.Keys;


public class ShowInfoStep extends BattleStep
{

    @Override
    public boolean update (BattleScene scene, Keys keys)
    {
        scene.getBattler(false).isInfoVisible = true;
        return true;
    }

}
