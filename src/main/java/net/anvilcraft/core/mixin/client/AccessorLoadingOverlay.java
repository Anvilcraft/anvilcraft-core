package net.anvilcraft.core.mixin.client;

import java.util.Optional;
import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.server.packs.resources.ReloadInstance;

@Mixin(LoadingOverlay.class)
public interface AccessorLoadingOverlay {
    @Accessor("fadeOutStart")
    public long getFadeOutStart();

    @Accessor("fadeOutStart")
    public void setFadeOutStart(long alec);

    @Accessor("currentProgress")
    public float getCurrentProgress();

    @Accessor("currentProgress")
    public void setCurrentProgress(float alec);

    @Accessor("reload")
    public ReloadInstance getReload();

    @Accessor("minecraft")
    public Minecraft getMinecraft();

    @Accessor("onFinish")
    public Consumer<Optional<Throwable>> getOnFinish();
}
