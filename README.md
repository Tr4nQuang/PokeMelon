# PokeMelon

There are two versions of the game. They use the same rules and the same save file:

- `PokeMelon2D.java`: the 2D pixel version, in its own window
- `PokeMelon.java`: the text version, in the terminal

![The nine areas](docs/areas.png)

## How to run the 2D version

**VS Code:** open this folder and press Run on `PokeMelon2D.java`.

**Terminal** (Mac / Linux, from this folder):

```
javac -encoding UTF-8 -cp "lib/*" -sourcepath . -d bin PokeMelon2D.java
java -cp "lib/*:bin" PokeMelon2D
```

Windows: use `;` instead of `:` in the second line.

| Keys | What they do |
| --- | --- |
| Arrow keys or W A S D | walk, move the cursor (a short tap only turns around) |
| Z, Enter or Space | talk, choose |
| X, Backspace or Escape | go back |
| M, Tab or Escape | open the menu |
| Shift (hold) | run |
| F3 | show how smoothly the game is running |

The pictures of the Pokémon come from [PokeAPI](https://pokeapi.co). They are downloaded the first time they are needed and kept in `sprite_cache/`. Without internet, the game shows its own simple pictures instead.

The saved game is `player_save.txt`. It stays on your computer, because git ignores it. An old save from the text version also works here.

## How to give the game to friends

Friends do not need Java or VS Code. The `packaging/` folder makes a download for Windows, for new Macs and for older Intel Macs, with Java inside of it. GitHub does this for free:

1. On GitHub, open **Actions**, choose **Make the downloads** and press **Run workflow**. Type a version number that is higher than the last one.
2. After about 5 minutes there is a draft under **Releases**. Only you can see it. Press **Edit**, check it, and press **Publish release**.
3. Send friends the link of the Releases page.

In the downloaded app, the saved game is in the folder that the computer has for this (`Engine/GameFiles.java`), so it does not touch the `player_save.txt` of this folder.

## How to run the text version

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

- `maps/`: the walkable maps of the 2D version, one file for each area and room

## Which file holds what

### 2D version

| Folder | What is inside |
| --- | --- |
| `Screen/` | the window, the keys, the font, and the pile of screens that are open |
| `World/` | the map: walking, people, trainers, doors, wild grass, weather |
| `BattleView/` | the battle screen and the pictures of the Pokémon |
| `MenuView/` | title, menus, dialogs, and what happens inside of buildings |
| `Assets/` | the pictures |

The rules are not in these folders. The screens ask `Engine/Battle.java` to play one turn, and get back a list of `GameEvent` (for example "Pikachu lost 12 HP") that they show one after another.

**Where the Gym goes:** `enterGym` in `MenuView/WorldActions.java`. It is called when the player talks to the guide in the Gym Tower, and the comment there shows how to open a battle against a Gym Leader. The room is `Data_Base_files/maps/gym_tower.json`, and the pictures of the eight leaders are already there (`leader_rock`, `leader_water`, ...).

**How to change a map:** open a file in `Data_Base_files/maps/`. Every letter in `ground` is one cell, and `legend` says what the letter means. `Screen/MapCheck.java` looks for mistakes in all maps. `cars` lists the cars that drive around, with the corners of their round trip.

### Text version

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
