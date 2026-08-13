package net.anvilcraft.core.embers;

public class SerializedComponents {
    
    public static interface IFluid {
        
    }

    public static interface IItem {
        
    }

    public static record Fluid(String fluid, int amount) implements IFluid {

    }

    public static record FluidTag(String tag, int amount) implements IFluid {

    }

    public static record Item(String item) implements IItem {

    }

    public static record ItemTag(String tag) implements IItem {

    }

}
