# Notes for coding agents

Parchment Atlas Book is a small **Fabric** companion mod for [Parchment Atlas](https://github.com/MylesGit/parchment-atlas):
it adds an Atlas item you have to carry to use Parchment Atlas's map and minimap. It supports Minecraft **26.2 and
26.3**, one jar per version, and is installed on both the client and the server (it adds an item).

Read the [README](README.md) first: it says what the mod does for players and lists the config options.

## Layout

| Path | What's in it |
|---|---|
| `src/main/java/.../parchmentatlasbook/` | the common entrypoint (the Atlas item, the `atlases` tag, the presence payload that tells clients the server has the mod) |
| `src/main/java/.../parchmentatlasbook/client/` | client-only code: `AtlasGate` (everything that touches Parchment Atlas) and `BookConfig` |
| `src/parchmentAtlasApi/` | compile-time stand-ins for the Parchment Atlas classes the mod uses. Never packaged: the real ones are used at runtime |
| `versions/<mc>.properties` | Minecraft and Fabric API versions per supported game version |

## Build

```sh
./gradlew build                # Minecraft 26.2
./gradlew build -Pmc=26.3      # Minecraft 26.3
./gradlew runClient            # a development client; put a Parchment Atlas jar in run/mods to test the gate
```

The build needs JDK 25 and network access to the Fabric maven. If you can't run it, say so plainly and leave the
compile check to CI on the pull request. Never report a build as passing when it didn't run. The gate itself can
only be checked in game.

GitHub Actions (`.github/workflows/build.yml`) builds both versions on each pull request and push to `main`, checks
each jar's contents (including that no Parchment Atlas stand-in classes were packaged) and attaches the jars to the
run. **Boot test** (`boot.yml`, run by hand from the Actions tab) starts the real client with the latest Parchment
Atlas release, and a dedicated server, for each version: worth running before a release or after Parchment Atlas or
Minecraft updates.

## Rules that are easy to break

- **No mixins into Parchment Atlas.** The gate works through Parchment Atlas's public fields and Fabric API: it
  drains Parchment Atlas's key presses at the start of the tick and wraps its minimap HUD element. Prefer that kind
  of hook when Parchment Atlas adds a new way to see the map.
- **Stand-ins match the real thing.** A Parchment Atlas class, field or method used here must be added to
  `src/parchmentAtlasApi` with the same name and type as in Parchment Atlas's source. Check it there, not from memory.
- **Older Parchment Atlas versions must not crash.** Anything newer than the first Parchment Atlas release the mod
  supported is looked up with a fallback (catch `NoSuchFieldError`, or the registry's "not found") and one log line.
- **Parchment Atlas is optional.** `AtlasGate` is only loaded when it's installed. Nothing else may refer to its classes.
- **A server without the Book leaves the map unlocked**, since there's no way to get an Atlas there (`canUseMap`).
- **Text:** every player-facing string goes in `src/main/resources/assets/parchment_atlas_book/lang/en_us.json`, in
  American English.
- **Config:** a new option goes in `BookConfig` with a default that existing config files pick up, and in the
  README's config table.
- **Art:** credit it in `CREDITS.md` with its license. The Atlas texture is GPL-3.0, from Map Atlases.

## Code style

- Tabs for indentation, as in the existing code.
- Javadoc on classes and non-obvious members, in plain English, saying what something is for and why it works the
  way it does. Comments describe the code as it is, not its history.

## Commits and pull requests

- One change per pull request. Fill in `.github/pull_request_template.md`, including before and after screenshots
  for anything visible in game.
- Add a line under **Unreleased** in `CHANGELOG.md` for anything players will notice, and update the README to match.
- Commit messages and pull request text say what changed for players and why.
- **Disclose that an agent wrote the work.** Every commit and pull request you write must state that it was
  written by an AI agent, not a human, and name the agent and model with their versions. End each commit message
  with a trailer, and put the same line at the top of each pull request description:

  ```
  Written-by-agent: <agent name and version>, <model name and version>
  ```

  For example `Written-by-agent: ExampleAgent 1.4.0, ExampleModel 3 (example-model-3)`. Use your real versions;
  if you can't find one, write "version unknown" rather than guessing.
- Don't push, open, or edit a pull request, and don't bump `mod_version` or tag a release, unless the maintainer
  asked for that specific step.

## Releasing

Versions follow [Semantic Versioning](https://semver.org/), bumped once per release (not per pull request) by the
biggest change in it: patch for fixes only, minor for anything players can notice (an option, a new thing gated),
major for something that breaks (a dropped Minecraft version, a config that stops loading). To release:

1. Rename **Unreleased** in `CHANGELOG.md` to the new version (`## 1.1.0`) and start a fresh, empty **Unreleased** above it.
2. Set `mod_version` in `gradle.properties` to the same version, and merge that to `main`.
3. Publish a GitHub release with a new tag `v` + the version (`v1.1.0`), targeting `main`.

Creating the tag starts `.github/workflows/publish.yml`: it builds both versions, uploads them to Modrinth and
CurseForge (each skipped while its project id in `gradle.properties` is empty) with that version's changelog section,
and attaches the jars to the GitHub release. It stops if the tag doesn't match `mod_version`, or if `CHANGELOG.md`
has no section for the version.
