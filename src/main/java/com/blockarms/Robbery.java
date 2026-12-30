package com.blockarms;

import java.util.Comparator;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** Point a gun at a villager and they hand over their valuables, then stay broke for a while. */
public final class Robbery {
	private static final double RANGE = 10.0;
	/** Five minutes before a villager has anything worth taking again. */
	private static final long BROKE_TICKS = 6000;

	/** The game time until which a villager is broke. Sent to players so they see it. */
	public static final AttachmentType<Long> BROKE_UNTIL = AttachmentRegistry.create(
			BlockArms.id("broke_until"),
			builder -> builder.persistent(Codec.LONG).syncWith(ByteBufCodecs.VAR_LONG, AttachmentSyncPredicate.all()));

	public static boolean isBroke(Villager villager) {
		return villager.getAttachedOrElse(BROKE_UNTIL, 0L) > villager.level().getGameTime();
	}

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 4 == 0) {
				server.getPlayerList().getPlayers().forEach(Robbery::holdUp);
			}
		});
	}

	/** Robs whichever villager the player's gun is pointing at. */
	private static void holdUp(ServerPlayer player) {
		if (player.isSpectator() || !player.isAlive() || !(player.getMainHandItem().getItem() instanceof GunItem)
				|| player.hasEffect(ModEffects.KNOCKED_OUT)) {
			return;
		}

		ServerLevel level = (ServerLevel) player.level();
		Vec3 eye = player.getEyePosition();
		Vec3 end = eye.add(player.getLookAngle().scale(RANGE));

		level.getEntitiesOfClass(Villager.class, player.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1.0),
						villager -> villager.isAlive() && villager.getBoundingBox().inflate(0.1).clip(eye, end).isPresent())
				.stream()
				.min(Comparator.comparingDouble(player::distanceToSqr))
				.filter(villager -> !villager.isBaby() && !isBroke(villager) && player.hasLineOfSight(villager))
				.ifPresent(villager -> rob(level, player, villager));
	}

	private static void rob(ServerLevel level, ServerPlayer player, Villager villager) {
		villager.setAttached(BROKE_UNTIL, level.getGameTime() + BROKE_TICKS);
		villager.setUnhappyCounter(60);
		com.blockarms.play.Goals.award(player, "rob");
		villager.spawnAtLocation(level, new ItemStack(Items.EMERALD, 2 + level.getRandom().nextInt(4)));
		villager.spawnAtLocation(level, new ItemStack(Items.DIAMOND, 1 + level.getRandom().nextInt(2)));
		level.playSound(null, villager.getX(), villager.getY(), villager.getZ(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 1.0F, 1.2F);
		level.sendParticles(ParticleTypes.ANGRY_VILLAGER, villager.getX(), villager.getY() + 2.0, villager.getZ(), 4, 0.3, 0.2, 0.3, 0.0);
		player.sendOverlayMessage(Component.translatable("message.blockarms.robbed"));
	}

	private Robbery() {
	}
}
