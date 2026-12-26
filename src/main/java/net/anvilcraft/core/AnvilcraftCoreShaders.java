package net.anvilcraft.core;

import com.mojang.blaze3d.platform.GlUtil;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.io.IOException;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;

public class AnvilcraftCoreShaders {
    public static ShaderInstance SPLASH;
    public static ShaderInstance ALECUBUS;
    public static Shader ACTIVE;

    public static List<Shader> SHADERS = List.of(
        new Shader(AnvilcraftCore.id("splash1"), 0, true),
        new Shader(AnvilcraftCore.id("splash2"), 2400, true),
        new Shader(AnvilcraftCore.id("splash3"), 0, true),
        new Shader(AnvilcraftCore.id("splash4"), 0, true)
    );

    // This method is called from SplashOverlayMixin as Forge has no fitting event that
    // fires early enough (and not too early).
    public static void registerShaders() {
        AnvilcraftCore.LOGGER.info("Registering Shaders");

        if (GlUtil.getVendor().equals("Intel")) {
            SHADERS = SHADERS.stream().filter(Shader::intelCompatible).toList();
        }
        int n = new Random().nextInt(SHADERS.size());
        ACTIVE = SHADERS.get(n);

        try {
            SPLASH = new ShaderInstance(
                Minecraft.getInstance().getResourceManager(),
                ACTIVE.location(),
                DefaultVertexFormat.POSITION
            );
            ALECUBUS = new ShaderInstance(
                Minecraft.getInstance().getResourceManager(),
                AnvilcraftCore.id("alecubus"),
                DefaultVertexFormat.POSITION_TEX
            );
        } catch (IOException e) {
            AnvilcraftCore.LOGGER.error("Error registering shaders", e);
            throw new RuntimeException(e);
        }
    }

    public static boolean isActive() {
        if (Config.CUSTOM_BACKGROUNDS.get() && ACTIVE == null) {
            registerShaders();
        }
        return Config.CUSTOM_BACKGROUNDS.get() && ACTIVE != null;
    }

    public static record Shader(ResourceLocation location, int maxTime, boolean intelCompatible) {
    }

}
