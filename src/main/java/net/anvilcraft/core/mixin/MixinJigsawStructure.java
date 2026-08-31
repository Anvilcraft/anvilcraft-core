package net.anvilcraft.core.mixin;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasBinding;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

@Mixin(JigsawStructure.class)
public abstract class MixinJigsawStructure extends Structure {

    @Shadow
    @Final
    private Holder<StructureTemplatePool> startPool;
    @Shadow
    @Final
    private Optional<ResourceLocation> startJigsawName;
    @Shadow
    @Final
    private int maxDepth;
    @Shadow
    @Final
    private HeightProvider startHeight;
    @Shadow
    @Final
    private boolean useExpansionHack;
    @Shadow
    @Final
    private Optional<Heightmap.Types> projectStartToHeightmap;
    @Shadow
    @Final
    private int maxDistanceFromCenter;
    @Shadow
    @Final
    private List<PoolAliasBinding> poolAliases;
    @Shadow
    @Final
    private DimensionPadding dimensionPadding;
    @Shadow
    @Final
    private LiquidSettings liquidSettings;

    protected MixinJigsawStructure(StructureSettings settings) {
        super(settings);
    }

    @Overwrite
    private static DataResult<JigsawStructure> verifyRange(JigsawStructure structure) {
        return DataResult.success(structure);
    }

    @Redirect(
        method = "<clinit>",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/serialization/codecs/RecordCodecBuilder;mapCodec(Ljava/util/function/Function;)Lcom/mojang/serialization/MapCodec;",
            ordinal = 0
        )
    )
    private static MapCodec<JigsawStructure> widenRange(Function<RecordCodecBuilder.Instance<JigsawStructure>, ? extends App<RecordCodecBuilder.Mu<JigsawStructure>, JigsawStructure>> builder) {
        return anvilcraft$buildCodec();
    }

    private static MapCodec<JigsawStructure> anvilcraft$buildCodec() {
        return RecordCodecBuilder.mapCodec(
            (p_227640_) -> p_227640_.group(
                settingsCodec(p_227640_), 
                StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter((p_227656_) -> ((MixinJigsawStructure)(Object)p_227656_).startPool), 
                ResourceLocation.CODEC.optionalFieldOf("start_jigsaw_name").forGetter((p_227654_) -> ((MixinJigsawStructure)(Object)p_227654_).startJigsawName), 
                Codec.intRange(0, 20).fieldOf("size").forGetter((p_227652_) -> ((MixinJigsawStructure)(Object)p_227652_).maxDepth), 
                HeightProvider.CODEC.fieldOf("start_height").forGetter((p_227649_) -> ((MixinJigsawStructure)(Object)p_227649_).startHeight), 
                Codec.BOOL.fieldOf("use_expansion_hack").forGetter((p_227646_) -> ((MixinJigsawStructure)(Object)p_227646_).useExpansionHack), 
                Types.CODEC.optionalFieldOf("project_start_to_heightmap").forGetter((p_227644_) -> ((MixinJigsawStructure)(Object)p_227644_).projectStartToHeightmap), 
                Codec.intRange(1, Integer.MAX_VALUE).fieldOf("max_distance_from_center").forGetter((p_227642_) -> ((MixinJigsawStructure)(Object)p_227642_).maxDistanceFromCenter), 
                Codec.list(PoolAliasBinding.CODEC).optionalFieldOf("pool_aliases", List.of()).forGetter((p_307187_) -> ((MixinJigsawStructure)(Object)p_307187_).poolAliases), 
                DimensionPadding.CODEC.optionalFieldOf("dimension_padding", JigsawStructure.DEFAULT_DIMENSION_PADDING).forGetter((p_348455_) -> ((MixinJigsawStructure)(Object)p_348455_).dimensionPadding), 
                LiquidSettings.CODEC.optionalFieldOf("liquid_settings", JigsawStructure.DEFAULT_LIQUID_SETTINGS).forGetter((p_352036_) -> ((MixinJigsawStructure)(Object)p_352036_).liquidSettings))
                .apply(p_227640_, JigsawStructure::new)
            );
    }
    
}
