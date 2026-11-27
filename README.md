# CreativeBB

**Creative But Better** — a client-side creative inventory companion for **Minecraft Java 1.21.11 / Fabric**.

## Features (v0.1.0)
- Dark modern creative item browser with blue accents, fade-in effect and animated hover highlights
- Search by item display name or registry ID
- 11 tabs: All, Building, Decoration, Nature, Redstone, Tools, Equipment, Food, Materials, Favorites and Recent
- Page navigation using the mouse wheel, arrow keys or footer buttons
- Pick any hotbar slot (1–9); left-click an item to place one, right-click for a full stack
- Middle-click or hover + F to mark/unmark favorites
- Favorites are stored in `config/creativebb-favorites.txt`
- Recent items are kept for the current game session
- Original creative inventory remains available

## How to use
1. Install Fabric Loader for Minecraft 1.21.11 and Fabric API.
2. Put the CreativeBB release JAR into your `.minecraft/mods` folder.
3. Enter a world in **Creative Mode**, open the creative inventory, and click **CreativeBB** (top-right).
4. Press Escape to return to the original inventory.

This is a **client-only** mod. The player must have legitimate Creative Mode permissions; item grants are sent through Minecraft's normal creative inventory packets. Categories in v0.1 are heuristic (registry-name based), not official creative tabs.

## Building
Requires **Java 21**. Run `gradle build` (Gradle 9.2.1). The build workflow on GitHub also uploads an artifact on success.

## Roadmap
- Better item-tag categorization and translations
- Drag-and-drop between item grid and inventory
- Hotbar presets, configurable themes and animation settings
- Controller and accessibility improvements

Made by Cozynxis.
