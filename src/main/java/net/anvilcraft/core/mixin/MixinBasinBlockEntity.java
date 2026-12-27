package net.anvilcraft.core.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;

import net.anvilcraft.core.Config;

@Mixin(BasinBlockEntity.class)
public class MixinBasinBlockEntity {

    @ModifyArg(
        method = "addBehaviours",
        at = @At(
            value = "INVOKE",
            target = "Lcom/simibubi/create/foundation/blockEntity/behaviour/fluid/SmartFluidTankBehaviour;<init>(Lcom/simibubi/create/foundation/blockEntity/behaviour/BehaviourType;Lcom/simibubi/create/foundation/blockEntity/SmartBlockEntity;IIZ)V"
        ),
        index = 2
    )
    private int modifyTankCount(int originalTanks) {
        return Config.CREATE_BASIN_TANK_COUNT.get();
    }

    @ModifyArg(
        method = "addBehaviours",
        at = @At(
            value = "INVOKE",
            target = "Lcom/simibubi/create/foundation/blockEntity/behaviour/fluid/SmartFluidTankBehaviour;<init>(Lcom/simibubi/create/foundation/blockEntity/behaviour/BehaviourType;Lcom/simibubi/create/foundation/blockEntity/SmartBlockEntity;IIZ)V"
        ),
        index = 3
    )
    private int modifyTankCapacity(int originalCapacity) {
        return Config.CREATE_BASIN_TANK_CAPACITY.get();
    }
    
}
