package net.anvilcraft.core.mixin.client;

import net.anvilcraft.core.RenderHelper;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MixinMinecraft {
    @Unique
    private long lastFrameTime = System.nanoTime();

    @Inject(method = "runTick", at = @At("HEAD"))
    private void onRunTick(boolean alec, CallbackInfo ci) {
        long  now = System.nanoTime();
        float dt  = ((float) ((now - this.lastFrameTime) / 1000)) / 50000; // in ticks

        RenderHelper.shaderTime += dt;
        this.lastFrameTime       = now;
    }
}
