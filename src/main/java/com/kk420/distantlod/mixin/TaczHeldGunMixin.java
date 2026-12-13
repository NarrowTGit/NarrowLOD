package com.kk420.distantlod.mixin;

import com.kk420.distantlod.LodConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * TaCZ (Timeless and Classics Zero) compatibility: gun models held by other players and mobs are detailed
 * multi-part models. Past a set distance they are only a few pixels tall, so they are skipped.
 * Only affects items from the "tacz" mod; your own gun (first or third person) is never affected.
 */
@Mixin(ItemInHandLayer.class)
public abstract class TaczHeldGunMixin {
    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void narrowlod$hideFarTaczGuns(LivingEntity entity, ItemStack stack, ItemDisplayContext context, HumanoidArm arm,
                                          PoseStack poseStack, MultiBufferSource buffer, int light, CallbackInfo ci) {
        if (!LodConfig.taczHideFarGuns || stack.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        Entity viewer = mc.getCameraEntity();
        if (entity == viewer || entity == mc.player) return;
        if (!"tacz".equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace())) return;
        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
        if (entity.distanceToSqr(cam) > LodConfig.taczGunDistSq) ci.cancel();
    }
}
