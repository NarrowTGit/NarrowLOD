package com.kk420.distantlod.compat;

import com.kk420.distantlod.ServerConfig;
import com.mojang.logging.LogUtils;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.apache.commons.lang3.tuple.Pair;

/**
 * For the Snow! Real Magic mod (with Simple Clouds): asks Simple Clouds whether it is raining or snowing at a spot,
 * so Snow! Real Magic can pile up snow under Simple Clouds' localized weather. Simple Clouds is looked up at runtime,
 * so NarrowLOD has no hard dependency on it.
 */
public final class LocalWeather {
    private static final MethodHandle GET_MANAGER;
    private static final MethodHandle PRECIPITATION_AT;

    static {
        MethodHandle get = null;
        MethodHandle precip = null;
        try {
            Class<?> cm = Class.forName("dev.nonamecrackers2.simpleclouds.common.world.CloudManager");
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            get = lookup.findStatic(cm, "get", MethodType.methodType(cm, Level.class));
            precip = lookup.findVirtual(cm, "getPrecipitationAt", MethodType.methodType(Pair.class, BlockPos.class));
            LogUtils.getLogger().info("[NarrowLOD] Snow! Real Magic local weather snow fix active (snow piles up under Simple Clouds' snowfall)");
        } catch (Throwable t) {
            LogUtils.getLogger().warn("[NarrowLOD] Snow! Real Magic local weather snow fix unavailable: {}", t.toString());
        }
        GET_MANAGER = get;
        PRECIPITATION_AT = precip;
    }

    private LocalWeather() {}

    /** True when Simple Clouds says rain or snow is falling at this spot. */
    public static boolean isPrecipitatingAt(ServerLevel level, BlockPos pos) {
        if (!ServerConfig.snowRealMagicLocalWeatherSnow || GET_MANAGER == null) return false;
        try {
            Object manager = GET_MANAGER.invoke((Level) level);
            if (manager == null) return false;
            Pair<?, ?> result = (Pair<?, ?>) PRECIPITATION_AT.invoke(manager, pos.immutable());
            return Boolean.TRUE.equals(result.getLeft()) && result.getRight() != Biome.Precipitation.NONE;
        } catch (Throwable t) {
            return false;
        }
    }
}
