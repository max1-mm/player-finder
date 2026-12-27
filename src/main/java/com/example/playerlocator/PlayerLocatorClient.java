package com.example.playerlocator;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public class PlayerLocatorClient implements ClientModInitializer {
    private KeyMapping showKey;

    @Override
    public void onInitializeClient() {
        showKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.playerlocator.show",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_K,
                KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (showKey.consumeClick()) {
                showPlayers(client);
            }
        });
    }

    // Everything here is printed only on your own screen; nothing is sent to the server.
    private void showPlayers(Minecraft client) {
        if (client.player == null || client.level == null || client.getConnection() == null) return;

        String dimension = client.level.dimension().identifier().toString();
        client.player.sendSystemMessage(Component.literal("--- Players ---").withStyle(ChatFormatting.GOLD));

        int others = 0;
        for (PlayerInfo info : client.getConnection().getOnlinePlayers()) {
            var id = info.getProfile().id();
            if (id.equals(client.player.getUUID())) continue;
            others++;

            String name = info.getProfile().name();
            Player target = client.level.getPlayerByUUID(id);

            if (target != null) {
                BlockPos pos = target.blockPosition();
                int distance = Math.round(client.player.distanceTo(target));
                client.player.sendSystemMessage(Component.literal(String.format(
                        "%s: %d, %d, %d in %s (%d blocks)",
                        name, pos.getX(), pos.getY(), pos.getZ(), dimension, distance))
                        .withStyle(ChatFormatting.GREEN));
            } else {
                client.player.sendSystemMessage(Component.literal(
                        name + ": out of range (position and dimension unknown)")
                        .withStyle(ChatFormatting.GRAY));
            }
        }

        if (others == 0) {
            client.player.sendSystemMessage(Component.literal("No other players online."));
        }
    }
}
