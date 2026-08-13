package net.anvilcraft.core.embers;

import net.anvilcraft.anvillib.recipe.BaseSerializedRecipe;
import net.anvilcraft.core.embers.SerializedComponents.IFluid;
import net.anvilcraft.core.embers.SerializedComponents.IItem;

public class SerializedStampingRecipe extends BaseSerializedRecipe {

    public IFluid fluid;
    public IItem output;
    public IItem stamp;

    

    public SerializedStampingRecipe(IFluid fluid, IItem output, IItem stamp) {
        super("embers:stamping");
        this.fluid = fluid;
        this.output = output;
        this.stamp = stamp;
    }
    
}
