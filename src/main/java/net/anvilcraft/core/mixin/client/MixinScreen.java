package net.anvilcraft.core.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Screen.class)
public class MixinScreen {
    @Shadow
    private Minecraft minecraft;

    @Overwrite
    public void renderBackground(
        GuiGraphics guiGraphics,
        int         mouseX,
        int         mouseY,
        float       partialTick
    ) {
        var self = (Screen) (Object) this;
        if (this.minecraft.level == null) {
            this.renderPanorama(guiGraphics, partialTick);
        } else {
            this.renderBlurredBackground(partialTick);
            this.renderMenuBackground(guiGraphics);
        }

        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(
            new net.neoforged.neoforge.client.event.ScreenEvent
                .BackgroundRendered(self, guiGraphics)
        );
    }

    @Shadow
    private void renderPanorama(GuiGraphics guiGraphics, float partialTick) {}

    @Shadow
    protected void renderBlurredBackground(float partialTick) {}

    @Shadow
    protected void renderMenuBackground(GuiGraphics partialTick) {}
}
