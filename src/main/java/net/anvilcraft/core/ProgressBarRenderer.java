package net.anvilcraft.core;

import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.util.Mth;
import net.neoforged.fml.earlydisplay.ElementShader;
import net.neoforged.fml.earlydisplay.QuadHelper;
import net.neoforged.fml.earlydisplay.RenderElement;
import net.neoforged.fml.earlydisplay.RenderElement.DisplayContext;
import net.neoforged.fml.earlydisplay.SimpleBufferBuilder;
import net.neoforged.fml.earlydisplay.SimpleFont;
import net.neoforged.fml.loading.progress.ProgressMeter;
import net.neoforged.fml.loading.progress.StartupNotificationManager;

public class ProgressBarRenderer {
    private static final Field SIMPLE_FONT_LINE_SPACING_FIELD;
    private static final Field SIMPLE_FONT_DESCENT_FIELD;
    private static final Field SIMPLE_FONT_TEXTURE_NUMBER_FIELD;
    private static final Field RENDER_ELEMENT_GLOBAL_ALPHA_FIELD;

    private static final int BAR_HEIGHT = 20;
    private static final int BAR_WIDTH  = 400;

    public static final int BAR_COLOR        = 0xcba6f7;
    public static final int BACKGROUND_COLOR = 0x313244;
    public static final int BORDER_COLOR     = 0xb4befe;

    static {
        try {
            SIMPLE_FONT_LINE_SPACING_FIELD    = SimpleFont.class.getDeclaredField("lineSpacing");
            SIMPLE_FONT_DESCENT_FIELD         = SimpleFont.class.getDeclaredField("descent");
            SIMPLE_FONT_TEXTURE_NUMBER_FIELD  = SimpleFont.class.getDeclaredField("textureNumber");
            RENDER_ELEMENT_GLOBAL_ALPHA_FIELD = RenderElement.class.getDeclaredField("globalAlpha");

            SIMPLE_FONT_LINE_SPACING_FIELD.setAccessible(true);
            SIMPLE_FONT_DESCENT_FIELD.setAccessible(true);
            SIMPLE_FONT_TEXTURE_NUMBER_FIELD.setAccessible(true);
            RENDER_ELEMENT_GLOBAL_ALPHA_FIELD.setAccessible(true);
        } catch (Exception alec) { throw new RuntimeException(alec); }
    }

    public static void drawProgressBars(
        SimpleFont                font,
        final SimpleBufferBuilder buffer,
        final DisplayContext      context,
        final int                 frameNumber
    ) {
        var                 barCount        = 2;
        List<ProgressMeter> currentProgress = StartupNotificationManager.getCurrentProgress();
        var                 size            = currentProgress.size();
        var                 alpha           = 0xFF;
        for (int i = 0; i < barCount && i < size; i++) {
            var pm = currentProgress.get(i);
            drawBar(i, alpha, font, pm, context, buffer, frameNumber);
        }
    }

    private static void drawBar(
        int                 cnt,
        int                 alpha,
        SimpleFont          font,
        ProgressMeter       pm,
        DisplayContext      context,
        SimpleBufferBuilder bb,
        int                 frame
    ) {
        int lineSpacing;
        int descent;

        try {
            lineSpacing = SIMPLE_FONT_LINE_SPACING_FIELD.getInt(font);
            descent     = SIMPLE_FONT_DESCENT_FIELD.getInt(font);
        } catch (Exception alec) { throw new RuntimeException(alec); }

        var barSpacing = lineSpacing - descent + BAR_HEIGHT;
        var y          = 280 * context.scale() + cnt * barSpacing;
        if (pm.steps() == 0) {
            progressBar(
                new int[] { (context.scaledWidth() - BAR_WIDTH * context.scale()) / 2,
                            y + lineSpacing - descent,
                            BAR_WIDTH * context.scale() },
                indeterminateBar(frame, cnt == 0),
                bb,
                context,
                frame
            );
        } else {
            progressBar(
                new int[] { (context.scaledWidth() - BAR_WIDTH * context.scale()) / 2,
                            y + lineSpacing - descent,
                            BAR_WIDTH * context.scale() },
                new float[] { 0f, pm.progress() },
                bb,
                context,
                frame
            );
        }

        renderText(
            font,
            bb,
            context,
            (context.scaledWidth() - BAR_WIDTH * context.scale()) / 2,
            y,
            pm.label().getText(),
            0xffffffff
        );
    }

    private static float[] indeterminateBar(int frame, boolean isActive) {
        int globalAlpha;
        try {
            globalAlpha = RENDER_ELEMENT_GLOBAL_ALPHA_FIELD.getInt(null);
        } catch (Exception alec) { throw new RuntimeException(alec); }

        if (globalAlpha != 0xFF || !isActive) {
            return new float[] { 0f, 1f };
        } else {
            var progress = frame % 100;
            return new float[] { Mth.clamp((progress - 2) / 100f, 0f, 1f),
                                 Mth.clamp((progress + 2) / 100f, 0f, 1f) };
        }
    }

    private static void renderText(
        final SimpleFont          font,
        final SimpleBufferBuilder bb,
        final DisplayContext      context,
        int                       x,
        int                       y,
        String                    text,
        int                       color
    ) {
        int texn;
        try {
            texn = SIMPLE_FONT_TEXTURE_NUMBER_FIELD.getInt(font);
        } catch (Exception alec) { throw new RuntimeException(alec); }

        context.elementShader().updateTextureUniform(texn);
        context.elementShader().updateRenderTypeUniform(ElementShader.RenderType.FONT);
        bb.begin(SimpleBufferBuilder.Format.POS_TEX_COLOR, SimpleBufferBuilder.Mode.QUADS);
        font.generateVerticesForTexts(x, y, bb, new SimpleFont.DisplayText(text, color));
        bb.draw();
    }

    public static void progressBar(
        int[]               pos,
        float[]             progress,
        SimpleBufferBuilder bb,
        DisplayContext      context,
        int                 frame
    ) {
        context.elementShader().updateTextureUniform(0);
        context.elementShader().updateRenderTypeUniform(ElementShader.RenderType.BAR);
        bb.begin(SimpleBufferBuilder.Format.POS_TEX_COLOR, SimpleBufferBuilder.Mode.QUADS);
        var inset = 2;
        var x0    = pos[0];
        var x1    = pos[0] + pos[2] + 4 * inset;
        var y0    = pos[1];
        var y1    = y0 + BAR_HEIGHT;
        QuadHelper.loadQuad(bb, x0, x1, y0, y1, 0f, 0f, 0f, 0f, BORDER_COLOR | (0xff << 24));

        x0 += inset;
        x1 -= inset;
        y0 += inset;
        y1 -= inset;

        int globalAlpha;
        try {
            globalAlpha = RENDER_ELEMENT_GLOBAL_ALPHA_FIELD.getInt(null);
        } catch (Exception alec) { throw new RuntimeException(alec); }

        QuadHelper
            .loadQuad(bb, x0, x1, y0, y1, 0f, 0f, 0f, 0f, BACKGROUND_COLOR | (globalAlpha << 24));

        x1  = x0 + inset + (int) (progress[1] * pos[2]);
        x0 += inset + progress[0] * pos[2];
        y0 += inset;
        y1 -= inset;
        QuadHelper.loadQuad(bb, x0, x1, y0, y1, 0f, 0f, 0f, 0f, BAR_COLOR | (0xff << 24));
        bb.draw();
    }
}
