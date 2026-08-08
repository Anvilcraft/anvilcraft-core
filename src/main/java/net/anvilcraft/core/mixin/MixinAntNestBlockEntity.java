package net.anvilcraft.core.mixin;

import com.craisinlord.antarchy.content.block.entity.AntNestBlockEntity;

import net.anvilcraft.core.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AntNestBlockEntity.class)
public class MixinAntNestBlockEntity {

    @Inject(method = "serverTick", at = @At("HEAD"), cancellable = true)
    private static void onServerTick(ServerLevel level, BlockPos pos, BlockState state, AntNestBlockEntity nest, CallbackInfo ci) {
        if (!level.isClientSide && Config.MODPACK_MODE.get()) {
            if (!level.dimension().location().getNamespace().equals("minecraft") && state.getBlock() != Blocks.DIRT) {
                level.setBlock(pos, Blocks.DIRT.defaultBlockState(), Block.UPDATE_CLIENTS);
                ci.cancel();
            }
        }
    }
    
}
