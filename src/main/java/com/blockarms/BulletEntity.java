package com.blockarms;

import com.blockarms.mob.BodyguardMob;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A flying bullet: no gravity, damages what it touches, vanishes on any hit or at max range. */
public class BulletEntity extends ThrowableItemProjectile {
	/** Blocks per tick (78 blocks a second), slow enough to see. */
	public static final float SPEED = 3.9F;

	private float damage;
	private float penetration;
	private int lifetime = 60;
	private Vec3 from = Vec3.ZERO;
	private Vec3 motion = Vec3.ZERO;

	public BulletEntity(EntityType<? extends ThrowableItemProjectile> type, Level level) {
		super(type, level);
	}

	public BulletEntity(Level level, LivingEntity owner, float damage, float penetration, double range) {
		super(ModEntities.BULLET, owner, level, new ItemStack(ModItems.BULLET));
		this.damage = damage;
		this.penetration = penetration;
		this.lifetime = (int) Math.ceil(range / SPEED);
	}

	/** A shot from something that is not alive, such as a turret. */
	public BulletEntity(Level level, Entity owner, Vec3 at, float damage, float penetration, double range) {
		super(ModEntities.BULLET, at.x, at.y, at.z, level, new ItemStack(ModItems.BULLET));
		setOwner(owner);
		this.damage = damage;
		this.penetration = penetration;
		this.lifetime = (int) Math.ceil(range / SPEED);
	}

	@Override
	protected Item getDefaultItem() {
		return ModItems.BULLET;
	}

	@Override
	protected double getDefaultGravity() {
		return 0.0;
	}

	@Override
	public void tick() {
		// Remember the flight path so a hit can be placed on the body.
		this.from = position();
		this.motion = getDeltaMovement();
		super.tick();

		if (level().isClientSide()) {
			// Short tracer behind the bullet.
			Vec3 step = getDeltaMovement();

			if (this.tickCount > 1) {
				level().addParticle(ParticleTypes.CRIT, getX() - step.x * 0.5, getY() - step.y * 0.5, getZ() - step.z * 0.5, 0, 0, 0);
			}
		} else if (this.tickCount >= this.lifetime) {
			discard();
		}
	}

	/** Bullets pass by the shooter's own side. */
	@Override
	protected boolean canHitEntity(Entity target) {
		return super.canHitEntity(target) && !BodyguardMob.friendly(getOwner(), target);
	}

	@Override
	protected void onHitEntity(EntityHitResult hit) {
		if (level() instanceof ServerLevel level) {
			Combat.hit(level, this, getOwner(), hit.getEntity(), this.from, this.motion, this.damage, this.penetration);
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult hit) {
		super.onHitBlock(hit);

		if (level() instanceof ServerLevel level) {
			Vec3 at = hit.getLocation();
			level.sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, 3, 0.03, 0.03, 0.03, 0.01);
		}
	}

	@Override
	protected void onHit(HitResult hit) {
		super.onHit(hit);

		if (!level().isClientSide()) {
			discard();
		}
	}
}
