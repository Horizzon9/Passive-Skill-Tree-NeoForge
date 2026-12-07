# Passive Skill Tree for NeoForge 26.1.2 (unofficial port)

This is an **unofficial** port of [Passive Skill Tree](https://github.com/Daripher/Passive-Skill-Tree) by **Daripher**
from Minecraft 1.20.1 Forge (via 1.21.1, 1.21.11, 26.1, and 26.1.1 NeoForge) to Minecraft 26.1.2 NeoForge. All credit for the mod's design, code, art and data goes to Daripher.
Please do not report bugs in this port to the original author. Report them in this repository's issues.

- Mod id: `skilltree`. The skill and skill tree JSON formats remain compatible (legacy `minecraft:generic.*` attribute ids are also remapped on load).
- Minecraft 26.1.2, NeoForge 26.1.2.x, Java 25
- Required: [Curios API](https://modrinth.com/mod/curios) 15.x and [AttributeFix](https://modrinth.com/mod/attributefix) 26.1.x (which needs Prickle)
- Optional: JEI 29.x, Easy Magic 26.1.x (needs Puzzles Lib), Apothic Attributes 3.1.x (needs Placebo 10.x)
- Not supported in this port: Apotheosis and Tetra integration (see `PORTING_NOTES.md`)

ItemProductionLib (also by Daripher) has no 26.1.2 version, so the parts of it this mod uses are included in this jar.
The socket tooltip renderer is adapted from Apotheosis by Shadows_of_Fire.

## Source code and changes

Source code: https://github.com/Horizzon9/Passive-Skill-Tree-NeoForge

This work is a modified version of Passive Skill Tree 0.6.14a (Minecraft 1.20.1, Forge) by Daripher.
It was modified to run on Minecraft 26.1.2 with NeoForge. `PORTING_NOTES.md` lists the changes.

## Building

```
./gradlew build
```

The jar is written to `build/libs/PassiveSkillTree-26.1.2-NeoForge-<version>.jar`.
`./gradlew runClient` and `./gradlew runServer` start a development game.

## License

Licensed under the GNU General Public License v3, like the original mod. See `LICENSE`.

    Passive Skill Tree (NeoForge port) Copyright (C) Daripher and contributors.
    This program comes with ABSOLUTELY NO WARRANTY. This is free software, and you are welcome
    to redistribute it under the conditions of the GPL v3.
`PORTING_NOTES.md` lists every change made for 26.1.2.
