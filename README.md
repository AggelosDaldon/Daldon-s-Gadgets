# Daldon's Gadgets

Minecraft 1.20.1 / Forge 47.x / Java 17. Version 0.6.2.

## Notice Board
Craft two boards with a paper surrounded by eight sticks. Place facing the room. Adjacent coplanar panels automatically remove their internal frames, including L-shaped layouts. Right-click a panel to see the connected notes, newest first. Create, read, edit and delete notes; each has a title, body, creation date and one of ten paper colours. Each panel holds nine notes, with stable varied positions and sizes. Up to 32 loaded connected panels are included per opening; split boards retain their own notes. Dropped boards carry notes in NBT. The notes are public to players who can access the board. Client and server both require the mod.

## Wireless Switch
Right-click any target block with the Signal Connector, then right-click a Wireless Switch to link it. Repeat to unlink; sneak-right-click clears selection. Right-click switch without the connector to toggle. Hold the connector to show existing links (green powered, amber unpowered) and the blue preview. Up to 64 targets per switch, 128 blocks away, same dimension; no forced chunk loading. Standard server-side redstone signal queries are supported, including modded consumers using those APIs. Mods using proprietary power checks may not respond. Connections persist across saves.

## Generators
Craft a Cobblestone Generator from a lava bucket, water bucket, piston and redstone block. Add one diamond to the same shapeless recipe for an Obsidian Generator. Insert a pickaxe; cobblestone is generated every 40 ticks and obsidian every 100 ticks. Obsidian requires a pickaxe that can correctly harvest obsidian (diamond/netherite or compatible modded tools). Each cycle consumes one durability point, respecting Unbreaking. Production pauses at 10,000 stored items and stops when the tool breaks. The output is exposed as regular stacks of up to 64 to hoppers and Forge item pipes; the internal reserve refills it each server tick. The GUI displays the total count and progress. Breaking the machine preserves its inventory, reserve and progress in the dropped item. No chunk forcing.

## XP Bank
Craft with four iron ingots, a glass block, two emeralds, a chest and redstone. Right-click to deposit or withdraw a selected number of actual player levels using +/- (Shift changes by ten), or use the all buttons to transfer raw points including partial levels. Personal accounts are keyed by UUID and stored in the overworld saved data, accessible from any XP Bank in that world, including other dimensions. Breaking a bank does not destroy its balance. No XP fees or decay. Creative and spectator transactions are disabled. The bank uses a signed 64-bit positive balance (up to 9,223,372,036,854,775,807 points); player XP is bounded by the vanilla integer range. The server validates the open menu, proximity, balances and transfer amount. The UI shows levels and raw XP. Selected-level transactions compute the point difference using the current player level and proportional progress; XP points are conserved. The bank-level equivalent is measured from zero.

## Portable Ladder and Tape Measure
Place the portable ladder on a solid floor. Empty-hand right-click any segment to extend one block, up to 16 blocks high. Sneak-right-click with an empty hand to retract and recover the original ladder. It is freestanding and climbable. Removing a lower section collapses unsupported sections; only the base drops an item.
With the tape measure, right-click point A and point B. The held tool displays alternating yellow/white one-block markings on the selection edges, labels each horizontal side, and shows X/Z/Y, horizontal footprint area and volume for 3D selections. A third click starts a new measurement; sneak-right-click clears it. Measurements are inclusive of both selected blocks, with a 512-block limit per side. Selection belongs to the item and dimension and does not change any world blocks.

## Item presentation
All eight gadgets have explicit display transforms for GUI, first- and third-person hands, dropped items, item frames and head context. The wall-mounted notice board and switch and the folded ladder use centered item-only geometry without altering placed blocks.

## Polished gadget textures
The XP Bank, both generators, portable ladder and tape measure use original 64x64 smooth materials, with dedicated metal, rubber, display, liquid, indicator and output textures. Model UVs map complete panels to screens and vents and use neutral interior areas for small trim parts. The notice board, wireless switch and signal connector assets are unchanged.

## Build
Install Java 17 and Gradle 8.8, then run `gradle build`. The reobfuscated JAR is under build/libs. Use `gradle runClient` to test. No external runtime dependencies besides Forge.

## 0.5.3 — Classic furniture style
Original matte 32px appliance materials and simple display and tape measure sprite. Generators use vanilla resource-pack stone, lava, water and piston textures. Notice board, wireless switch and signal connector unchanged.

## 0.5.4 — Vintage appliances
New walnut cabinets, brass details, analog gauge generators, cream XP terminal with CRT screen, knobs and grilles. All three retain original block IDs, recipes, menus and functionality. Original 32px matte textures.


0.6.1: Portable ladder has a thin collision surface and vanilla climbable tag. Unsupported sections collapse via scheduled ticks, and folding removes extensions top-down after checking permissions on every section. Only the base drops an item.

0.6.2: Removed Fast Composter and Trash Can, including their registries, menu, models and recipes. Portable ladder fixes retained. Remove those blocks and recover stored items before upgrading existing worlds.

## 0.7.0 — Exchange Station
Set up to 27 exact item-and-NBT templates by clicking ghost slots with an item on the cursor; right click clears. Set a reward template and required/reward quantities. Owner configures stock-funded exchange; only permission level 2 can enable unlimited admin rewards. Manual or automatic transactions, persistent configuration and inventories. Automation inserts accepted inputs and extracts output only. No tag wildcard support in this initial version.

## 0.7.1 — Vanilla Exchange Station
Spruce and iron model. Use the Exchange Configurator to edit accepted items and reward per individual deposited item; ordinary interaction opens deposit-only screen. Deposit pays directly into player inventory and leaves excess inputs if reward stock or space is insufficient. Automatic mode removed. Existing station inputs and stock preserved; old batch quantity reset to one. Admin mode still restricted to operators.

## 0.8.0 — Multi-trade station
Admin-only configurator: add, edit, duplicate and delete trades, 256 trades per station, 27 alternative exact item/NBT inputs per trade, configurable batch amount and reward stack. Paginated scrollable trade list. Personal deposit slots return unused items on close. Shift+Deposit repeats as many complete trades as fit. Server validates configuration and payout. Legacy admin trades migrate; stock-funded legacy settings need admin reconfiguration; recover old real items by breaking station before upgrading. No hopper automation in this revision.
