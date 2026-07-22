package net.anvilcraft.core.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

@Mixin(targets = {"slimeknights/mantle/recipe/data/ItemNameIngredient"})
public class MixinItemNameIngredient {

    @Shadow
    @Final
    private List<ResourceLocation> names;

    @Overwrite
    public boolean test(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return names.stream().anyMatch(name -> name.equals(id));
    }
    
}
