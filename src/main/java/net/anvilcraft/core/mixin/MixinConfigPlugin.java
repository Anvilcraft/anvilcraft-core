package net.anvilcraft.core.mixin;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class MixinConfigPlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        LoadingModList list = LoadingModList.get();
        if ("net.anvilcraft.core.mixin.MixinEndoflameBlockEntity".equals(mixinClassName)) {
            return list.getModFileById("botania") != null && list.getModFileById("embers") != null;
        } else if ("net.anvilcraft.core.mixin.MixinMoLangExtensionsKt".equals(mixinClassName)
                   || "net.anvilcraft.core.mixin.MixinCobblemonStructures".equals(
                       mixinClassName
                   )) {
            return list.getModFileById("cobblemon") != null;
        } else if ("net.anvilcraft.core.mixin.MixinMagicData".equals(mixinClassName)
                   || "net.anvilcraft.core.mixin.MixinMagicManager".equals(mixinClassName)) {
            return list.getModFileById("botania") != null
         && list.getModFileById("irons_spellbooks") != null;
        } else if ("net.anvilcraft.core.mixin.MixinItemNameIngredient".equals(mixinClassName)) {
            return list.getModFileById("mantle") != null;
        } else if ("net.anvilcraft.core.mixin.MixinActuallyVillages".equals(mixinClassName)) {
            return list.getModFileById("actuallyadditions") != null;
        } else if ("net.anvilcraft.core.mixin.MixinComponentWorkshop".equals(mixinClassName)) {
            return list.getModFileById("railcraft") != null;
        } else if ("net.anvilcraft.core.mixin.MixinVillages".equals(mixinClassName)) {
            return list.getModFileById("immersiveengineering") != null;
        } else if ("net.anvilcraft.core.mixin.MixinJsonEye".equals(mixinClassName)) {
            return list.getModFileById("endrem") != null;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(
        String     targetClassName,
        ClassNode  targetClass,
        String     mixinClassName,
        IMixinInfo mixinInfo
    ) {}

    @Override
    public void postApply(
        String     targetClassName,
        ClassNode  targetClass,
        String     mixinClassName,
        IMixinInfo mixinInfo
    ) {}
}
