package com.blockarms;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Server side of the controls. The server decides fire rate and ammo. */
public final class GunControls {
	private static final Set<UUID> HELD = new HashSet<>();

	public static void initialize() {
		PayloadTypeRegistry.serverboundPlay().register(TriggerPayload.TYPE, TriggerPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(ReloadPayload.TYPE, ReloadPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(TriggerPayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();

			if (!payload.held()) {
				HELD.remove(player.getUUID());
				return;
			}

			HELD.add(player.getUUID());
			fire(player, false);
		});

		ServerPlayNetworking.registerGlobalReceiver(ReloadPayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			ItemStack stack = player.getMainHandItem();

			if (stack.getItem() instanceof GunItem gun && player.isAlive() && !player.isSpectator()) {
				gun.reload(player, stack);
			}
		});

		ServerTickEvents.END_SERVER_TICK.register(server -> HELD.removeIf(uuid -> {
			ServerPlayer player = server.getPlayerList().getPlayer(uuid);

			if (player == null || !player.isAlive()) {
				return true;
			}

			fire(player, true);
			return false;
		}));
	}

	private static void fire(ServerPlayer player, boolean holding) {
		ItemStack stack = player.getMainHandItem();

		if (stack.getItem() instanceof GunItem gun && !player.isSpectator()) {
			gun.pullTrigger(player, stack, holding);
		}
	}

	private GunControls() {
	}
}
