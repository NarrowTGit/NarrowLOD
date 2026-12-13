package com.kk420.distantlod.kubejsmixin;

import com.kk420.distantlod.LodConfig;
import dev.latvian.mods.kubejs.client.highlight.HighlightRenderer;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * KubeJS compatibility: KubeJS's highlight (outline) feature copies the whole screen's depth buffer into its own
 * buffers at the end of every frame, then draws nothing unless something is actually highlighted that frame.
 * When nothing is highlighted, skip that copy. When a script or the Kubedex key highlights something, it runs as normal.
 */
@Mixin(HighlightRenderer.class)
public abstract class KubeJSHighlightMixin {
    @Shadow public HighlightRenderer.ShaderChain worldChain;
    @Shadow public HighlightRenderer.ShaderChain guiChain;

    /**
     * KubeJS also wipes its two outline buffers at the start of every frame. Nothing is drawn into them unless a
     * highlight is active (which marks the chain as "render anything"), so if neither was marked since the last
     * wipe they are still empty and wiping them again does nothing. The first frame after a highlight still wipes.
     */
    @Inject(method = "clearBuffers", at = @At("HEAD"), cancellable = true)
    private void narrowlod$skipIdleClear(Minecraft mc, CallbackInfo ci) {
        if (!LodConfig.kubejsSkipIdleHighlight) return;
        HighlightRenderer.ShaderChain w = this.worldChain, g = this.guiChain;
        boolean worldDirty = w != null && w.renderAnything().isTrue();
        boolean guiDirty = g != null && g.renderAnything().isTrue();
        if (!worldDirty && !guiDirty) ci.cancel();
    }

    @Inject(method = "renderAfterLevel", at = @At("HEAD"), cancellable = true)
    private void narrowlod$skipIdleHighlight(Minecraft mc, RenderLevelStageEvent event, CallbackInfo ci) {
        if (!LodConfig.kubejsSkipIdleHighlight) return;
        HighlightRenderer.ShaderChain chain = this.worldChain;
        if (chain == null || chain.renderAnything().isFalse()) {
            ci.cancel(); // nothing to draw this frame; KubeJS's draw() would have returned without using the copy
        }
    }
}
