package dev.kumpas.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import dev.kumpas.Kumpas;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;

public class KumpasFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Kumpas.init();
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Kumpas.ID, "main"));
        KeyMapping menu = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.kumpas-client.menu", InputConstants.KEY_RSHIFT, category));
        ClientTickEvents.START_CLIENT_TICK.register(mc -> Kumpas.preTick());
        ClientTickEvents.END_CLIENT_TICK.register(mc -> Kumpas.tick(menu));
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(Kumpas.ID, "hud"), (graphics, delta) -> Kumpas.hud(graphics));
        LevelRenderEvents.BEFORE_GIZMOS.register(context -> Kumpas.world());
        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) ->
                level.isClientSide() && Kumpas.attackBlock(pos) ? InteractionResult.FAIL : InteractionResult.PASS);
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> Kumpas.stop());
    }
}
