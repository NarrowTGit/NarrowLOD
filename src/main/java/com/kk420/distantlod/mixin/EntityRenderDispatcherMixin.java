package com.kk420.distantlod.mixin;

import com.kk420.distantlod.LodConfig;
import com.kk420.distantlod.MobBudget;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Distance hiding for dropped items, falling blocks and XP orbs, plus the mob draw budget. */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void distantlod$hideFarItems(E entity, Frustum frustum, double camX, double camY, double camZ,
                                                           CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof ItemEntity) {
            if (LodConfig.hideItems && entity.distanceToSqr(camX, camY, camZ) > LodConfig.hideItemsDistSq) cir.setReturnValue(false);
        } else if (entity instanceof FallingBlockEntity) {
            if (LodConfig.hideFalling && entity.distanceToSqr(camX, camY, camZ) > LodConfig.hideFallingDistSq) cir.setReturnValue(false);
        } else if (entity instanceof ExperienceOrb) {
            if (LodConfig.hideXp && entity.distanceToSqr(camX, camY, camZ) > LodConfig.hideXpDistSq) cir.setReturnValue(false);
        } else if (MobBudget.isHidden(entity)) {
            cir.setReturnValue(false);
        }
    }
}
