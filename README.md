# Daldon's Gadgets

Minecraft 1.20.1 / Forge 47.x / Java 17. Version 0.2.0.

## Notice Board
Craft two boards with a paper surrounded by eight sticks. Place facing the room. Adjacent coplanar panels automatically remove their internal frames, including L-shaped layouts. Right-click a panel to see the connected notes, newest first. Create, read, edit and delete notes; each has a title, body, creation date and one of ten paper colours. Each panel holds nine notes, with stable varied positions and sizes. Up to 32 loaded connected panels are included per opening; split boards retain their own notes. Dropped boards carry notes in NBT. The notes are public to players who can access the board. Client and server both require the mod.

## Wireless Switch
Right-click any target block with the Signal Connector, then right-click a Wireless Switch to link it. Repeat to unlink; sneak-right-click clears selection. Right-click switch without the connector to toggle. Hold the connector to show existing links (green powered, amber unpowered) and the blue preview. Up to 64 targets per switch, 128 blocks away, same dimension; no forced chunk loading. Standard server-side redstone signal queries are supported, including modded consumers using those APIs. Mods using proprietary power checks may not respond. Connections persist across saves.

## Build
Install Java 17 and Gradle 8.8, then run `gradle build`. The reobfuscated JAR is under build/libs. Use `gradle runClient` to test. No external runtime dependencies besides Forge.
