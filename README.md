# NarrowLOD

![NarrowLOD icon](src/main/resources/narrowlod_logo.png)

Smoother FPS for big modpacks, with fixes for TaCZ, TaCZ Tweaks, KubeJS, Simple Clouds, Project Atmosphere and Snow! Real Magic.

NarrowLOD skips work you would never notice: things too far away to see, and work other mods repeat every
frame for no reason. It is made for heavy NeoForge modpacks and runs alongside Sodium, ImmediatelyFast,
ModernFix and similar mods. It never hides players and never changes render distance, textures or lighting.

- **Minecraft:** 1.21.1
- **Loader:** NeoForge 21.1 or newer
- **Download:** CurseForge (link coming soon)

## Features

**Client (better FPS)**
- Far dropped items, XP orbs and falling blocks are not drawn; mid-range dropped items use one simple model.
- Distant mobs update every other tick, and a mob draw limit skips the farthest mobs in crowded areas.

**For the TaCZ (Timeless and Classics Zero) mod**
- Guns held by far-away players and mobs are not drawn.
- Gun models and first-person arms are built with far less overhead. They look identical.

**For the KubeJS mod**
- KubeJS's outline feature no longer copies and wipes screen buffers on frames where nothing is outlined.

**For the TaCZ Tweaks mod**
- TaCZ Tweaks' replacement bullet hit detection (its raytracer) is turned off, so bullets use TaCZ's own and only hit
  what you aim at, at every distance. TaCZ Tweaks' other features keep working. Toggle:
  `taczTweaksUseTaczHitDetection` in `narrowlod-common.toml` (needs a restart).

**For the Simple Clouds and Project Atmosphere mods (with Serene Seasons)**
- With localized weather on, winter snow now sticks in temperate biomes like plains. Simple Clouds and Project
  Atmosphere place snow themselves but only check the biome's normal weather; NarrowLOD makes them use Serene Seasons'
  seasonal temperature. Toggles: `simpleCloudsSeasonalSnow` and `projectAtmosphereSeasonalSnow` in `narrowlod-common.toml`.

**For the Snow! Real Magic mod (with Simple Clouds)**
- Snow piles up again under Simple Clouds' localized snowfall. Snow! Real Magic only builds up snow while the whole
  world is raining, and Simple Clouds keeps the world-wide weather clear, so snow never stuck. NarrowLOD lets Snow! Real
  Magic build up snow wherever Simple Clouds says it is snowing. Toggle: `snowRealMagicLocalWeatherSnow` in
  `narrowlod-common.toml`.

**Server and world**
- Falling blocks frozen mid-air outside the simulation distance are landed where they would have fallen.
- For the Project Vibrant Journeys mod: frozen icicles are broken, as they would have shattered on landing.

Every feature can be turned off or tuned in `config/narrowlod-client.toml` and `config/narrowlod-common.toml`.
Features for a specific mod only switch on when that mod is installed.

## Building

You need JDK 21. Then run:

```
sh gradlew build       (macOS / Linux)
gradlew.bat build      (Windows)
```

The jar is written to `build/libs/`. TaCZ and KubeJS are downloaded from Modrinth at build time for compiling
only; they are not bundled. MixinSquared (MIT) is downloaded and bundled inside the jar; NarrowLOD uses it to turn
off TaCZ Tweaks' raytracer mixins.

## License

NarrowLOD is made by NarrowT and licensed under the [GNU GPL-3.0](LICENSE).

Parts of the TaCZ compatibility code are based on [TaCZ (Timeless and Classics Zero)](https://modrinth.com/mod/tacz),
which is also GPL-3.0. It bundles [MixinSquared](https://github.com/Bawnorton/MixinSquared) (MIT). See [NOTICE.txt](NOTICE.txt).
NarrowLOD is not made by or affiliated with the TaCZ, TaCZ Tweaks, KubeJS or Project Vibrant Journeys teams.
