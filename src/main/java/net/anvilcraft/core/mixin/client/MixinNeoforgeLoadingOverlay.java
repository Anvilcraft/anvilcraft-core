package net.anvilcraft.core.mixin.client;

import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import net.anvilcraft.core.AnvilcraftCoreShaders;
import net.anvilcraft.core.ProgressBarRenderer;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.util.Mth;
import net.neoforged.fml.earlydisplay.ColourScheme;
import net.neoforged.fml.earlydisplay.DisplayWindow;
import net.neoforged.fml.earlydisplay.EarlyFramebuffer;
import net.neoforged.fml.earlydisplay.ElementShader;
import net.neoforged.fml.earlydisplay.RenderElement;
import net.neoforged.fml.earlydisplay.SimpleBufferBuilder;
import net.neoforged.fml.earlydisplay.SimpleFont;
import net.neoforged.fml.loading.progress.ProgressMeter;
import net.neoforged.neoforge.client.loading.NeoForgeLoadingOverlay;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL30C;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NeoForgeLoadingOverlay.class)
public class MixinNeoforgeLoadingOverlay extends LoadingOverlay {
    private static final Field  DISPLAY_WINDOW_FRAMEBUFFER_FIELD;
    private static final Field  DISPLAY_WINDOW_ELEMENT_SHADER_FIELD;
    private static final Field  DISPLAY_WINDOW_ELEMENTS_FIELD;
    private static final Field  DISPLAY_WINDOW_FONT_FIELD;
    private static final Field  DISPLAY_WINDOW_FRAMECOUNT_FIELD;
    private static final Method DISPLAY_WINDOW_PAINT_FRAMEBUFFER_METHOD;
    private static final Method EARLY_FRAMEBUFFER_ACTIVATE_METHOD;
    private static final Method EARLY_FRAMEBUFFER_DEACTIVATE_METHOD;

    static {
        try {
            // All this is only needed because the retards who wrote the early display window logic
            // made everything private because they were unfortunately taught in computer science
            // class that encapsulation is a good concept which is, in fact, not the case. A shame.
            DISPLAY_WINDOW_FRAMEBUFFER_FIELD = DisplayWindow.class.getDeclaredField("framebuffer");
            DISPLAY_WINDOW_ELEMENT_SHADER_FIELD =
                DisplayWindow.class.getDeclaredField("elementShader");
            DISPLAY_WINDOW_ELEMENTS_FIELD   = DisplayWindow.class.getDeclaredField("elements");
            DISPLAY_WINDOW_FONT_FIELD       = DisplayWindow.class.getDeclaredField("font");
            DISPLAY_WINDOW_FRAMECOUNT_FIELD = DisplayWindow.class.getDeclaredField("framecount");
            DISPLAY_WINDOW_PAINT_FRAMEBUFFER_METHOD =
                DisplayWindow.class.getDeclaredMethod("paintFramebuffer");
            EARLY_FRAMEBUFFER_ACTIVATE_METHOD =
                EarlyFramebuffer.class.getDeclaredMethod("activate");
            EARLY_FRAMEBUFFER_DEACTIVATE_METHOD =
                EarlyFramebuffer.class.getDeclaredMethod("deactivate");

            DISPLAY_WINDOW_FRAMEBUFFER_FIELD.setAccessible(true);
            DISPLAY_WINDOW_ELEMENT_SHADER_FIELD.setAccessible(true);
            DISPLAY_WINDOW_ELEMENTS_FIELD.setAccessible(true);
            DISPLAY_WINDOW_FONT_FIELD.setAccessible(true);
            DISPLAY_WINDOW_FRAMECOUNT_FIELD.setAccessible(true);
            DISPLAY_WINDOW_PAINT_FRAMEBUFFER_METHOD.setAccessible(true);
            EARLY_FRAMEBUFFER_ACTIVATE_METHOD.setAccessible(true);
            EARLY_FRAMEBUFFER_DEACTIVATE_METHOD.setAccessible(true);
        } catch (Exception alec) { throw new RuntimeException(alec); }
    }

    @Shadow
    @Final
    private ProgressMeter progressMeter;

    @Shadow
    @Final
    private DisplayWindow displayWindow;

    private SimpleBufferBuilder progressBarBB;

    public MixinNeoforgeLoadingOverlay(
        Minecraft                     minecraft,
        ReloadInstance                reload,
        Consumer<Optional<Throwable>> onFinish,
        boolean                       fadeIn
    ) {
        super(minecraft, reload, onFinish, fadeIn);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    public void onInit(
        final Minecraft      alec1,
        final ReloadInstance alec2,
        final Consumer<Optional<Throwable>> alec3,
        DisplayWindow                       alec4,
        CallbackInfo                        ci
    ) {
        try {
            @SuppressWarnings({ "unchecked", "ALEC" })
            var elems = (List<RenderElement>) DISPLAY_WINDOW_ELEMENTS_FIELD.get(this.displayWindow);

            // remove mojank logo
            elems.remove(0);

            // use our progress bars, remove default ones
            elems.remove(4);
        } catch (Exception alec) { throw new RuntimeException(alec); }
        this.progressBarBB = new SimpleBufferBuilder(1);
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    public void onRender(
        final GuiGraphics graphics,
        final int         mouseX,
        final int         mouseY,
        final float       partialTick,
        CallbackInfo ci
    ) {
        if (!AnvilcraftCoreShaders.isActive()) return;
        AccessorLoadingOverlay acc = (AccessorLoadingOverlay) (Object) this;

        super.render(graphics, mouseX, mouseY, partialTick);

        long  millis       = Util.getMillis();
        float fadeouttimer = acc.getFadeOutStart() > -1L
                               ? (float) (millis - acc.getFadeOutStart()) / 1000.0F
                               : -1.0F;
        var   fade         = 1.0F - Mth.clamp(fadeouttimer - 1.0F, 0.0F, 1.0F);
        acc.setCurrentProgress(Mth.clamp(
            acc.getCurrentProgress() * 0.95F + acc.getReload().getActualProgress() * 0.05F,
            0.0F,
            1.0F
        ));
        progressMeter.setAbsolute(Mth.ceil(acc.getCurrentProgress() * 1000));

        // This is a reimplementation of displayWindow.render() that doesn't set a solid background
        try {
            // ===== reflection shit ====
            var framebuffer =
                (EarlyFramebuffer) DISPLAY_WINDOW_FRAMEBUFFER_FIELD.get(displayWindow);
            var elementShader =
                (ElementShader) DISPLAY_WINDOW_ELEMENT_SHADER_FIELD.get(displayWindow);

            // ===== reimplementation ====
            var currentVAO = GL30C.glGetInteger(GL30C.GL_VERTEX_ARRAY_BINDING);
            var currentFB  = GL30C.glGetInteger(GL30C.GL_READ_FRAMEBUFFER_BINDING);
            GL30C.glViewport(
                0,
                0,
                displayWindow.context().scaledWidth(),
                displayWindow.context().scaledHeight()
            );
            EARLY_FRAMEBUFFER_ACTIVATE_METHOD.invoke(framebuffer);
            GL30C.glClearColor(0f, 0f, 0f, 0f);
            elementShader.activate();
            elementShader.updateScreenSizeUniform(
                displayWindow.context().scaledWidth(),
                displayWindow.context().scaledHeight()
            );

            DISPLAY_WINDOW_PAINT_FRAMEBUFFER_METHOD.invoke(displayWindow);
            ProgressBarRenderer.drawProgressBars(
                (SimpleFont) DISPLAY_WINDOW_FONT_FIELD.get(this.displayWindow),
                this.progressBarBB,
                displayWindow.context(),
                DISPLAY_WINDOW_FRAMECOUNT_FIELD.getInt(this.displayWindow)
            );

            elementShader.clear();
            EARLY_FRAMEBUFFER_DEACTIVATE_METHOD.invoke(framebuffer);
            GL30C.glBindVertexArray(currentVAO);
            GL30C.glBindFramebuffer(GL30C.GL_FRAMEBUFFER, currentFB);
        } catch (Exception alec) { throw new RuntimeException(alec); }

        var fbWidth  = acc.getMinecraft().getWindow().getWidth();
        var fbHeight = acc.getMinecraft().getWindow().getHeight();
        GL30C.glViewport(0, 0, fbWidth, fbHeight);
        final var twidth  = this.displayWindow.context().width();
        final var theight = this.displayWindow.context().height();
        var       wscale  = (float) fbWidth / twidth;
        var       hscale  = (float) fbHeight / theight;
        var       scale   = this.displayWindow.context().scale() * Math.min(wscale, hscale) / 2f;
        var       wleft   = Mth.clamp(fbWidth * 0.5f - scale * twidth, 0, fbWidth);
        var       wtop    = Mth.clamp(fbHeight * 0.5f - scale * theight, 0, fbHeight);
        var       wright  = Mth.clamp(fbWidth * 0.5f + scale * twidth, 0, fbWidth);
        var       wbottom = Mth.clamp(fbHeight * 0.5f + scale * theight, 0, fbHeight);

        GlStateManager.glActiveTexture(GlConst.GL_TEXTURE0);
        RenderSystem.disableCull();
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, fade);
        RenderSystem.getModelViewMatrix().identity();
        RenderSystem.setProjectionMatrix(
            new Matrix4f().setOrtho(0.0F, fbWidth, 0.0F, fbHeight, 0.1f, -0.1f),
            VertexSorting.ORTHOGRAPHIC_Z
        );
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlConst.GL_SRC_ALPHA, GlConst.GL_ONE_MINUS_SRC_ALPHA);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, displayWindow.getFramebufferTextureId());
        BufferBuilder bufferbuilder = Tesselator.getInstance().begin(
            VertexFormat.Mode.QUADS,
            DefaultVertexFormat.POSITION_TEX_COLOR
        );
        bufferbuilder.addVertex(wleft, wbottom, 0f).setUv(0, 0).setColor(1f, 1f, 1f, fade);
        bufferbuilder.addVertex(wright, wbottom, 0f).setUv(1, 0).setColor(1f, 1f, 1f, fade);
        bufferbuilder.addVertex(wright, wtop, 0f).setUv(1, 1).setColor(1f, 1f, 1f, fade);
        bufferbuilder.addVertex(wleft, wtop, 0f).setUv(0, 1).setColor(1f, 1f, 1f, fade);
        GL30C.glTexParameterIi(
            GlConst.GL_TEXTURE_2D,
            GlConst.GL_TEXTURE_MIN_FILTER,
            GlConst.GL_NEAREST
        );
        GL30C.glTexParameterIi(
            GlConst.GL_TEXTURE_2D,
            GlConst.GL_TEXTURE_MAG_FILTER,
            GlConst.GL_NEAREST
        );
        BufferUploader.drawWithShader(bufferbuilder.buildOrThrow());
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1f);

        if (fadeouttimer >= 2.0F) {
            progressMeter.complete();
            acc.getMinecraft().setOverlay(null);
            this.displayWindow.close();
        }

        if (acc.getFadeOutStart() == -1L && acc.getReload().isDone()) {
            acc.setFadeOutStart(Util.getMillis());
            try {
                acc.getReload().checkExceptions();
                acc.getOnFinish().accept(Optional.empty());
            } catch (Throwable throwable) { acc.getOnFinish().accept(Optional.of(throwable)); }

            if (acc.getMinecraft().screen != null) {
                acc.getMinecraft().screen.init(
                    acc.getMinecraft(),
                    acc.getMinecraft().getWindow().getGuiScaledWidth(),
                    acc.getMinecraft().getWindow().getGuiScaledHeight()
                );
            }
        }
        ci.cancel();
    }

    @Shadow
    private static void addQuad(
        VertexConsumer      bufferbuilder,
        float               x0,
        float               x1,
        float               y0,
        float               y1,
        ColourScheme.Colour colour,
        float               fade
    ) {}
}
