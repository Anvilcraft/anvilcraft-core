package net.anvilcraft.core.mixin;

import blusunrize.immersiveengineering.common.world.Villages;
import net.anvilcraft.core.Config;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Villages.class)
public class MixinVillages {
    @Inject(method = "addToPool", at = @At("HEAD"), cancellable = true)
    private static void onAddToPool(
        ResourceLocation poolId,
        ResourceLocation toAdd,
        RegistryAccess   regAccess,
        CallbackInfo     ci
    ) {
        if (Config.MODPACK_MODE.get()) { ci.cancel(); }
    }
}
