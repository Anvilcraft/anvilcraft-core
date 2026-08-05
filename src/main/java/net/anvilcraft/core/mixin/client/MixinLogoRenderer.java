package net.anvilcraft.core.mixin.client;

import net.anvilcraft.core.RenderHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LogoRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(value = LogoRenderer.class, priority = 900)
public class MixinLogoRenderer {
    @Overwrite
    public void renderLogo(
        GuiGraphics guiGraphics,
        int         screenWidth,
        float       transparency,
        int         height
    ) {
        int logoWidth  = 530;
        int logoHeight = 79;
        int i          = (screenWidth - logoWidth) / 2;
        guiGraphics.blit(
            RenderHelper.LOGO,
            i,
            height,
            0f,
            0f,
            logoWidth,
            logoHeight,
            logoWidth,
            logoHeight
        );
    }
}
