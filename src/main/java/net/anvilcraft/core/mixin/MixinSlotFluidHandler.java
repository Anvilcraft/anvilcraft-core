package net.anvilcraft.core.mixin;

import aztech.modern_industrialization.MIFluids;
import aztech.modern_industrialization.thirdparty.fabrictransfer.api.bridge.SlotFluidHandler;
import aztech.modern_industrialization.thirdparty.fabrictransfer.api.fluid.FluidVariant;
import aztech.modern_industrialization.thirdparty.fabrictransfer.api.storage.base.SingleSlotStorage;
import aztech.modern_industrialization.thirdparty.fabrictransfer.api.transaction.Transaction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(SlotFluidHandler.class)
public abstract class MixinSlotFluidHandler {
    @Shadow
    @Final
    protected SingleSlotStorage<FluidVariant> storage;

    @Shadow
    protected abstract boolean disallowIo();

    private static final TagKey<Fluid> STEAM_KEY =
        TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("c", "steam"));

    @Overwrite
    public int fill(FluidStack stack, IFluidHandler.FluidAction action) {
        if (this.disallowIo() || stack.isEmpty()) { return 0; }
        try (Transaction tx = Transaction.hackyOpen();) {
            FluidVariant variant =
                stack.is(STEAM_KEY) ? MIFluids.STEAM.variant() : FluidVariant.of(stack);

            long inserted = this.storage.insert(variant, stack.getAmount(), tx);
            if (action.execute()) { tx.commit(); }
            int n = (int) inserted;
            return n;
        }
    }
}
