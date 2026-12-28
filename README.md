# Infernal Mobs Retro Render

A client-side addon for [AtomicStryker's Infernal Mobs](https://www.curseforge.com/minecraft/mc-mods/atomicstrykers-infernal-mobs) that brings back the 1.12.2 look:

- the rainbow potion-swirl particles around infernal mobs
- the pink boss health bar with the mob's name and modifiers

With Oculus or Iris, the particles can also glow with Complementary, Photon and BSL shaders. The strength is adjustable in the settings.

Download: [CurseForge](https://www.curseforge.com/minecraft/mc-mods/infernal-mobs-retro-render)

## Versions

| Folder | Minecraft | Loader | Java |
|---|---|---|---|
| `1.18.2-forge` | 1.18.2 | Forge 40.x | 17 |
| `1.19.2-forge` | 1.19.2 | Forge 43.x | 17 |
| `1.20.1-forge` | 1.20 - 1.20.1 | Forge 46.x - 47.x | 17 |
| `1.21.1-neoforge` | 1.21 - 1.21.1 | NeoForge 21.0.167 or newer | 21 |
| `1.21.11-neoforge` | 1.21.11 | NeoForge 21.11 | 21 |
| `26.1.2-neoforge` | 26.1.2 | NeoForge 26.1.2 | 25 |
| `26.2-neoforge` | 26.2 | NeoForge 26.2 | 25 |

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

This addon does not contain any code from Infernal Mobs, Oculus/Iris or any shader pack. Shader support works at runtime only: it calls Oculus/Iris through reflection, and for Photon and BSL it adds a few lines to the shader source in memory. Shader pack files are never changed.

Developed with the help of AI coding tools.
