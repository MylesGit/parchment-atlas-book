# Parchment Atlas Book

A companion mod for [Parchment Atlas](https://github.com/MylesGit/parchment-atlas): your map is no longer free. You have to
carry an **Atlas** to open it — so it can be lost on death, left behind in a chest, or stolen, and getting one early
becomes a real goal.

- **Craft it:** Book + Map + Compass (shapeless). The recipe unlocks once you've held a map and a compass.
- **Open the map:** press Parchment Atlas's key (default `M`) while carrying an Atlas, or right-click the Atlas.
- **No Atlas:** the key does nothing except show "You need an Atlas to read your map". If you stop carrying one with
  the map open (dropping it, putting it in a chest), the map closes.
- **The minimap too:** Parchment Atlas's minimap only shows while you carry an Atlas (in your hand, with
  `"HAND"`), and its show/hide and zoom keys wait until you have one.
- **Your map data is untouched.** Parchment Atlas still maps every chunk you visit; the Atlas only controls whether you
  can look at it.

## Install

Install on **both the client and the server** (it adds an item). Parchment Atlas itself stays client-only.
Requires Fabric Loader and Fabric API. Minecraft 26.2 and 26.3, one jar per version.

On a server that doesn't have this mod there's no way to get an Atlas, so the map stays unlocked there.

## Config

`config/parchment_atlas_book.json` (client):

| Option | Default | |
|---|---|---|
| `requirement` | `"INVENTORY"` | `"INVENTORY"`: an Atlas anywhere in your inventory. `"HAND"`: it has to be in your main hand or offhand. |
| `closeMapWhenLost` | `true` | Close the map if you stop carrying an Atlas while it's open. |
| `hideMinimapWithoutAtlas` | `true` | Hide the minimap while you aren't carrying an Atlas. |
| `spectatorsBypass` | `true` | Spectators (who have no inventory) can open the map without one. |

## For pack makers

Any item in the `parchment_atlas_book:atlases` item tag counts as an Atlas.

## Building

```
./gradlew build            # Minecraft 26.2
./gradlew build -Pmc=26.3  # Minecraft 26.3
```

Needs JDK 25. The jar ends up in `build/libs/`. Parchment Atlas isn't needed to build: `src/parchmentAtlasApi` holds
compile-time stand-ins for the two Parchment Atlas classes this mod uses.

## Contributing

Changes go in through pull requests, using the template in `.github/pull_request_template.md`. Anything players will
notice gets a line under **Unreleased** in `CHANGELOG.md`. [AGENTS.md](AGENTS.md) has the rules for coding agents,
including that agent-written commits and pull requests say so.

## License

Code: LGPL-3.0-or-later. The Atlas texture is from [Map Atlases](https://github.com/Pepperoni-Jabroni/MapAtlases) by
Pepperoni-Jabroni (GPL-3.0). License texts in [LICENSE](LICENSE) and [COPYING](COPYING) (the GNU GPL, which the LGPL
builds on, and the texture's license). See `CREDITS.md`.
