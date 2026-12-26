package net.anvilcraft.core.mixin.client;

import net.anvilcraft.core.AnvilcraftCoreShaders;
import net.anvilcraft.core.RenderHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.PanoramaRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PanoramaRenderer.class)
public class MixinPanoramaRenderer {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    public void onRender(
        GuiGraphics guiGraphics,
        int         width,
        int         height,
        float       fade,
        float       partialTick,
        CallbackInfo ci
    ) {
        if (!AnvilcraftCoreShaders.isActive()) return;
        RenderHelper.renderSplashScreen(0xff);
        ci.cancel();
    }
}
