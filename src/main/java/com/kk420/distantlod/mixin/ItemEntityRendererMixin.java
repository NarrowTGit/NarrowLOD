package com.kk420.distantlod.mixin;

import com.kk420.distantlod.LodConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Feature 2: mid-distance dropped items are drawn as one model (no stack copies, no bobbing). */
@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {
    @Shadow @Final private ItemRenderer itemRenderer;

    @Inject(method = "render(Lnet/minecraft/world/entity/item/ItemEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"), cancellable = true)
    private void distantlod$simpleFarItems(ItemEntity entity, float entityYaw, float partialTicks, PoseStack poseStack,
                                           MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        if (!LodConfig.simpleItems) return;
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        if (entity.distanceToSqr(cam) <= LodConfig.simpleItemsDistSq) return;

        ItemStack stack = entity.getItem();
        if (stack.isEmpty()) return;
        BakedModel model = this.itemRenderer.getModel(stack, entity.level(), null, entity.getId());
        float groundScaleY = model.getTransforms().getTransform(ItemDisplayContext.GROUND).scale.y();

        poseStack.pushPose();
        poseStack.translate(0.0F, 0.1F + 0.25F * groundScaleY, 0.0F);
        poseStack.mulPose(Axis.YP.rotation(entity.getSpin(partialTicks)));
        this.itemRenderer.render(stack, ItemDisplayContext.GROUND, false, poseStack, buffer, packedLight,
                OverlayTexture.NO_OVERLAY, model);
        poseStack.popPose();
        ci.cancel();
    }
}
