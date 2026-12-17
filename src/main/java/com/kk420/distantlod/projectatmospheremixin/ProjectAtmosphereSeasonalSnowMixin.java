package com.kk420.distantlod.projectatmospheremixin;

import com.kk420.distantlod.compat.SeasonalSnow;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * For the Project Atmosphere mod: its weather sample marks a spot as snowing only if the biome is normally cold enough,
 * so its snow placement never covers plains in winter. Swap that check for Serene Seasons' seasonal one (see SeasonalSnow).
 */
@Pseudo
@Mixin(targets = "net.Gabou.projectatmosphere.clouds.WeatherCloudQueries")
public abstract class ProjectAtmosphereSeasonalSnowMixin {
    @Redirect(method = "sampleAt(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Z)Lnet/Gabou/projectatmosphere/clouds/CloudWeatherSample;",
              at = @At(value = "INVOKE",
                       target = "Lnet/minecraft/world/level/biome/Biome;coldEnoughToSnow(Lnet/minecraft/core/BlockPos;)Z"))
    private static boolean narrowlod$seasonalCold(Biome biome, BlockPos pos, Level level, BlockPos samplePos, boolean flag) {
        return SeasonalSnow.coldEnoughToSnow(level, biome, pos);
    }
}
