package net.anvilcraft.core.mixin;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;

@Mixin (Ingredient.class)
public class MixinIngredient {

    @Shadow 
    @Final 
    private Ingredient.Value[] values;
    @Shadow 
    private ItemStack[] itemStacks;
    @Shadow 
    private ICustomIngredient customIngredient;

    @Overwrite 
    public ItemStack[] getItems() {
      if (this.itemStacks == null || this.itemStacks.length == 0 || this.itemStacks[0].is(Item.byBlock(Blocks.BARRIER))) {
         Stream<ItemStack> stream = this.customIngredient == null ? Arrays.stream(this.values).flatMap((value) -> value.getItems().stream()) : this.customIngredient.getItems();
         this.itemStacks = (ItemStack[])((Set)stream.collect(Collectors.toCollection(ItemStackLinkedSet::createTypeAndComponentsSet))).toArray((x$0) -> new ItemStack[x$0]);
      }

      return this.itemStacks;
   }
    
}
