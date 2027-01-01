package dev.perfboost.mixin;

import com.mojang.blaze3d.platform.FramerateLimitTracker;
import dev.perfboost.Config;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FramerateLimitTracker.class)
public class FramerateMixin {
    @Inject(method = "getFramerateLimit", at = @At("RETURN"), cancellable = true)
    private void perfboost$capGui(CallbackInfoReturnable<Integer> cir) {
        if (Config.GUI_FPS > 0 && Minecraft.getInstance().screen != null) {
            cir.setReturnValue(Math.min(cir.getReturnValue(), Config.GUI_FPS));
        }
    }
}
