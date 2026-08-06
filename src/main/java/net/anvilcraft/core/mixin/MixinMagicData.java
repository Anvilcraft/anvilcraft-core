package net.anvilcraft.core.mixin;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import net.anvilcraft.core.Config;
import net.anvilcraft.core.botania.ManaHandler;
import net.anvilcraft.core.botania.ManaHandler.Operation;
import net.minecraft.server.level.ServerPlayer;
import org.apache.commons.lang3.tuple.Pair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MagicData.class)
public class MixinMagicData {
    @Shadow
    private ServerPlayer serverPlayer;

    @Inject(method = "getMana", at = @At("HEAD"), cancellable = true)
    protected void onGetMana(CallbackInfoReturnable<Float> cir) {
        if (Config.USE_BOTANIA_MANA.get() && serverPlayer != null) {
            Pair<Integer, Integer> values = ManaHandler.interact(serverPlayer, 0, Operation.GET);
            serverPlayer.getAttribute(AttributeRegistry.MAX_MANA)
                .setBaseValue(ManaHandler.convertToISS(values.getRight()));
            cir.setReturnValue(ManaHandler.convertToISS(values.getLeft()));
        }
    }

    @Inject(method = "setMana", at = @At("HEAD"), cancellable = true)
    protected void onSetMana(float mana, CallbackInfo ci) {
        if (Config.USE_BOTANIA_MANA.get() && serverPlayer != null) {
            int                    botMana = ManaHandler.convertFromISS(mana);
            Pair<Integer, Integer> values =
                ManaHandler.interact(serverPlayer, botMana, Operation.SET_MAX);
            serverPlayer.getAttribute(AttributeRegistry.MAX_MANA)
                .setBaseValue(ManaHandler.convertToISS(values.getRight()));
            ci.cancel();
        }
    }
}
