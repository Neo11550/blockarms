package com.blockarms.play;

import com.blockarms.BlockArms;
import com.blockarms.GunItem;
import com.blockarms.mob.ModMobs;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** The ArmedBlocks page in the advancements screen. Each goal is handed out from code. */
public final class Goals {
	public static void award(ServerPlayer player, String goal) {
		AdvancementHolder holder = ((ServerLevel) player.level()).getServer().getAdvancements().get(BlockArms.id(goal));

		if (holder != null) {
			player.getAdvancements().award(holder, "done");
		}
	}

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 == 0) {
				for (ServerPlayer player : server.getPlayerList().getPlayers()) {
					if (player.getMainHandItem().getItem() instanceof GunItem) {
						award(player, "root");
					}
				}
			}
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (entity.getType() == ModMobs.JUGGERNAUT && source.getEntity() instanceof ServerPlayer player) {
				award(player, "juggernaut");
			}
		});
	}

	private Goals() {
	}
}
