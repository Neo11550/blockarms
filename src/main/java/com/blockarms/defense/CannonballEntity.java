package com.blockarms.defense;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A heavy ball that drops as it flies. It hurts only what it hits, and knocks out a handful of blocks. */
public class CannonballEntity extends ThrowableItemProjectile {
	public static final float DAMAGE = 40.0F;
	public static final int BLOCKS = 5;

	public CannonballEntity(EntityType<? extends ThrowableItemProjectile> type, Level level) {
		super(type, level);
	}

	public CannonballEntity(Level level, ServerPlayer shooter, Vec3 at) {
		super(Defenses.CANNONBALL_ENTITY, at.x, at.y, at.z, level, new ItemStack(Defenses.CANNONBALL));
		setOwner(shooter);
	}

	@Override
	protected Item getDefaultItem() {
		return Defenses.CANNONBALL;
	}

	@Override
	protected double getDefaultGravity() {
		return 0.05;
	}

	@Override
	protected void onHitEntity(EntityHitResult hit) {
		if (level() instanceof ServerLevel level) {
			hit.getEntity().hurtServer(level, damageSources().thrown(this, getOwner()), DAMAGE);
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult hit) {
		super.onHitBlock(hit);

		if (!(level() instanceof ServerLevel level) || !(getOwner() instanceof ServerPlayer player) || !player.mayBuild()) {
			return;
		}

		// The block that was hit, the ones around it on that face, then the one behind.
		BlockPos centre = hit.getBlockPos();
		Direction face = hit.getDirection();
		Direction across = face.getAxis() == Direction.Axis.Y ? Direction.EAST : face.getClockWise();
		Direction along = face.getAxis() == Direction.Axis.Y ? Direction.NORTH : Direction.UP;
		List<BlockPos> spots = List.of(centre, centre.relative(across), centre.relative(across.getOpposite()),
				centre.relative(along), centre.relative(along.getOpposite()), centre.relative(face.getOpposite()));
		int broken = 0;

		for (BlockPos pos : spots) {
			BlockState state = level.getBlockState(pos);
			float hardness = state.getDestroySpeed(level, pos);

			// Bedrock cannot break, and obsidian and the like are too tough.
			if (broken < BLOCKS && !state.isAir() && hardness >= 0 && hardness <= 5 && level.mayInteract(player, pos)
					&& level.destroyBlock(pos, true, player)) {
				broken++;
			}
		}
	}

	@Override
	protected void onHit(HitResult hit) {
		super.onHit(hit);

		if (level() instanceof ServerLevel level) {
			level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 1, 0, 0, 0, 0);
			level.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 0.7F, 1.4F);
			discard();
		}
	}
}
