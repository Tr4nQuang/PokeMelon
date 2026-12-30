# PokeMelon

## How to run

**VS Code:** open this folder and press Run on `PokeMelon.java`. The library in `lib/` is picked up automatically.

**Terminal:** run these from this folder.

Mac / Linux:

```
javac -cp "lib/*" -sourcepath . -d bin PokeMelon.java
java -cp "lib/*:bin" PokeMelon
```

Windows (uses `;` instead of `:`):

```
javac -encoding UTF-8 -cp "lib/*" -sourcepath . -d bin PokeMelon.java
java -cp "lib/*;bin" PokeMelon
```

## Game data

The game data is in `Data_Base_files/`, as JSON:

- `pokemon_dataBase.json`: every Pokémon, including the moves it can learn
- `move_dataBase.json`: every move
- `item_dataBase.json`: every item
- `map_dataBase.json`: every area and which areas it connects to

`Engine/JsonLoader.java` reads these files using the [Gson](https://github.com/google/gson) library.

## Which file holds what

`PokeMelon.java` starts the game and shows the main menu. Each option of the main menu is in its own file:

| Option | File |
| --- | --- |
| 1. Catch wild Pokémon, 2. Fight NPCs | `Menu/BattleMenu.java` |
| 3. Enter building | `Map/BuildingManager.java`, then `Map/PokemonCentre.java` or `Map/GymTower.java` |
| 4. Take bus | `Menu/BusMenu.java` |
| 5. Manage party | `Menu/PartyMenu.java` |
| 6. Inventory | `Menu/InventoryMenu.java` |
| 7. Save game, 0. Exit game | `Menu/SaveMenu.java` |
| 8. Gift code | `Menu/GiftCodeMenu.java` |

These files are shared by the menus:

- `Menu/MenuOption.java`: the number of every menu option, as a name (for example `MenuOption.BATTLE_FIGHT`)
- `Menu/InputHelper.java`: reads what the player types
- `Engine/DisplayMachine.java`: prints the menus on the screen
- `Engine/Battle.java`: the rules of a battle (damage, turns, using items)
