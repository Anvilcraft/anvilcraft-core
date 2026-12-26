package net.anvilcraft.core.mixin.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Optional;
import java.util.function.Consumer;
import net.anvilcraft.core.AnvilcraftCoreShaders;
import net.anvilcraft.core.RenderHelper;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import org.lwjgl.opengl.GL31;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LoadingOverlay.class)
public abstract class MixinLoadingOverlay extends Overlay {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    @Final
    private ReloadInstance reload;

    @Shadow
    @Final
    private Consumer<Optional<Throwable>> onFinish;

    @Shadow
    private float currentProgress;

    @Shadow
    private long fadeInStart;

    @Shadow
    private long fadeOutStart;

    @Shadow
    @Final
    private boolean fadeIn;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    public void onRender(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!AnvilcraftCoreShaders.isActive()) return;
        if (AnvilcraftCoreShaders.SPLASH == null) { AnvilcraftCoreShaders.registerShaders(); }
        int  i = guiGraphics.guiWidth();
        long k = Util.getMillis();
        if (this.fadeIn && this.fadeInStart == -1L) { this.fadeInStart = k; }

        float f  = this.fadeOutStart > -1L ? (float) (k - this.fadeOutStart) / 1000.0F : -1.0F;
        float f1 = this.fadeInStart > -1L ? (float) (k - this.fadeInStart) / 500.0F : -1.0F;
        float f2;
        GlStateManager._clearColor(0.0f, 0.0f, 0.0f, 1.0f);
        GlStateManager._clear(GL31.GL_COLOR_BUFFER_BIT | GL31.GL_DEPTH_BUFFER_BIT, false);
        if (f >= 1.0F) {
            if (this.minecraft.screen != null) {
                this.minecraft.screen.render(guiGraphics, 0, 0, delta);
            }

            //fill(matrices, 0, 0, i, j, withAlpha(BRAND_ARGB.getAsInt(), l1));
            f2 = 1.0F - Mth.clamp(f - 1.0F, 0.0F, 1.0F);
        } else if (this.fadeIn) {
            if (this.minecraft.screen != null && f1 < 1.0F) {
                this.minecraft.screen.render(guiGraphics, mouseX, mouseY, delta);
            }

            //fill(matrices, 0, 0, i, j, withAlpha(BRAND_ARGB.getAsInt(), l1));
            f2 = Mth.clamp(f1, 0.0F, 1.0F);
        } else {
            f2 = 1.0F;
        }

        RenderHelper.renderSplashScreen(f2);

        int    j2 = (int) ((double) guiGraphics.guiWidth() * 0.5);
        int    k2 = (int) ((double) guiGraphics.guiHeight() * 0.5);
        double d1 =
            Math.min((double) guiGraphics.guiWidth() * 0.75, (double) guiGraphics.guiHeight())
            * 0.25;
        int    i1 = (int) (d1 * 0.5);
        double d0 = d1 * (530f / 79f);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(770, 1);
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, f2);
        guiGraphics.blit(
            RenderHelper.LOGO,
            j2 - (int) d0 / 2,
            k2 - i1,
            (int) d0,
            (int) d1,
            0.0F,
            0.0F,
            530,
            79,
            530,
            79
        );
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        int   k1 = (int) ((double) guiGraphics.guiHeight() * 0.8325);
        float f6 = this.reload.getActualProgress();
        this.currentProgress =
            Mth.clamp(this.currentProgress * 0.95F + f6 * 0.050000012F, 0.0F, 1.0F);
        if (f < 1.0F) {
            this.customDrawProgressBar(
                guiGraphics,
                (i - (int) d0) / 2,
                k1 - 5,
                (i + (int) d0) / 2,
                k1 + 5,
                1.0F - Mth.clamp(f, 0.0F, 1.0F)
            );
        }

        if (f >= 2.0F) { this.minecraft.setOverlay(null); }

        if (this.fadeOutStart == -1L && this.reload.isDone() && (!this.fadeIn || f1 >= 2.0F)) {
            this.fadeOutStart =
                Util.getMillis(); // Moved up to guard against inf loops caused by callback
            try {
                this.reload.checkExceptions();
                this.onFinish.accept(Optional.empty());
            } catch (Throwable throwable) { this.onFinish.accept(Optional.of(throwable)); }

            if (this.minecraft.screen != null) {
                this.minecraft.screen
                    .init(this.minecraft, guiGraphics.guiWidth(), guiGraphics.guiHeight());
            }
        }
        ci.cancel();
    }

    private void customDrawProgressBar(
        GuiGraphics guiGraphics,
        int         minX,
        int         minY,
        int         maxX,
        int         maxY,
        float       opacity
    ) {
        int i = Mth.ceil((float) (maxX - minX - 2) * this.currentProgress);
        int j = Math.round(opacity * 255.0F);
        int k = FastColor.ARGB32.color(j, 116, 119, 236);
        guiGraphics
            .fill(minX + 2, minY + 2, minX + i, maxY - 2, FastColor.ARGB32.color(j, 203, 166, 247));
        guiGraphics.fill(minX + 1, minY, maxX - 1, minY + 1, k);
        guiGraphics.fill(minX + 1, maxY, maxX - 1, maxY - 1, k);
        guiGraphics.fill(minX, minY, minX + 1, maxY, k);
        guiGraphics.fill(maxX, minY, maxX - 1, maxY, k);
    }
}
