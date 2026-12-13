package com.kk420.distantlod.taczmixin;

import java.util.function.Function;
import java.util.stream.Stream;

import com.kk420.distantlod.LodConfig;
import com.kk420.distantlod.tacz.TaczPartCache;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.tacz.guns.client.animation.third.PlayerModelRenderState;
import net.minecraft.client.model.PlayerModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** TaCZ compatibility: reuse the player-model part list instead of rebuilding it every frame (see TaczPartCache). */
@Mixin(PlayerModelRenderState.class)
public abstract class TaczArmStateMixin {
    @SuppressWarnings({"rawtypes", "unchecked"})
    @WrapOperation(method = "<init>",
            at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;flatMap(Ljava/util/function/Function;)Ljava/util/stream/Stream;"))
    private Stream narrowlod$cachedParts(Stream instance, Function mapper, Operation<Stream> original,
                                         @Local(argsOnly = true) PlayerModel<?> model) {
        if (!LodConfig.taczFastArmState) return original.call(instance, mapper);
        return TaczPartCache.get(model).stream();
    }

    /** The cached part list is already de-duplicated, so TaCZ's distinct() pass right after it is redundant. */
    @SuppressWarnings("rawtypes")
    @WrapOperation(method = "<init>",
            at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;distinct()Ljava/util/stream/Stream;"))
    private Stream narrowlod$skipDistinct(Stream instance, Operation<Stream> original) {
        if (!LodConfig.taczFastArmState) return original.call(instance);
        return instance;
    }
}
