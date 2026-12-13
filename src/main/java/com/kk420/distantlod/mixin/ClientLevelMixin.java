package com.kk420.distantlod.mixin;

import com.kk420.distantlod.LodConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Feature 3: distant mobs are ticked every other tick on the client. Players are never Mobs, so never affected. */
@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    @Inject(method = "tickNonPassenger(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void distantlod$throttleFarMobs(Entity entity, CallbackInfo ci) {
        if (!LodConfig.throttleMobs || !(entity instanceof Mob mob)) return;
        if (mob.isVehicle() || mob.isPassenger() || mob.hurtTime > 0 || mob.isDeadOrDying()) return;
        if (LodConfig.throttleExclude.contains(mob.getType())) return;

        Minecraft mc = Minecraft.getInstance();
        Entity viewer = mc.getCameraEntity();
        if (viewer == null || viewer == mob) return;
        if (mob.distanceToSqr(viewer) <= LodConfig.throttleMobsDistSq) return;

        // Run on alternating ticks, spread across mobs by entity id.
        if (((mob.level().getGameTime() + mob.getId()) & 1L) == 0L) return;

        // Skipped tick: freeze the interpolation start so the mob holds still instead of snapping back,
        // and keep tickCount moving so animation timers stay in step.
        mob.setOldPosAndRot();
        mob.yBodyRotO = mob.yBodyRot;
        mob.yHeadRotO = mob.yHeadRot;
        // Keep the walk cycle moving at its current speed so legs don't stutter on skipped ticks.
        mob.walkAnimation.update(mob.walkAnimation.speed(), 1.0F);
        mob.tickCount++;
        ci.cancel();
    }
}
