package com.blockarms.play;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.blockarms.ModEffects;
import com.blockarms.ModItems;
import com.blockarms.ModSounds;
import com.blockarms.mob.ModMobs;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;

/** Five waves of enemies, one player, and a pile of loot for surviving them all. */
public final class Mission {
	private static final int BREAK_TICKS = 100;
	private static final double LEASH = 80.0;
	private static final Map<UUID, Mission> ACTIVE = new HashMap<>();

	private final ServerLevel level;
	private final Vec3 home;
	private final ServerBossEvent bar = new ServerBossEvent(UUID.randomUUID(), Component.empty(),
			BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);
	private final List<UUID> enemies = new ArrayList<>();
	private int wave;
	private int waveSize;
	private int wait = 60;

	private Mission(ServerPlayer player) {
		this.level = (ServerLevel) player.level();
		this.home = player.position();
		this.bar.setName(Component.translatable("mission.blockarms.ready"));
		this.bar.addPlayer(player);
	}

	/** Starts a mission for this player. False if one cannot start. */
	public static boolean start(ServerPlayer player) {
		ServerLevel level = (ServerLevel) player.level();

		if (level.getDifficulty() == Difficulty.PEACEFUL) {
			player.sendSystemMessage(Component.translatable("mission.blockarms.peaceful"));
			return false;
		}

		if (ACTIVE.containsKey(player.getUUID())) {
			player.sendOverlayMessage(Component.translatable("mission.blockarms.already"));
			return false;
		}

		ACTIVE.put(player.getUUID(), new Mission(player));
		player.sendSystemMessage(Component.translatable(player.isCreative() ? "mission.blockarms.start_creative" : "mission.blockarms.start"));
		level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.RADIO_IN, SoundSource.PLAYERS, 1.0F, 0.8F);
		return true;
	}

	private static List<EntityType<? extends Mob>> roster(int wave) {
		return switch (wave) {
			case 1 -> List.of(ModMobs.THUG, ModMobs.THUG);
			case 2 -> List.of(ModMobs.THUG, ModMobs.THUG, ModMobs.RAIDER);
			case 3 -> List.of(ModMobs.RAIDER, ModMobs.RAIDER, ModMobs.MERCENARY);
			case 4 -> List.of(ModMobs.RAIDER, ModMobs.MERCENARY, ModMobs.MERCENARY);
			default -> List.of(ModMobs.MERCENARY, ModMobs.JUGGERNAUT);
		};
	}

	private void spawnWave(ServerPlayer player) {
		this.wave++;
		this.enemies.clear();

		for (EntityType<? extends Mob> type : roster(this.wave)) {
			Vec3 at = null;

			for (int attempt = 0; attempt < 24 && at == null; attempt++) {
				double angle = this.level.getRandom().nextDouble() * Math.PI * 2;
				// Come in closer if there is no room further out, as in a tunnel.
				double distance = attempt < 16 ? 12 + this.level.getRandom().nextDouble() * 6 : 3 + this.level.getRandom().nextDouble() * 4;
				at = Spots.standing(this.level, player.getX() + Math.cos(angle) * distance, player.getY(),
						player.getZ() + Math.sin(angle) * distance, spot -> type.getDimensions().makeBoundingBox(spot));
			}

			Mob mob = type.spawn(this.level, BlockPos.containing(at == null ? player.position() : at), EntitySpawnReason.EVENT);

			if (mob != null) {
				mob.setTarget(player);
				this.enemies.add(mob.getUUID());
			}
		}

		this.waveSize = Math.max(1, this.enemies.size());
		this.level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.RADIO_IN, SoundSource.PLAYERS, 1.0F, 1.2F);
	}

	private int standing(ServerPlayer player) {
		int count = 0;

		for (UUID id : this.enemies) {
			Entity entity = this.level.getEntity(id);

			if (entity instanceof Mob mob && mob.isAlive() && !mob.hasEffect(ModEffects.KNOCKED_OUT)) {
				count++;

				if (mob.getTarget() == null) {
					mob.setTarget(player);
				}
			}
		}

		return count;
	}

	/** Removes whatever is left, including anyone only knocked out. */
	private void clearOut() {
		for (UUID id : this.enemies) {
			if (this.level.getEntity(id) instanceof LivingEntity living && living.isAlive()) {
				living.discard();
			}
		}
	}

	private void end() {
		clearOut();
		this.bar.removeAllPlayers();
	}

	private void reward(ServerPlayer player) {
		for (ItemStack loot : new ItemStack[] {new ItemStack(Items.EMERALD, 24), new ItemStack(Items.DIAMOND, 6),
				new ItemStack(ModItems.RIFLE_ROUNDS, 64), new ItemStack(ModItems.MEDKIT, 2)}) {
			if (!player.getInventory().add(loot) && !loot.isEmpty()) {
				player.spawnAtLocation(this.level, loot);
			}
		}

		Goals.award(player, "mission");
	}

	/** Returns false once the mission is over. */
	private boolean tick(ServerPlayer player) {
		if (player == null || !player.isAlive() || player.level() != this.level || player.position().distanceTo(this.home) > LEASH
				|| this.level.getDifficulty() == Difficulty.PEACEFUL) {
			if (player != null) {
				player.sendSystemMessage(Component.translatable("mission.blockarms.failed"));
			}

			return false;
		}

		// A player who died and came back is a new object, so the bar is re-added.
		this.bar.addPlayer(player);

		if (this.wait > 0) {
			this.wait -= 10;

			if (this.wait <= 0) {
				spawnWave(player);
			}

			return true;
		}

		int left = standing(player);
		this.bar.setName(Component.translatable("mission.blockarms.wave", this.wave, 5, left));
		this.bar.setProgress(Math.min(1.0F, (float) left / this.waveSize));

		if (left > 0) {
			return true;
		}

		clearOut();

		if (this.wave >= 3) {
			Goals.award(player, "wave3");
		}

		if (this.wave >= 5) {
			reward(player);
			player.sendSystemMessage(Component.translatable("mission.blockarms.won"));
			return false;
		}

		this.wait = BREAK_TICKS;
		this.bar.setName(Component.translatable("mission.blockarms.cleared", this.wave));
		return true;
	}

	private static void tickAll(MinecraftServer server) {
		if (server.getTickCount() % 10 != 0) {
			return;
		}

		ACTIVE.entrySet().removeIf(entry -> {
			Mission mission = entry.getValue();

			if (mission.tick(server.getPlayerList().getPlayer(entry.getKey()))) {
				return false;
			}

			mission.end();
			return true;
		});
	}

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(Mission::tickAll);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			ACTIVE.values().forEach(Mission::end);
			ACTIVE.clear();
		});
	}
}
