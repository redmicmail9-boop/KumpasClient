package dev.kumpas.mixin;

import dev.kumpas.core.ModuleManager;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Su ve ateş kaplamasını gizler. */
@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectMixin {
    @Inject(method = {"submitWater", "submitFire"}, at = @At("HEAD"), cancellable = true, require = 0)
    private static void kumpas$hide(CallbackInfo ci) {
        if (ModuleManager.isEnabled("cleanview")) ci.cancel();
    }
}
