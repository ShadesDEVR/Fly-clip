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
import net.minecraft.world.phys.Vec3;

public final class FlyClipClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY =
        KeyMapping.Category.register(Identifier.fromNamespaceAndPath("flyclip", "main"));
    private static KeyMapping toggleKey;
    private static KeyMapping clickTeleportKey;
    private static boolean enabled;
    private static boolean clickTeleportEnabled;
    private static boolean previousNoPhysics;
    private static boolean previousMayFly;
    private static boolean previousFlying;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.flyclip.toggle", 293, CATEGORY
        ));
        clickTeleportKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.flyclip.click_teleport", 295, CATEGORY
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) toggle(client);
            while (clickTeleportKey.consumeClick()) clickTeleport(client);
            Player player = client.player;
            if (player == null) {
                enabled = false;
                return;
            }
            if (enabled) applyMovement(client, player);
        });
    }

    private static void toggle(Minecraft client) {
        Player player = client.player;
        if (player == null) return;
        enabled = !enabled;
        if (enabled) {
            previousNoPhysics = player.noPhysics;
            previousMayFly = player.getAbilities().mayfly;
            previousFlying = player.getAbilities().flying;
            player.noPhysics = true;
            player.getAbilities().mayfly = true;
            player.getAbilities().flying = true;
            player.setOnGround(false);
            player.setDeltaMovement(Vec3.ZERO);
        } else {
            restore(player);
        }
    }

    private static void restore(Player player) {
        player.noPhysics = previousNoPhysics;
        player.getAbilities().mayfly = previousMayFly;
        player.getAbilities().flying = previousFlying;
        player.setDeltaMovement(Vec3.ZERO);
        if (!previousMayFly) player.getAbilities().flying = false;
        enabled = false;
    }

    private static void clickTeleport(Minecraft client) {
        if (client.player == null || client.level == null) return;
        if (client.hitResult == null || client.hitResult.getType() != HitResult.Type.BLOCK) return;
        BlockPos target = ((BlockHitResult) client.hitResult).getBlockPos().above();
        // The server companion registers this permission-checked command.
        client.player.connection.sendCommand(
            "flycliptp " + target.getX() + " " + target.getY() + " " + target.getZ()
        );
    }

    private static void applyMovement(Minecraft client, Player player) {
        double speed = client.options.keySprint.isDown() ? 1.35 : 0.55;
        double vertical = 0.0;
        if (client.options.keyJump.isDown()) vertical += speed;
        if (client.options.keyShift.isDown()) vertical -= speed;
        double forwardInput = 0.0;
        double sideInput = 0.0;
        if (client.options.keyUp.isDown()) forwardInput += 1.0;
        if (client.options.keyDown.isDown()) forwardInput -= 1.0;
        if (client.options.keyRight.isDown()) sideInput += 1.0;
        if (client.options.keyLeft.isDown()) sideInput -= 1.0;
        double yaw = Math.toRadians(player.getYRot());
        Vec3 forward = new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));
        Vec3 right = new Vec3(Math.cos(yaw), 0.0, Math.sin(yaw));
        Vec3 horizontal = forward.scale(forwardInput).add(right.scale(sideInput));
        if (horizontal.lengthSqr() > 1.0) horizontal = horizontal.normalize();
        player.setDeltaMovement(horizontal.scale(speed).add(0.0, vertical, 0.0));
        player.fallDistance = 0.0F;
        player.setOnGround(false);
        player.noPhysics = true;
        player.getAbilities().mayfly = true;
        player.getAbilities().flying = true;
    }
}
