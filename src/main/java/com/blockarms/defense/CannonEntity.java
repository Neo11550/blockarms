package com.blockarms.defense;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Right-click to fire a cannonball the way you are looking. */
public class CannonEntity extends DefenseEntity {
	public static final float PIVOT = 0.75F;
	private long readyAt;

	public CannonEntity(EntityType<? extends CannonEntity> type, Level level) {
		super(type, level);
	}

	@Override
	public float maxHealth() {
		return 80;
	}

	@Override
	protected void destroyed(ServerLevel level) {
		spawnAtLocation(level, new ItemStack(Defenses.CANNON));
	}

	@Override
	public ItemStack getPickResult() {
		return new ItemStack(Defenses.CANNON);
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
		if (hand != InteractionHand.MAIN_HAND) {
			return InteractionResult.PASS;
		}

		if (!(level() instanceof ServerLevel level)) {
			return InteractionResult.SUCCESS;
		}

		if (player.isShiftKeyDown() && player.getItemInHand(hand).isEmpty()) {
			ItemStack item = new ItemStack(Defenses.CANNON);

			if (!player.getInventory().add(item)) {
				spawnAtLocation(level, item);
			}

			discard();
			return InteractionResult.SUCCESS;
		}

		fire(level, (ServerPlayer) player);
		return InteractionResult.SUCCESS;
	}

	private void fire(ServerLevel level, ServerPlayer player) {
		if (level.getGameTime() < this.readyAt) {
			player.sendOverlayMessage(Component.translatable("message.blockarms.cannon_loading"));
			return;
		}

		if (!player.hasInfiniteMaterials()) {
			int slot = -1;

			for (int i = 0; i < player.getInventory().getContainerSize() && slot < 0; i++) {
				if (player.getInventory().getItem(i).is(Defenses.CANNONBALL)) {
					slot = i;
				}
			}

			if (slot < 0) {
				player.sendOverlayMessage(Component.translatable("message.blockarms.no_cannonball"));
				return;
			}

			player.getInventory().getItem(slot).shrink(1);
		}

		this.readyAt = level.getGameTime() + 60;
		float yaw = player.getYRot();
		float pitch = Mth.clamp(player.getXRot(), -45.0F, 15.0F);
		aim(yaw, pitch);

		Vec3 direction = Vec3.directionFromRotation(pitch, yaw);
		Vec3 muzzle = position().add(0, PIVOT, 0).add(direction.scale(1.3));
		CannonballEntity ball = new CannonballEntity(level, player, muzzle);
		ball.shoot(direction.x, direction.y, direction.z, 2.4F, 0.5F);
		level.addFreshEntity(ball);
		level.sendParticles(ParticleTypes.LARGE_SMOKE, muzzle.x, muzzle.y, muzzle.z, 18, 0.15, 0.15, 0.15, 0.03);
		level.sendParticles(ParticleTypes.FLAME, muzzle.x, muzzle.y, muzzle.z, 10, 0.1, 0.1, 0.1, 0.05);
		level.playSound(null, getX(), getY() + 1, getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1.6F, 0.7F);
	}
}
