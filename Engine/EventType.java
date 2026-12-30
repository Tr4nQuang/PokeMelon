/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: Every kind of GameEvent. An "enum" is a list of names: a variable of type EventType can only be one of the names below
 **/


package Engine;


public enum EventType
{

    MESSAGE,                 // just a text

    // battle
    MOVE_USED,               // move
    HP_CHANGED,              // hpBefore, hpAfter, maxHp, isCritical
    EFFECTIVENESS,           // effectiveness
    FAINTED,
    SENT_OUT,                // hpAfter, maxHp, level
    ITEM_USED,               // itemId
    BALL_THROWN,             // itemId, amount (shakes: 0 -> 4)
    CAUGHT,                  // amount (1: went to the party, 0: went to the boxes)
    BROKE_FREE,

    // growing
    EXP_GAINED,              // amount, expBefore, expAfter, level
    LEVEL_UP,                // level, oldLevel, hpAfter, maxHp, statsBefore, statsAfter
    EVOLVED,                 // oldId, newId, oldName
    MOVE_LEARNED,            // move
    CHOOSE_MOVE_TO_REPLACE,  // move (ask the player, then call pokemon.replaceMoveAt)

    // the end of the battle
    RAN_AWAY,
    RUN_FAILED,
    WON,
    LOST

}
