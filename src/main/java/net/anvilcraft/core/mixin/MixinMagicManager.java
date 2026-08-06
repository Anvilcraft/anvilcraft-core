package net.anvilcraft.core.mixin;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import net.anvilcraft.core.Config;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MagicManager.class)
public class MixinMagicManager {
    @Inject(method = "regenPlayerMana", at = @At("HEAD"), cancellable = true)
    protected void onRegenPlayerMana(
        ServerPlayer                    serverPlayer,
        MagicData                       playerMagicData,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (Config.USE_BOTANIA_MANA.get() && serverPlayer != null) { cir.setReturnValue(true); }
    }
}
