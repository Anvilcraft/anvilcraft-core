package net.anvilcraft.core.mixin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.teamremastered.endrem.item.JsonEye;

import net.anvilcraft.anvillib.event.Bus;
import net.anvilcraft.core.eyes.GatherEyesEvent;
import net.minecraft.resources.ResourceLocation;

@Mixin(JsonEye.class)
public class MixinJsonEye {

    @Shadow
    private static ArrayList<JsonEye> EYES_TO_REGISTER;
    @Final
    @Shadow
    private static JsonEye[] END_REMASTERED_EYES;
    @Unique
    private static GatherEyesEvent event;
    
    @Inject(method = "create", at = @At("HEAD"), cancellable = true)
    private static void onCreate(CallbackInfo ci) {
        event = new GatherEyesEvent(Arrays.asList(END_REMASTERED_EYES));
        Bus.MAIN.fire(event);
        if (event.replace) {
            EYES_TO_REGISTER.clear();
            EYES_TO_REGISTER.addAll(event.eyes);
            ci.cancel();
        }
    }

    @Inject(method = "create", at = @At("TAIL"))
    private static void onCreateTail(CallbackInfo ci) {
        Set<ResourceLocation> existingIds = new HashSet<>();
        EYES_TO_REGISTER.stream().map(JsonEye::getID).forEach(existingIds::add);
        event.eyes.stream().filter(e -> !existingIds.contains(e.getID())).forEach(EYES_TO_REGISTER::add);
    }

}
