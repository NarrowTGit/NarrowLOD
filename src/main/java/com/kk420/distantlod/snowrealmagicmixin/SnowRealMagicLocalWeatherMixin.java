package com.kk420.distantlod.snowrealmagicmixin;

import com.kk420.distantlod.compat.LocalWeather;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * For the Snow! Real Magic mod (with Simple Clouds): Snow! Real Magic only piles up snow while the whole world is raining.
 * Simple Clouds keeps the world-wide weather clear and snows only under its clouds, so this also counts it as raining
 * wherever Simple Clouds says rain or snow is falling at that spot.
 */
@Pseudo
@Mixin(targets = "snownee.snow.WorldTickHandler")
public abstract class SnowRealMagicLocalWeatherMixin {
    @Redirect(method = "doSnow(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos$MutableBlockPos;)Z",
              at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;isRaining()Z"))
    private static boolean narrowlod$localWeather(ServerLevel level, ServerLevel levelArg, BlockPos.MutableBlockPos pos) {
        return level.isRaining() || LocalWeather.isPrecipitatingAt(level, pos);
    }
}
