package net.anvilcraft.core.mixin.client;

import net.anvilcraft.core.Config;
import net.anvilcraft.core.RenderHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LogoRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LogoRenderer.class, priority = 900)
public class MixinLogoRenderer {
    @Inject(method = "renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IFI)V", at = @At("HEAD"), cancellable = true)
    public void onRenderLogo(
        GuiGraphics guiGraphics,
        int         screenWidth,
        float       transparency,
        int         height,
        CallbackInfo ci
    ) {
        if (!Config.MODPACK_MODE.get()) return;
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
        ci.cancel();
    }
}
