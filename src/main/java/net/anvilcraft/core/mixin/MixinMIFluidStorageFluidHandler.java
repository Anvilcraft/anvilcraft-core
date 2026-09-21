package net.anvilcraft.core.mixin;

import aztech.modern_industrialization.MIFluids;
import aztech.modern_industrialization.inventory.MIFluidStorage;
import aztech.modern_industrialization.thirdparty.fabrictransfer.api.fluid.FluidVariant;
import aztech.modern_industrialization.thirdparty.fabrictransfer.api.transaction.Transaction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MIFluidStorage.FluidHandler.class)
public abstract class MixinMIFluidStorageFluidHandler {
    @Shadow
    private MIFluidStorage this$0;

    @Shadow
    public abstract net.neoforged.neoforge.fluids.FluidStack getFluidInTank(int tank);

    private static final TagKey<Fluid> STEAM_KEY =
        TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("c", "steam"));

    @Overwrite
    public int fill(FluidStack stack, IFluidHandler.FluidAction action) {
        if (stack.isEmpty()) { return 0; }
        try (Transaction tx = Transaction.hackyOpen();) {
            FluidVariant variant =
                stack.is(STEAM_KEY) ? MIFluids.STEAM.variant() : FluidVariant.of(stack);

            long result = this.this$0.insert(variant, stack.getAmount(), tx);
            if (result > 0L && action.execute()) { tx.commit(); }
            int n = (int) result;
            return n;
        }
    }

    @ModifyVariable(at = @At("HEAD"), method = "isFluidValid", ordinal = 0, argsOnly = true)
    public FluidStack transformSteamForValidityCheck(FluidStack stack) {
        if (stack.is(STEAM_KEY)) {
            return new FluidStack(
                Holder.direct(MIFluids.STEAM.asFluid()),
                stack.getAmount(),
                stack.getComponentsPatch()
            );
        }
        return stack;
    }
}
