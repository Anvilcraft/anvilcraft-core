package net.anvilcraft.core.mixin;

import com.cobblemon.mod.common.util.MoLangExtensionsKt;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MoLangExtensionsKt.class)
public class MixinMoLangExtensionsKt {
    @Redirect(
        method =
            "asExpressionLike(Ljava/lang/String;)Lcom/cobblemon/mod/common/api/molang/"
          + "ExpressionLike;",
        at =
            @At(value  = "INVOKE",
                target = "Lnet/minecraft/resources/ResourceLocation;tryParse(Ljava/lang/"
                       + "String;)Lnet/minecraft/resources/ResourceLocation;")
    )
    private static ResourceLocation
    strictTryParse(String input) {
        return strictParse(input);
    }

    private static ResourceLocation strictParse(String input) {
        int colon = input.indexOf(':');
        if (colon < 0) return null;
        String namespace = input.substring(0, colon);
        String path      = input.substring(colon + 1);
        if (!namespace.matches("[a-z0-9_.\\-]+")) return null;
        if (!path.matches("[a-z0-9_.\\-/]+")) return null;
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }
}
