package net.anvilcraft.core.mixin;

import net.anvilcraft.core.infinity.Repair;
import net.lerariemann.infinity.util.loading.JsonGrabber;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;

@Mixin(JsonGrabber.class)
public class MixinJsonGrabber {
    @Shadow Codec<Object> decoder;
    @Shadow RegistryOps.RegistryInfoLookup registryInfoGetter;

    @ModifyVariable(method = "grab(Lnet/minecraft/resources/ResourceKey;Lcom/google/gson/JsonElement;Z)V", at = @At("HEAD"), argsOnly = true, remap = false)
    private JsonElement repair(JsonElement json, ResourceKey<?> key, JsonElement original, boolean force) {
        return Repair.repair(key.registry().getPath(), key.location().toString(), json, candidate -> {
            try {
                DataResult<Object> result = decoder.parse(RegistryOps.create(JsonOps.INSTANCE, registryInfoGetter), candidate);
                return result.error().isPresent();
            } catch (Exception e) {
                return true;
            }
        });
    }
}
