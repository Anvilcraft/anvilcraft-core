package net.anvilcraft.core;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.Objects;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL30C;

public class RenderHelper {
    public static final ResourceLocation LOGO = AnvilcraftCore.id("textures/gui/title/splash.png");
    public static final ResourceLocation ALEC = AnvilcraftCore.id("textures/alec.png");

    public static float shaderTime = 0f;

    public static void renderSplashScreen(float alpha) {
        // This shader is somehow borked on Intel. Not My fault!
        if (AnvilcraftCoreShaders.ACTIVE != null) {
            Objects.requireNonNull(AnvilcraftCoreShaders.SPLASH);
            RenderSystem.setShader(() -> AnvilcraftCoreShaders.SPLASH);
            if (AnvilcraftCoreShaders.ACTIVE.maxTime() > 0) {
                shaderTime = shaderTime % AnvilcraftCoreShaders.ACTIVE.maxTime();
            }
            AnvilcraftCoreShaders.SPLASH.getUniform("Time").set(shaderTime / 20.0f);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
            BufferBuilder buf = Tesselator.getInstance().begin(
                VertexFormat.Mode.QUADS,
                DefaultVertexFormat.POSITION
            );
            buf.addVertex(-1.0f, -1.0f, 0.0f);
            buf.addVertex(1.0f, -1.0f, 0.0f);
            buf.addVertex(1.0f, 1.0f, 0.0f);
            buf.addVertex(-1.0f, 1.0f, 0.0f);
            BufferUploader.drawWithShader(buf.buildOrThrow());

            if (AlecManager.HAS_ALEC) {
                float offset_x = (float) Math.sin(shaderTime / 35.);
                float offset_y = (float) Math.cos(shaderTime / 35.);

                var mtx = new Matrix4f()
                              .perspective(Mth.PI / 4f, 1f, 1.f, 100.f)
                              .translate(offset_x, offset_y, -5f)
                              .rotate(shaderTime * .025f, new Vector3f(0f, -1f, 0f));

                // clang-format off
                mtx.mul(new Matrix4f(
                    1.f, 0.f, 0.f, 0.f,
                    0.f, -1.f, 0.f, 0.f,
                    0.f, 0.f, 1.f, 0.f,
                    0.f, 0.f, 0.f, 1.f
                ));
                // clang-format on

                RenderSystem.setShader(() -> AnvilcraftCoreShaders.ALECUBUS);
                RenderSystem.setShaderTexture(0, ALEC);
                AnvilcraftCoreShaders.ALECUBUS.getUniform("Mtx").set(mtx);

                buf = Tesselator.getInstance().begin(
                    VertexFormat.Mode.QUADS,
                    DefaultVertexFormat.POSITION_TEX
                );

                alecVert(buf, -0.5, -0.5, -0.5, 1.0, 0.0);
                alecVert(buf, 0.5, -0.5, -0.5, 0.0, 0.0);
                alecVert(buf, 0.5, 0.5, -0.5, 0.0, 1.0);
                alecVert(buf, -0.5, 0.5, -0.5, 1.0, 1.0);

                alecVert(buf, -0.5, -0.5, 0.5, 0.0, 0.0);
                alecVert(buf, 0.5, -0.5, 0.5, 1.0, 0.0);
                alecVert(buf, 0.5, 0.5, 0.5, 1.0, 1.0);
                alecVert(buf, -0.5, 0.5, 0.5, 0.0, 1.0);

                alecVert(buf, -0.5, 0.5, 0.5, 1.0, 1.0);
                alecVert(buf, -0.5, 0.5, -0.5, 0.0, 1.0);
                alecVert(buf, -0.5, -0.5, -0.5, 0.0, 0.0);
                alecVert(buf, -0.5, -0.5, 0.5, 1.0, 0.0);

                alecVert(buf, 0.5, 0.5, 0.5, 0.0, 1.0);
                alecVert(buf, 0.5, 0.5, -0.5, 1.0, 1.0);
                alecVert(buf, 0.5, -0.5, -0.5, 1.0, 0.0);
                alecVert(buf, 0.5, -0.5, 0.5, 0.0, 0.0);

                alecVert(buf, -0.5, -0.5, -0.5, 0.0, 1.0);
                alecVert(buf, 0.5, -0.5, -0.5, 1.0, 1.0);
                alecVert(buf, 0.5, -0.5, 0.5, 1.0, 0.0);
                alecVert(buf, -0.5, -0.5, 0.5, 0.0, 0.0);

                alecVert(buf, -0.5, 0.5, -0.5, 0.0, 1.0);
                alecVert(buf, 0.5, 0.5, -0.5, 1.0, 1.0);
                alecVert(buf, 0.5, 0.5, 0.5, 1.0, 0.0);
                alecVert(buf, -0.5, 0.5, 0.5, 0.0, 0.0);

                GlStateManager._enableDepthTest();
                GlStateManager._disableCull();
                GL30C.glClear(GL30C.GL_DEPTH_BUFFER_BIT);
                BufferUploader.drawWithShader(buf.buildOrThrow());
                GL30C.glClear(GL30C.GL_DEPTH_BUFFER_BIT);
                GlStateManager._disableDepthTest();
                GlStateManager._enableCull();
            }
        } else {
            //int width  = Minecraft.getInstance().getWindow().getGuiScaledWidth();
            //int height = Minecraft.getInstance().getWindow().getGuiScaledHeight();

            //var bgTexture =
            //    AlecManager.HAS_ALEC ? ALEC :
            //    ResourceLocation.withDefaultNamespace("textures/gui/options_background.png");

            //Tesselator   tesselator    = Tesselator.getInstance();
            //BufferBuilder bufferbuilder = Tesselator.getInstance().begin(
            //    VertexFormat.Mode.QUADS,
            //    DefaultVertexFormat.POSITION_TEX_COLOR
            //);
            //RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            //RenderSystem.setShaderTexture(0, bgTexture);
            //RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            //bufferbuilder.addVertex(0.0f,  height, 0.0f)
            //    .setUv(0.0F, (float) height / 32.0F)
            //    .setColor(64, 64, 64, 255);
            //bufferbuilder.addVertex( width,  height, 0.0f)
            //    .setUv(width / 32.0F, height / 32.0F)
            //    .setColor(64, 64, 64, 255);
            //bufferbuilder.addVertex( width, 0.0f, 0.0f)
            //    .setUv( width / 32.0F, 0f)
            //    .setColor(64, 64, 64, 255);
            //bufferbuilder.addVertex(0.0f, 0.0f, 0.0f).setUv(0.0F, 0f).setColor(64, 64, 64, 255);
            //tesselator.draw();
        }
    }

    private static void alecVert(
        BufferBuilder buf,
        double        x,
        double        y,
        double        z,
        double        u,
        double        v
    ) {
        buf.addVertex((float) x, (float) y, (float) z).setUv((float) u, (float) v);
    }
}
