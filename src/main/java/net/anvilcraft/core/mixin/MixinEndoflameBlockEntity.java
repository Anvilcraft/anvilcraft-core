package net.anvilcraft.core.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.rekindled.embers.api.power.IEmberPacketReceiver;
import com.rekindled.embers.api.tile.IEmberInputHint;
import com.rekindled.embers.entity.EmberPacketEntity;

import net.anvilcraft.core.Config;
import net.minecraft.world.item.ItemStack;
import vazkii.botania.common.block.block_entity.flower.generating.EndoflameBlockEntity;

@Mixin(EndoflameBlockEntity.class)
public class MixinEndoflameBlockEntity implements IEmberPacketReceiver, IEmberInputHint {

    @Shadow
    private int burnTime;
    @Shadow
	private int cooldownTime;

    @Override
    public boolean hasRoomFor(double amount) {
        return Config.EMBER_POWERED_ENDOFLAME.get() && cooldownTime <= 0 && burnTime <= 0;
    }

    @Override
    public boolean onReceive(EmberPacketEntity packet) {
        if (!Config.EMBER_POWERED_ENDOFLAME.get()) {
            return false;
        }
        double amount = packet.value;
        burnTime += (int) (amount * Config.EMBER_FUEL_TICKS.get());
        return true;
    }

    @Override
    public boolean shouldShowHintTooltip() {
        return Config.EMBER_POWERED_ENDOFLAME.get();
    }

    @Inject(method = "getBurnTime", at = @At("RETURN"), cancellable = true)
    protected void accore$onGetBurnTime(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (Config.DISABLE_ENDOFLAME_FUEL.get()) {
            cir.setReturnValue(0);
        }
    }
    
}
