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
