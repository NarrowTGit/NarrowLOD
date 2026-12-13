package com.kk420.distantlod;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Client config, cached into plain fields so the per-frame checks stay cheap. */
public final class LodConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    private static final ModConfigSpec.BooleanValue HIDE_ITEMS_ENABLED = B
            .comment("Stop drawing dropped items that are farther away than itemHideDistance.")
            .define("hideFarItems", true);
    private static final ModConfigSpec.IntValue HIDE_ITEMS_DISTANCE = B
            .comment("Blocks. Dropped items farther than this are not drawn.")
            .defineInRange("itemHideDistance", 24, 8, 256);

    private static final ModConfigSpec.BooleanValue SIMPLE_ITEMS_ENABLED = B
            .comment("Draw mid-distance dropped items as one model with no bobbing, instead of a stack of up to 5 models.")
            .define("simplifyFarItems", true);
    private static final ModConfigSpec.IntValue SIMPLE_ITEMS_DISTANCE = B
            .comment("Blocks. Dropped items farther than this use the simple model.")
            .defineInRange("itemSimpleDistance", 16, 4, 256);

    private static final ModConfigSpec.BooleanValue THROTTLE_MOBS_ENABLED = B
            .comment("Update distant mobs every other tick on your client. They animate a bit choppier but are still drawn.",
                     "Players, vehicles, mobs with riders, and mobs that were just hurt are never affected.")
            .define("throttleFarMobs", true);
    private static final ModConfigSpec.IntValue THROTTLE_MOBS_DISTANCE = B
            .comment("Blocks. Mobs farther than this are updated every other tick.")
            .defineInRange("mobThrottleDistance", 48, 16, 512);
    private static final ModConfigSpec.ConfigValue<List<? extends String>> THROTTLE_EXCLUDE = B
            .comment("Entity IDs that are always updated every tick.")
            .defineListAllowEmpty("mobThrottleExclude",
                    List.of("minecraft:ender_dragon", "minecraft:wither", "minecraft:warden"),
                    () -> "minecraft:zombie",
                    o -> o instanceof String s && ResourceLocation.tryParse(s) != null);

    private static final ModConfigSpec.BooleanValue HIDE_FALLING_ENABLED = B
            .comment("Stop drawing falling blocks (sand, gravel, physics blocks) farther than fallingBlockHideDistance.")
            .define("hideFarFallingBlocks", true);
    private static final ModConfigSpec.IntValue HIDE_FALLING_DISTANCE = B
            .comment("Blocks.")
            .defineInRange("fallingBlockHideDistance", 32, 8, 256);

    private static final ModConfigSpec.BooleanValue HIDE_XP_ENABLED = B
            .comment("Stop drawing experience orbs farther than xpOrbHideDistance.")
            .define("hideFarXpOrbs", true);
    private static final ModConfigSpec.IntValue HIDE_XP_DISTANCE = B
            .comment("Blocks.")
            .defineInRange("xpOrbHideDistance", 24, 8, 256);

    private static final ModConfigSpec.BooleanValue MOB_BUDGET_ENABLED = B
            .comment("Limit how many mobs are drawn at once. When more than mobDrawBudget are loaded, the farthest ones are skipped.",
                     "Players, named mobs, ridden mobs, glowing mobs, hurt mobs and the mob you are looking at are always drawn.")
            .define("mobDrawBudget", true);
    private static final ModConfigSpec.IntValue MOB_BUDGET_COUNT = B
            .comment("Maximum number of mobs drawn (not counting the always-drawn ones above).")
            .defineInRange("mobDrawBudgetCount", 150, 20, 2000);
    private static final ModConfigSpec.IntValue MOB_BUDGET_SAFE_RADIUS = B
            .comment("Blocks. Mobs closer than this are always drawn, even over the budget.")
            .defineInRange("mobDrawBudgetSafeRadius", 32, 0, 256);

    private static final ModConfigSpec.BooleanValue TACZ_HIDE_FAR_GUNS = B
            .comment("For the TaCZ (Timeless and Classics Zero) mod: stop drawing TaCZ guns held by other players and mobs",
                     "that are farther than taczHeldGunDistance. Up close they look normal; far away they are only a few pixels.",
                     "Your own gun is never affected. Has no effect if TaCZ is not installed.")
            .define("taczHideFarHeldGuns", true);
    private static final ModConfigSpec.IntValue TACZ_GUN_DISTANCE = B
            .comment("Blocks. TaCZ guns held by other players and mobs farther than this are not drawn.")
            .defineInRange("taczHeldGunDistance", 48, 8, 512);

    private static final ModConfigSpec.BooleanValue TACZ_FAST_MODELS = B
            .comment("For the TaCZ (Timeless and Classics Zero) mod: draw TaCZ gun models without creating throwaway objects",
                     "for every vertex, and skip the invisible empty faces TaCZ models contain. Looks identical; less stutter",
                     "from memory cleanup. Has no effect if TaCZ is not installed.")
            .define("taczFastGunModels", true);
    private static final ModConfigSpec.BooleanValue TACZ_FAST_ARM_STATE = B
            .comment("For the TaCZ (Timeless and Classics Zero) mod: reuse the player-model part list TaCZ rebuilds every frame",
                     "when drawing your arms with a gun. Has no effect if TaCZ is not installed.")
            .define("taczFastArmState", true);

    private static final ModConfigSpec.BooleanValue KUBEJS_SKIP_IDLE_HIGHLIGHT = B
            .comment("For the KubeJS mod: KubeJS copies the screen's depth buffer every frame for its highlight/outline feature,",
                     "even when nothing is highlighted. When true, that copy is skipped on frames with no highlight.",
                     "Highlights from scripts and the Kubedex key still work. Has no effect if KubeJS is not installed.")
            .define("kubejsSkipIdleHighlight", true);

    public static final ModConfigSpec SPEC = B.build();

    public static volatile boolean hideItems = true;
    public static volatile double hideItemsDistSq = 24 * 24;
    public static volatile boolean simpleItems = true;
    public static volatile double simpleItemsDistSq = 16 * 16;
    public static volatile boolean throttleMobs = true;
    public static volatile double throttleMobsDistSq = 48 * 48;
    public static volatile Set<EntityType<?>> throttleExclude = Set.of();
    public static volatile boolean hideFalling = true;
    public static volatile double hideFallingDistSq = 32 * 32;
    public static volatile boolean hideXp = true;
    public static volatile double hideXpDistSq = 24 * 24;
    public static volatile boolean taczHideFarGuns = false;
    public static volatile boolean taczFastModels = true;
    public static volatile boolean taczFastArmState = true;
    public static volatile boolean kubejsSkipIdleHighlight = true;
    public static volatile double taczGunDistSq = 48 * 48;
    public static volatile boolean mobBudget = true;
    public static volatile int mobBudgetCount = 150;
    public static volatile double mobBudgetSafeDistSq = 32 * 32;

    private LodConfig() {}

    static void onLoad(ModConfigEvent.Loading e) { if (e.getConfig().getSpec() == SPEC) bake(); }
    static void onReload(ModConfigEvent.Reloading e) { if (e.getConfig().getSpec() == SPEC) bake(); }

    private static void bake() {
        hideItems = HIDE_ITEMS_ENABLED.get();
        double h = HIDE_ITEMS_DISTANCE.get();
        hideItemsDistSq = h * h;
        simpleItems = SIMPLE_ITEMS_ENABLED.get();
        double s = SIMPLE_ITEMS_DISTANCE.get();
        simpleItemsDistSq = s * s;
        throttleMobs = THROTTLE_MOBS_ENABLED.get();
        double m = THROTTLE_MOBS_DISTANCE.get();
        throttleMobsDistSq = m * m;
        Set<EntityType<?>> ex = new HashSet<>();
        for (String id : THROTTLE_EXCLUDE.get()) {
            ResourceLocation rl = ResourceLocation.tryParse(id);
            if (rl != null) BuiltInRegistries.ENTITY_TYPE.getOptional(rl).ifPresent(ex::add);
        }
        throttleExclude = Set.copyOf(ex);
        hideFalling = HIDE_FALLING_ENABLED.get();
        double f = HIDE_FALLING_DISTANCE.get();
        hideFallingDistSq = f * f;
        hideXp = HIDE_XP_ENABLED.get();
        double x = HIDE_XP_DISTANCE.get();
        hideXpDistSq = x * x;
        taczHideFarGuns = TACZ_HIDE_FAR_GUNS.get() && net.neoforged.fml.ModList.get().isLoaded("tacz");
        taczFastModels = TACZ_FAST_MODELS.get();
        taczFastArmState = TACZ_FAST_ARM_STATE.get();
        kubejsSkipIdleHighlight = KUBEJS_SKIP_IDLE_HIGHLIGHT.get();
        double g = TACZ_GUN_DISTANCE.get();
        taczGunDistSq = g * g;
        mobBudget = MOB_BUDGET_ENABLED.get();
        mobBudgetCount = MOB_BUDGET_COUNT.get();
        double r = MOB_BUDGET_SAFE_RADIUS.get();
        mobBudgetSafeDistSq = r * r;
    }
}
