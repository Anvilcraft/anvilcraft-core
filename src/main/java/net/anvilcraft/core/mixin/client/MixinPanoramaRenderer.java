package net.anvilcraft.core.mixin.client;

import net.anvilcraft.core.RenderHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.PanoramaRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(PanoramaRenderer.class)
public class MixinPanoramaRenderer {
    @Overwrite
    public void render(
        GuiGraphics guiGraphics,
        int         width,
        int         height,
        float       fade,
        float       partialTick
    ) {
        RenderHelper.renderSplashScreen(0xff);
    }
}
