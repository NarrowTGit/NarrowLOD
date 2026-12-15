package com.kk420.distantlod;

import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Settings for the world-side features (config/narrowlod-common.toml). */
public final class ServerConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    private static final ModConfigSpec.BooleanValue SETTLE_ENABLED = B
            .comment("Falling blocks (sand, gravel, etc.) that are stuck mid-air in chunks outside simulation distance",
                     "are placed where they would have landed and the floating entity is removed.",
                     "Blocks that carry data (suspicious sand/gravel) are left alone.")
            .define("settleFrozenFallingBlocks", true);
    private static final ModConfigSpec.BooleanValue BREAK_FALLABLES = B
            .comment("For the Project Vibrant Journeys mod: its icicles fall like gravel but shatter on landing,",
                     "so frozen ones can't be placed as blocks. When true, frozen Project Vibrant Journeys icicles",
                     "(and vanilla pointed dripstone, which works the same way) are broken as if they had landed. No item drops.",
                     "Has no effect if Project Vibrant Journeys is not installed, apart from pointed dripstone.")
            .define("breakFrozenVibrantJourneysIcicles", true);
    private static final ModConfigSpec.IntValue SCAN_INTERVAL = B
            .comment("Ticks between sweeps for frozen falling blocks in loaded chunks (20 ticks = 1 second).")
            .defineInRange("settleScanIntervalTicks", 100, 20, 6000);
    private static final ModConfigSpec.IntValue MAX_PER_TICK = B
            .comment("Most falling blocks settled per tick, so a big backlog never causes a lag spike.")
            .defineInRange("settleMaxPerTick", 32, 1, 1024);

    @SuppressWarnings("unused") // read straight from the file at startup by compat.TaczTweaksBulletFix, before configs load
    private static final ModConfigSpec.BooleanValue TACZ_TWEAKS_HIT_DETECTION = B
            .comment("For the TaCZ Tweaks mod: turn off TaCZ Tweaks' replacement bullet hit detection (its raytracer) so bullets",
                     "use TaCZ's own, which registers hits and headshots correctly at every distance. TaCZ Tweaks' other",
                     "features keep working. Takes effect after a game restart. Has no effect if TaCZ Tweaks is not installed.")
            .define("taczTweaksUseTaczHitDetection", true);

    public static final ModConfigSpec SPEC = B.build();

    public static volatile boolean settle = true;
    public static volatile boolean breakFallables = true;
    public static volatile int scanInterval = 100;
    public static volatile int maxPerTick = 32;

    private ServerConfig() {}

    static void onLoad(ModConfigEvent.Loading e) { if (e.getConfig().getSpec() == SPEC) bake(); }
    static void onReload(ModConfigEvent.Reloading e) { if (e.getConfig().getSpec() == SPEC) bake(); }

    private static void bake() {
        settle = SETTLE_ENABLED.get();
        breakFallables = BREAK_FALLABLES.get();
        scanInterval = SCAN_INTERVAL.get();
        maxPerTick = MAX_PER_TICK.get();
    }
}
