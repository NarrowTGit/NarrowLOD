package com.kk420.distantlod.compat;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import com.kk420.distantlod.ServerConfig;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import org.slf4j.Logger;

/**
 * For the Simple Clouds and Project Atmosphere mods (with Serene Seasons): with localized weather on, the vanilla
 * weather cycle is off and these mods place snow themselves. They ask the biome for its normal precipitation or
 * temperature, so temperate biomes like plains always answer "rain" and never get snow, even in winter. These helpers
 * answer with Serene Seasons' seasonal values instead, so snow builds up wherever it is cold enough this season.
 * Server side only; Serene Seasons is called by name so NarrowLOD does not need it to build or run.
 */
public final class SeasonalSnow {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final MethodHandle SEASONAL = findSeasonHook();
    private static final MethodHandle SEASONAL_COLD = findColdHook();
    private static boolean warned;

    private SeasonalSnow() {}

    private static MethodHandle findSeasonHook() {
        try {
            Class<?> hooks = Class.forName("sereneseasons.season.SeasonHooks", false, SeasonalSnow.class.getClassLoader());
            MethodHandle h = MethodHandles.publicLookup().findStatic(hooks, "getPrecipitationAtTickIceAndSnowHook",
                    MethodType.methodType(Biome.Precipitation.class, LevelReader.class, Biome.class, BlockPos.class));
            LOGGER.info("[NarrowLOD] Simple Clouds seasonal snow fix active (Serene Seasons winters now snow under Simple Clouds' weather)");
            return h;
        } catch (Throwable t) {
            LOGGER.warn("[NarrowLOD] Simple Clouds seasonal snow fix is off: Serene Seasons' precipitation hook was not found ({})", t.toString());
            return null;
        }
    }

    private static MethodHandle findColdHook() {
        try {
            Class<?> hooks = Class.forName("sereneseasons.season.SeasonHooks", false, SeasonalSnow.class.getClassLoader());
            return MethodHandles.publicLookup().findStatic(hooks, "coldEnoughToSnowSeasonal",
                    MethodType.methodType(boolean.class, LevelReader.class, BlockPos.class));
        } catch (Throwable t) {
            LOGGER.warn("[NarrowLOD] Project Atmosphere seasonal snow fix is off: Serene Seasons' temperature hook was not found ({})", t.toString());
            return null;
        }
    }

    /** For Project Atmosphere: is it cold enough to snow here this season (instead of the biome's normal temperature)? */
    public static boolean coldEnoughToSnow(Level level, Biome biome, BlockPos pos) {
        if (SEASONAL_COLD != null && ServerConfig.projectAtmosphereSeasonalSnow && level != null && !level.isClientSide()) {
            try {
                return (boolean) SEASONAL_COLD.invokeExact((LevelReader) level, pos);
            } catch (Throwable t) {
                if (!warned) {
                    warned = true;
                    LOGGER.warn("[NarrowLOD] Project Atmosphere seasonal snow fix failed, using normal biome temperature", t);
                }
            }
        }
        return biome.coldEnoughToSnow(pos);
    }

    public static Biome.Precipitation precipitation(Level level, Biome biome, BlockPos pos) {
        if (SEASONAL != null && ServerConfig.simpleCloudsSeasonalSnow && level != null && !level.isClientSide()) {
            try {
                return (Biome.Precipitation) SEASONAL.invokeExact((LevelReader) level, biome, pos);
            } catch (Throwable t) {
                if (!warned) {
                    warned = true;
                    LOGGER.warn("[NarrowLOD] Simple Clouds seasonal snow fix failed, using normal biome precipitation", t);
                }
            }
        }
        return biome.getPrecipitationAt(pos);
    }
}
