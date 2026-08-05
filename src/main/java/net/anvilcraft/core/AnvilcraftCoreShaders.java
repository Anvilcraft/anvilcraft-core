package net.anvilcraft.core;

import com.mojang.blaze3d.platform.GlUtil;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.io.IOException;
import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;

public class AnvilcraftCoreShaders {
    public static ShaderInstance SPLASH;
    public static ShaderInstance ALECUBUS;

    // This method is called from SplashOverlayMixin as Forge has no fitting event that
    // fires early enough (and not too early).
    public static void registerShaders() {
        // This shader is somehow borked on Intel. Not My fault!
        if (GlUtil.getVendor().equals("Intel")) return;
        AnvilcraftCore.LOGGER.info("Registering Shaders");

        try {
            int n = new Random().nextInt(4) + 1;
            SPLASH = new ShaderInstance(
                Minecraft.getInstance().getResourceManager(),
                AnvilcraftCore.id("splash" + n),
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
}
