package com.blockarms;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** Tells everyone who can see a shooter what its gun is doing. */
public final class GunEvents {
	public static void broadcast(Entity shooter, int kind, int value) {
		GunEventPayload payload = new GunEventPayload(kind, shooter.getId(), value);

		if (shooter instanceof ServerPlayer player) {
			send(player, payload);
		}

		for (ServerPlayer other : PlayerLookup.tracking(shooter)) {
			if (other != shooter) {
				send(other, payload);
			}
		}
	}

	public static void send(ServerPlayer player, GunEventPayload payload) {
		if (ServerPlayNetworking.canSend(player, GunEventPayload.TYPE)) {
			ServerPlayNetworking.send(player, payload);
		}
	}

	private GunEvents() {
	}
}
