# Infernal Mobs Retro Render

A client-side addon for [AtomicStryker's Infernal Mobs](https://www.curseforge.com/minecraft/mc-mods/atomicstrykers-infernal-mobs) that brings back the 1.12.2 look:

- the rainbow potion-swirl particles around infernal mobs
- the pink boss health bar with the mob's name and modifiers

Download: [CurseForge](https://www.curseforge.com/minecraft/mc-mods/infernal-mobs-retro-render)

## Versions

| Folder | Minecraft | Loader | Java |
|---|---|---|---|
| `1.18.2-forge` | 1.18.2 | Forge 40.x | 17 |
| `1.20.1-forge` | 1.20.1 | Forge 47.x | 17 |
| `1.21.1-neoforge` | 1.21.1 | NeoForge 21.1 | 21 |

`common` holds the shared logic (no Minecraft classes) and its JUnit tests. Each version folder is a separate Gradle project that compiles `common` into its jar.

## Building

Infernal Mobs is not included. Put its jar in the version folder's `libs/` first (see `libs/README.txt`).

```
cd 1.20.1-forge
./gradlew build
```

The jar ends up in `build/libs/`. Tests: `cd common && ./gradlew test`.

## License

All rights reserved. The source is public so you can read and check it. Please don't redistribute it or release modified versions. Modpacks can include the mod from CurseForge.

This addon does not contain any code from Infernal Mobs, Oculus/Iris or any shader pack. Shader support uses reflection at runtime only.

Developed with the help of AI coding tools.
