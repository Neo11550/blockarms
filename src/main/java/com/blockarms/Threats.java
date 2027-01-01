package com.blockarms;

import java.util.Comparator;
import java.util.List;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;

/** Only the server knows who a mob is targeting, so it tells helmet wearers. */
public final class Threats {
	public static void initialize() {
		PayloadTypeRegistry.clientboundPlay().register(ThreatPayload.TYPE, ThreatPayload.CODEC);

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 5 != 0) {
				return;
			}

			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				if (!com.blockarms.gear.Gear.has(player.getItemBySlot(EquipmentSlot.HEAD), ModItems.SCRAMBLE_HELMET)
						|| !ServerPlayNetworking.canSend(player, ThreatPayload.TYPE)) {
					continue;
				}

				ServerLevel level = (ServerLevel) player.level();
				List<Integer> ids = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(48.0),
								mob -> mob.isAlive() && mob.getTarget() == player && !mob.hasEffect(ModEffects.KNOCKED_OUT))
						.stream()
						.sorted(Comparator.comparingDouble((Mob mob) -> mob.distanceToSqr(player)))
						.limit(6)
						.map(Mob::getId)
						.toList();
				ServerPlayNetworking.send(player, new ThreatPayload(ids));
			}
		});
	}

	private Threats() {
	}
}
