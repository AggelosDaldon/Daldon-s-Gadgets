# Daldon's Gadgets

Minecraft 1.20.1 / Forge 47.x / Java 17. Version 0.3.0.

## Notice Board
Craft two boards with a paper surrounded by eight sticks. Place facing the room. Adjacent coplanar panels automatically remove their internal frames, including L-shaped layouts. Right-click a panel to see the connected notes, newest first. Create, read, edit and delete notes; each has a title, body, creation date and one of ten paper colours. Each panel holds nine notes, with stable varied positions and sizes. Up to 32 loaded connected panels are included per opening; split boards retain their own notes. Dropped boards carry notes in NBT. The notes are public to players who can access the board. Client and server both require the mod.

## Wireless Switch
Right-click any target block with the Signal Connector, then right-click a Wireless Switch to link it. Repeat to unlink; sneak-right-click clears selection. Right-click switch without the connector to toggle. Hold the connector to show existing links (green powered, amber unpowered) and the blue preview. Up to 64 targets per switch, 128 blocks away, same dimension; no forced chunk loading. Standard server-side redstone signal queries are supported, including modded consumers using those APIs. Mods using proprietary power checks may not respond. Connections persist across saves.

## Generators
Craft a Cobblestone Generator from a lava bucket, water bucket, piston and redstone block. Add one diamond to the same shapeless recipe for an Obsidian Generator. Insert a pickaxe; cobblestone is generated every 40 ticks and obsidian every 100 ticks. Obsidian requires a pickaxe that can correctly harvest obsidian (diamond/netherite or compatible modded tools). Each cycle consumes one durability point, respecting Unbreaking. Production pauses at 10,000 stored items and stops when the tool breaks. The output is exposed as regular stacks of up to 64 to hoppers and Forge item pipes; the internal reserve refills it each server tick. The GUI displays the total count and progress. Breaking the machine preserves its inventory, reserve and progress in the dropped item. No chunk forcing.

## Build
Install Java 17 and Gradle 8.8, then run `gradle build`. The reobfuscated JAR is under build/libs. Use `gradle runClient` to test. No external runtime dependencies besides Forge.
