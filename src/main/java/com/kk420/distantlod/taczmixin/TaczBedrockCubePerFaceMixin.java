package com.kk420.distantlod.taczmixin;

import com.kk420.distantlod.LodConfig;
import com.kk420.distantlod.tacz.TaczFastCube;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacz.guns.client.model.bedrock.BedrockCubePerFace;
import com.tacz.guns.client.model.bedrock.BedrockPolygon;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** TaCZ compatibility: allocation-free cube drawing for TaCZ gun models (see TaczFastCube). */
@Mixin(BedrockCubePerFace.class)
public abstract class TaczBedrockCubePerFaceMixin {
    @Shadow @Final private BedrockPolygon[] polygons;

    @Inject(method = "compile", at = @At("HEAD"), cancellable = true)
    private void narrowlod$fastCompile(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay,
                                       float red, float green, float blue, float alpha, CallbackInfo ci) {
        if (!LodConfig.taczFastModels) return;
        TaczFastCube.compile(this.polygons, pose, consumer, light, overlay, red, green, blue, alpha);
        ci.cancel();
    }
}
