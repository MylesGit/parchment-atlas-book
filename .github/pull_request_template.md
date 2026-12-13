<!-- Thanks for contributing to Parchment Atlas Book! Delete any section or checklist line that doesn't apply. -->

## What this changes

<!-- What does this pull request do, and why? -->

Closes #<!-- issue number, if there is one -->

## Screenshots

<!-- For anything visible in game: before and after. -->

## Testing

- [ ] `./gradlew build` passes for **26.2**
- [ ] `./gradlew build -Pmc=26.3` passes for **26.3**
- [ ] Tried in game with `./gradlew runClient` and Parchment Atlas in `run/mods`: <!-- what you checked -->

## Checklist

- [ ] One change per pull request (unrelated fixes go in their own)
- [ ] Still works without Parchment Atlas installed, and on a server that doesn't have this mod (the map stays unlocked there)
- [ ] Anything new from Parchment Atlas is added to the compile-time stand-ins in `src/parchmentAtlasApi`, and an older Parchment Atlas without it doesn't crash
- [ ] Player-facing text is in `lang/en_us.json`, not written in the code, and uses American English
- [ ] New or changed art is credited in `CREDITS.md`, with its license
- [ ] README updated if players will notice the change (including the config table for a new option)
- [ ] A line under **Unreleased** in `CHANGELOG.md` if players will notice the change
