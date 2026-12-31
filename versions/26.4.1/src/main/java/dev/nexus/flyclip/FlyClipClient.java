package dev.nexus.flyclip;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class FlyClipClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY =
        KeyMapping.Category.register(Identifier.fromNamespaceAndPath("flyclip", "main"));
    private static KeyMapping toggleKey;
    private static KeyMapping clickTeleportKey;
    private static boolean enabled;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.flyclip.toggle", 293, CATEGORY
        ));
        clickTeleportKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.flyclip.click_teleport", 295, CATEGORY
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) enabled = !enabled;
            while (clickTeleportKey.consumeClick()) clickTeleport(client);
            Player player = client.player;
            if (player == null || !enabled) return;
            // Uses ordinary server-visible sprinting; no noclip or fake flight.
            player.setSprinting(true);
            // Re-jump on each grounded tick while Space is held.
            if (client.options.keyJump.isDown() && player.onGround()) {
                player.jumpFromGround();
            }
        });
    }

    private static void clickTeleport(Minecraft client) {
        if (client.player == null || client.level == null) return;
        if (client.hitResult == null || client.hitResult.getType() != HitResult.Type.BLOCK) return;
        BlockPos target = ((BlockHitResult) client.hitResult).getBlockPos().above();
        // Requires the permission-checked server companion command.
        client.player.connection.sendCommand(
            "flycliptp " + target.getX() + " " + target.getY() + " " + target.getZ()
        );
    }
}
