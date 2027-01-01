package com.blockarms.explosive;

import java.util.UUID;

import com.blockarms.ModEffects;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** A thrown grenade or flashbang: it arcs, bounces, rolls to a stop and goes off when its fuse runs out. */
public class GrenadeEntity extends Entity implements ItemSupplier {
	public static final int FRAG_FUSE = 60;
	public static final int FLASH_FUSE = 30;
	public static final double FRAG_RADIUS = 6.0;
	public static final float FRAG_DAMAGE = 26.0F;
	public static final double FLASH_RADIUS = 12.0;

	private int fuse;
	private @Nullable UUID owner;

	public GrenadeEntity(EntityType<? extends GrenadeEntity> type, Level level) {
		super(type, level);
		this.fuse = flash() ? FLASH_FUSE : FRAG_FUSE;
	}

	private boolean flash() {
		return getType() == Explosives.FLASHBANG_ENTITY;
	}

	void throwFrom(LivingEntity thrower) {
		this.owner = thrower.getUUID();
		Vec3 look = thrower.getLookAngle();
		setPos(thrower.getX(), thrower.getEyeY() - 0.2, thrower.getZ());
		setDeltaMovement(look.scale(0.9).add(0, 0.12, 0));
	}

	@Override
	public ItemStack getItem() {
		return new ItemStack(flash() ? Explosives.FLASHBANG : Explosives.FRAG_GRENADE);
	}

	@Override
	protected double getDefaultGravity() {
		return 0.045;
	}

	@Override
	public void tick() {
		super.tick();
		applyGravity();
		Vec3 wanted = getDeltaMovement();
		Vec3 from = position();
		move(MoverType.SELF, wanted);
		Vec3 went = position().subtract(from);

		// Whichever direction got blocked is turned around, losing most of its speed.
		boolean hitX = Math.abs(went.x - wanted.x) > 1.0E-5;
		boolean hitY = Math.abs(went.y - wanted.y) > 1.0E-5;
		boolean hitZ = Math.abs(went.z - wanted.z) > 1.0E-5;
		double grip = hitY ? 0.7 : 0.99;
		double y = hitY ? (Math.abs(wanted.y) > 0.15 ? -wanted.y * 0.35 : 0) : wanted.y * 0.99;
		setDeltaMovement(hitX ? -wanted.x * 0.4 : wanted.x * grip, y, hitZ ? -wanted.z * 0.4 : wanted.z * grip);

		if (level() instanceof ServerLevel level) {
			if ((hitX || hitY || hitZ) && wanted.lengthSqr() > 0.04) {
				level.playSound(null, getX(), getY(), getZ(), SoundEvents.ITEM_BREAK.value(), SoundSource.BLOCKS, 0.25F, 1.9F);
			}

			if (this.tickCount % 4 == 0) {
				level.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 0.2, getZ(), 1, 0, 0, 0, 0);
			}

			if (--this.fuse <= 0) {
				goOff(level);
			}
		}
	}

	private void goOff(ServerLevel level) {
		Entity thrower = this.owner == null ? null : level.getEntity(this.owner);
		Vec3 at = position().add(0, 0.25, 0);
		discard();

		if (flash()) {
			dazzle(level, at);
		} else {
			Blast.explode(level, this, thrower == null ? this : thrower, at, FRAG_RADIUS, FRAG_DAMAGE);
		}
	}

	/** Blinds players and stops mobs in their tracks. Walls protect, and so does looking away. */
	private void dazzle(ServerLevel level, Vec3 at) {
		level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 60, 0.1, 0.1, 0.1, 0.5);
		level.sendParticles(ParticleTypes.FIREWORK, at.x, at.y, at.z, 40, 0.2, 0.2, 0.2, 0.3);
		level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 2.0F, 1.8F);

		for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(FLASH_RADIUS), Entity::isAlive)) {
			if (living.position().distanceTo(at) > FLASH_RADIUS || !Blast.sees(level, this, at, living)) {
				continue;
			}

			boolean facing = living.getLookAngle().dot(at.subtract(living.getEyePosition()).normalize()) > 0.3;
			// A mob is dazed for longer than a player is blinded.
			int ticks = living instanceof ServerPlayer ? (facing ? 90 : 35) : 120;
			living.addEffect(new MobEffectInstance(ModEffects.FLASHED, ticks, 0, false, false, true));
		}
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		return false;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		this.fuse = input.getIntOr("Fuse", this.fuse);
		String saved = input.getStringOr("Owner", "");
		this.owner = saved.isEmpty() ? null : UUID.fromString(saved);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		output.putInt("Fuse", this.fuse);
		output.putString("Owner", this.owner == null ? "" : this.owner.toString());
	}
}
