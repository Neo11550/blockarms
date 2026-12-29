package com.blockarms;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Server side of the controls. The server decides fire rate and ammo. */
public final class GunControls {
	private static final Set<UUID> HELD = new HashSet<>();
	private static final Map<UUID, Reload> RELOADS = new HashMap<>();

	private record Reload(ItemStack stack, long finish) {
	}

	static boolean isReloading(ServerPlayer player) {
		return RELOADS.containsKey(player.getUUID());
	}

	static void beginReload(ServerPlayer player, ItemStack stack, int ticks) {
		RELOADS.put(player.getUUID(), new Reload(stack, player.level().getGameTime() + ticks));
	}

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
				gun.startReload(player, stack);
			}
		});

		PayloadTypeRegistry.clientboundPlay().register(GunEventPayload.TYPE, GunEventPayload.CODEC);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			HELD.clear();
			RELOADS.clear();
		});

		// Finish reloads, or drop them if the gun is put away.
		ServerTickEvents.END_SERVER_TICK.register(server -> RELOADS.entrySet().removeIf(entry -> {
			ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
			Reload reload = entry.getValue();

			if (player == null) {
				return true;
			}

			if (!player.isAlive() || player.hasEffect(ModEffects.KNOCKED_OUT) || player.getMainHandItem() != reload.stack()) {
				GunEvents.broadcast(player, GunEventPayload.RELOAD_CANCEL, 0);
				return true;
			}

			if (player.level().getGameTime() < reload.finish()) {
				return false;
			}

			((GunItem) reload.stack().getItem()).finishReload(player, reload.stack());
			return true;
		}));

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
