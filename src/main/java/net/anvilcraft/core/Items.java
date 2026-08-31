package net.anvilcraft.core;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

public class Items {
    public static final DeferredItem<Item> BLAZING_FRAGMENT =
        AnvilcraftCore.ITEMS.registerSimpleItem("blazing_fragment", new Item.Properties());
    public static final DeferredItem<Item> SCULK_FRAGMENT =
        AnvilcraftCore.ITEMS.registerSimpleItem("sculk_fragment", new Item.Properties());
    public static final DeferredItem<Item> PRISMARINE_FRAGMENT =
        AnvilcraftCore.ITEMS.registerSimpleItem("prismarine_fragment", new Item.Properties());
    public static final DeferredItem<Item> SUN_FRAGMENT =
        AnvilcraftCore.ITEMS.registerSimpleItem("sun_fragment", new Item.Properties());
    public static final DeferredItem<Item> OMINOUS_FRAGMENT =
        AnvilcraftCore.ITEMS.registerSimpleItem("ominous_fragment", new Item.Properties());
    public static final DeferredItem<Item> ANCIENT_FRAGMENT =
        AnvilcraftCore.ITEMS.registerSimpleItem("ancient_fragment", new Item.Properties());
    public static final DeferredItem<Item> RESIN_FRAGMENT =
        AnvilcraftCore.ITEMS.registerSimpleItem("resin_fragment", new Item.Properties());
    public static final DeferredItem<Item> NETHER_STAR_FRAGMENT =
        AnvilcraftCore.ITEMS.registerSimpleItem("nether_star_fragment", new Item.Properties());
    public static final DeferredItem<Item> ALEC_ESSENCE =
        AnvilcraftCore.ITEMS.registerSimpleItem("alec_essence", new Item.Properties());

    public static void init() {}

    public static void addToCreativeTab(CreativeModeTab.Output output) {
        output.accept(BLAZING_FRAGMENT);
        output.accept(SCULK_FRAGMENT);
        output.accept(PRISMARINE_FRAGMENT);
        output.accept(SUN_FRAGMENT);
        output.accept(OMINOUS_FRAGMENT);
        output.accept(ANCIENT_FRAGMENT);
        output.accept(RESIN_FRAGMENT);
        output.accept(NETHER_STAR_FRAGMENT);
        output.accept(ALEC_ESSENCE);
    }
}
