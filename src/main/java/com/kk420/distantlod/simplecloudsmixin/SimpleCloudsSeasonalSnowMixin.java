package com.kk420.distantlod.simplecloudsmixin;

import com.kk420.distantlod.compat.SeasonalSnow;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * For the Simple Clouds mod: its CloudManager decides rain or snow from the biome's normal precipitation.
 * Swap that one lookup for Serene Seasons' seasonal one (see SeasonalSnow), so winter snow sticks in temperate biomes.
 */
@Pseudo
@Mixin(targets = "dev.nonamecrackers2.simpleclouds.common.world.CloudManager")
public abstract class SimpleCloudsSeasonalSnowMixin {
    @Shadow @Final protected Level level;

    @Redirect(method = "getPrecipitationAt(Lnet/minecraft/core/BlockPos;)Lorg/apache/commons/lang3/tuple/Pair;",
              at = @At(value = "INVOKE",
                       target = "Lnet/minecraft/world/level/biome/Biome;getPrecipitationAt(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/biome/Biome$Precipitation;"))
    private Biome.Precipitation narrowlod$seasonalPrecipitation(Biome biome, BlockPos pos) {
        return SeasonalSnow.precipitation(this.level, biome, pos);
    }
}
