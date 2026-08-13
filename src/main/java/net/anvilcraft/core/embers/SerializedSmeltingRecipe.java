package net.anvilcraft.core.embers;

import net.anvilcraft.anvillib.recipe.BaseSerializedRecipe;
import net.anvilcraft.core.embers.SerializedComponents.IFluid;
import net.anvilcraft.core.embers.SerializedComponents.IItem;

public class SerializedSmeltingRecipe extends BaseSerializedRecipe {

    public IItem input;
    public IFluid output;

    public SerializedSmeltingRecipe(IItem input, IFluid output) {
        super("embers:melting");
        this.input = input;
        this.output = output;
    }
    
}
