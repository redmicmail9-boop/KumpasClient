package dev.kumpas.mixin;

import dev.kumpas.core.ModuleManager;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Balkabağı vb. ekran dokularını yarı saydam yapar. */
@Mixin(Hud.class)
public class HudMixin {
    @ModifyVariable(method = "extractTextureOverlay", at = @At("HEAD"), argsOnly = true, require = 0)
    private float kumpas$fadeOverlay(float alpha) {
        return ModuleManager.isEnabled("cleanview") ? alpha * 0.3F : alpha;
    }
}
