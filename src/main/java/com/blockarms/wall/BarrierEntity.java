package com.blockarms.wall;

import com.blockarms.BlockArms;
import com.blockarms.ModItems;
import com.blockarms.ModSounds;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A steel ballistic barrier: solid to walk into, stops bullets and arrows,
 * and can be broken down by hand or with explosives.
 */
public class BarrierEntity extends Entity {
	public static final float WIDTH = 3.0F;
	public static final float HEIGHT = 2.5F;
	public static final float THICKNESS = 0.375F;
	public static final float MAX_HEALTH = 120.0F;

	/** True when the wall runs east to west. */
	private static final EntityDataAccessor<Boolean> ALONG_X = SynchedEntityData.defineId(BarrierEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Float> HEALTH = SynchedEntityData.defineId(BarrierEntity.class, EntityDataSerializers.FLOAT);

	public BarrierEntity(EntityType<? extends BarrierEntity> type, Level level) {
		super(type, level);
		this.blocksBuilding = true;
	}

	public void place(double x, double y, double z, boolean alongX) {
		this.entityData.set(ALONG_X, alongX);
		setPos(x, y, z);
	}

	public boolean alongX() {
		return this.entityData.get(ALONG_X);
	}

	public float health() {
		return this.entityData.get(HEALTH);
	}

	/** The space a wall would fill if it stood at this spot. */
	public static AABB boxAt(Vec3 at, boolean alongX) {
		double x = (alongX ? WIDTH : THICKNESS) / 2;
		double z = (alongX ? THICKNESS : WIDTH) / 2;
		return new AABB(at.x - x, at.y, at.z - z, at.x + x, at.y + HEIGHT, at.z + z);
	}

	@Override
	protected AABB makeBoundingBox(Vec3 position) {
		// Called from the parent constructor, before the data exists.
		return boxAt(position, this.entityData == null || this.entityData.get(ALONG_X));
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
		super.onSyncedDataUpdated(accessor);

		if (ALONG_X.equals(accessor)) {
			setBoundingBox(makeBoundingBox(position()));
		}
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(ALONG_X, true);
		builder.define(HEALTH, MAX_HEALTH);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		this.entityData.set(ALONG_X, input.getIntOr("AlongX", 1) == 1);
		this.entityData.set(HEALTH, input.getFloatOr("Health", MAX_HEALTH));
		setBoundingBox(makeBoundingBox(position()));
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		output.putInt("AlongX", alongX() ? 1 : 0);
		output.putFloat("Health", health());
	}

	@Override
	public boolean canBeCollidedWith(Entity other) {
		return isAlive();
	}

	@Override
	public boolean isPickable() {
		return !isRemoved();
	}

	@Override
	public boolean canBeHitByProjectile() {
		return isAlive();
	}

	@Override
	public ItemStack getPickResult() {
		return new ItemStack(ModItems.WALL_DEPLOYER);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		// Bulletproof: our rounds and arrows just spark off it.
		boolean bullet = source.typeHolder().unwrapKey().map(key -> key.identifier().equals(BlockArms.id("bullet"))).orElse(false);

		if (isRemoved() || bullet || source.is(DamageTypeTags.IS_PROJECTILE)) {
			level.sendParticles(ParticleTypes.CRIT, getX(), getY() + HEIGHT / 2, getZ(), 4, 0.3, 0.4, 0.3, 0.1);
			return false;
		}

		float damage = source.is(DamageTypeTags.IS_EXPLOSION) ? amount * 4.0F : Math.max(4.0F, amount);

		if (source.getEntity() instanceof Player player && player.hasInfiniteMaterials()) {
			damage = MAX_HEALTH;
		}

		float left = health() - damage;
		this.entityData.set(HEALTH, left);
		level.playSound(null, getX(), getY() + 1, getZ(), SoundEvents.IRON_GOLEM_HURT, SoundSource.BLOCKS, 0.6F, 1.4F);
		level.sendParticles(ParticleTypes.CRIT, getX(), getY() + HEIGHT / 2, getZ(), 8, 0.5, 0.6, 0.5, 0.2);

		if (left <= 0) {
			level.playSound(null, getX(), getY() + 1, getZ(), SoundEvents.IRON_GOLEM_DEATH, SoundSource.BLOCKS, 0.8F, 1.3F);
			level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1, getZ(), 30, 0.8, 0.8, 0.8, 0.02);
			discard();
		}

		return true;
	}

	/** Sneak and right-click with an empty hand to fold it back up. */
	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
		if (hand != InteractionHand.MAIN_HAND || !player.isShiftKeyDown() || !player.getItemInHand(hand).isEmpty()) {
			return InteractionResult.PASS;
		}

		if (level() instanceof ServerLevel level) {
			ItemStack item = new ItemStack(ModItems.WALL_DEPLOYER);

			if (!player.getInventory().add(item)) {
				spawnAtLocation(level, item);
			}

			level.playSound(null, getX(), getY() + 1, getZ(), ModSounds.ATTACH, SoundSource.BLOCKS, 1.0F, 0.8F);
			discard();
		}

		return InteractionResult.SUCCESS;
	}
}
