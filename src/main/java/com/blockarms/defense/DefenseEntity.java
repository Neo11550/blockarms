package com.blockarms.defense;

import java.util.UUID;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** A machine standing on the ground with a part that swivels: a turret or a cannon. */
public abstract class DefenseEntity extends Entity {
	private static final EntityDataAccessor<Float> AIM_YAW = SynchedEntityData.defineId(DefenseEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> AIM_PITCH = SynchedEntityData.defineId(DefenseEntity.class, EntityDataSerializers.FLOAT);

	protected @Nullable UUID owner;
	private float health = -1;

	protected DefenseEntity(EntityType<?> type, Level level) {
		super(type, level);
		this.blocksBuilding = true;
	}

	public abstract float maxHealth();

	public float health() {
		return this.health < 0 ? maxHealth() : this.health;
	}

	public float aimYaw() {
		return this.entityData.get(AIM_YAW);
	}

	public float aimPitch() {
		return this.entityData.get(AIM_PITCH);
	}

	public void aim(float yaw, float pitch) {
		this.entityData.set(AIM_YAW, yaw);
		this.entityData.set(AIM_PITCH, pitch);
	}

	public void setOwner(Player player) {
		this.owner = player.getUUID();
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(AIM_YAW, 0.0F);
		builder.define(AIM_PITCH, 0.0F);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		String saved = input.getStringOr("Owner", "");
		this.owner = saved.isEmpty() ? null : UUID.fromString(saved);
		this.health = input.getFloatOr("Health", -1);
		aim(input.getFloatOr("AimYaw", 0), input.getFloatOr("AimPitch", 0));
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		output.putString("Owner", this.owner == null ? "" : this.owner.toString());
		output.putFloat("Health", this.health);
		output.putFloat("AimYaw", aimYaw());
		output.putFloat("AimPitch", aimPitch());
	}

	@Override
	public boolean isPickable() {
		return !isRemoved();
	}

	@Override
	public boolean canBeCollidedWith(Entity other) {
		return isAlive();
	}

	@Override
	public boolean canBeHitByProjectile() {
		return isAlive();
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (isRemoved() || amount <= 0) {
			return false;
		}

		this.health = health() - amount;
		level.sendParticles(ParticleTypes.CRIT, getX(), getY() + 1, getZ(), 5, 0.2, 0.2, 0.2, 0.1);
		level.playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.25F, 1.8F);

		if (this.health <= 0) {
			level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.8, getZ(), 30, 0.3, 0.3, 0.3, 0.05);
			level.playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_GOLEM_DEATH, SoundSource.BLOCKS, 1.0F, 1.2F);
			destroyed(level);
			discard();
		}

		return true;
	}

	/** What is left behind when it breaks. */
	protected abstract void destroyed(ServerLevel level);
}
