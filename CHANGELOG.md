# Changelog

Versions follow [Semantic Versioning](https://semver.org/) and this file follows
[Keep a Changelog](https://keepachangelog.com/): changes go under **Unreleased** as they're merged, and that
section becomes the next version when it's released (see *Releasing* in AGENTS.md).

## Unreleased

- Parchment Atlas's minimap only shows while you carry an Atlas (in your hand, with `"HAND"`). Without one, its Show/Hide Minimap key says you need an Atlas, and its zoom keys do nothing. Turn this off with the new `hideMinimapWithoutAtlas` option.

## 1.0.0

- An Atlas item (Book + Map + Compass) that you have to carry to open Parchment Atlas's map. Right-click it to open the map.
- Without an Atlas, Parchment Atlas's key shows "You need an Atlas to read your map". The map closes if you stop carrying one while it's open.
- Config file `config/parchment_atlas_book.json`: Atlas anywhere in your inventory or in your hand only, closing the map when the Atlas is lost, and letting spectators skip it.
- Any item in the `parchment_atlas_book:atlases` tag counts as an Atlas.
