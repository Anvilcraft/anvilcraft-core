package net.anvilcraft.core.embers;

import net.anvilcraft.anvillib.recipe.BaseSerializedRecipe;
import net.anvilcraft.core.embers.SerializedComponents.IFluid;

public class SerializedMixerRecipe extends BaseSerializedRecipe {
    
    public IFluid[] inputs;
    public IFluid output;

    public SerializedMixerRecipe(IFluid[] inputs, IFluid output) {
        super("embers:mixing");
        this.inputs = inputs;
        this.output = output;
    }

}
