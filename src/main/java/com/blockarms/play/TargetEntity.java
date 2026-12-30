package com.blockarms.play;

import com.blockarms.BlockArms;
import com.blockarms.ModSounds;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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

/** A bullseye on a post. Every shot is scored by how close to the middle it lands. */
public class TargetEntity extends Entity {
	public static final float WIDTH = 1.0F;
	public static final float HEIGHT = 1.95F;
	/** How high the middle of the rings is. */
	public static final float CENTRE = 1.45F;
	public static final float RADIUS = 0.5F;

	/** The way the rings face, in degrees. Always a multiple of 90. */
	private static final EntityDataAccessor<Float> FACING = SynchedEntityData.defineId(TargetEntity.class, EntityDataSerializers.FLOAT);

	private int total;
	private int shots;
	private long lastTick = -1;
	private int tickPoints;

	public TargetEntity(EntityType<? extends TargetEntity> type, Level level) {
		super(type, level);
		this.blocksBuilding = true;
	}

	public void place(double x, double y, double z, float facing) {
		this.entityData.set(FACING, facing);
		setPos(x, y, z);
		setBoundingBox(makeBoundingBox(position()));
	}

	public float facing() {
		return this.entityData.get(FACING);
	}

	public int total() {
		return this.total;
	}

	public static AABB boxAt(Vec3 at, float facing) {
		boolean alongX = Math.abs(Vec3.directionFromRotation(0, facing).z) > 0.5;
		double x = (alongX ? WIDTH : 0.2) / 2;
		double z = (alongX ? 0.2 : WIDTH) / 2;
		return new AABB(at.x - x, at.y, at.z - z, at.x + x, at.y + HEIGHT, at.z + z);
	}

	@Override
	protected AABB makeBoundingBox(Vec3 position) {
		return boxAt(position, this.entityData == null ? 0 : this.entityData.get(FACING));
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
		super.onSyncedDataUpdated(accessor);

		if (FACING.equals(accessor)) {
			setBoundingBox(makeBoundingBox(position()));
		}
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(FACING, 0.0F);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		this.entityData.set(FACING, input.getFloatOr("Facing", 0));
		this.total = input.getIntOr("Total", 0);
		this.shots = input.getIntOr("Shots", 0);
		setBoundingBox(makeBoundingBox(position()));
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		output.putFloat("Facing", facing());
		output.putInt("Total", this.total);
		output.putInt("Shots", this.shots);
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
		return new ItemStack(PlayItems.TARGET);
	}

	/** 10 for the middle, down to 1 for the edge of the rings, 0 for the post. */
	public static int points(double fromCentre) {
		if (fromCentre > RADIUS) {
			return 0;
		}

		return Math.max(1, 10 - (int) Math.ceil(Math.max(0, fromCentre - 0.07) / 0.048));
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		Entity bullet = source.getDirectEntity();

		if (isRemoved() || bullet == null || !(source.getEntity() instanceof ServerPlayer player)
				|| !source.typeHolder().unwrapKey().map(key -> key.identifier().equals(BlockArms.id("bullet"))).orElse(false)) {
			return false;
		}

		// Follow the bullet's path on to the face of the board.
		Vec3 normal = Vec3.directionFromRotation(0, facing());
		Vec3 start = bullet.position();
		Vec3 motion = bullet.getDeltaMovement();
		double towards = motion.dot(normal);

		if (Math.abs(towards) < 1.0E-4) {
			return false;
		}

		Vec3 centre = position().add(0, CENTRE, 0);
		Vec3 hit = start.add(motion.scale(centre.subtract(start).dot(normal) / towards));
		int points = points(hit.distanceTo(centre));
		long now = level.getGameTime();

		// Shotgun pellets land together and are added up as one shot.
		if (now != this.lastTick) {
			this.lastTick = now;
			this.tickPoints = 0;
			this.shots++;
		}

		this.tickPoints += points;
		this.total += points;
		int metres = (int) Math.round(player.position().distanceTo(position()));
		level.sendParticles(ParticleTypes.CRIT, hit.x, hit.y, hit.z, 6, 0.02, 0.02, 0.02, 0.1);
		level.playSound(null, getX(), getY() + 1, getZ(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.BLOCKS, 0.7F, 0.6F + points * 0.1F);
		player.sendOverlayMessage(Component.translatable(points == 10 ? "message.blockarms.bullseye" : "message.blockarms.target",
				this.tickPoints, metres, this.total, this.shots));

		if (points == 10) {
			Goals.award(player, "bullseye");

			if (metres >= 30) {
				Goals.award(player, "sharpshooter");
			}
		}

		return true;
	}

	/** Sneak and right-click with an empty hand to pick it up. */
	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
		if (hand != InteractionHand.MAIN_HAND || !player.isShiftKeyDown() || !player.getItemInHand(hand).isEmpty()) {
			return InteractionResult.PASS;
		}

		if (level() instanceof ServerLevel level) {
			ItemStack item = new ItemStack(PlayItems.TARGET);

			if (!player.getInventory().add(item)) {
				spawnAtLocation(level, item);
			}

			level.playSound(null, getX(), getY() + 1, getZ(), ModSounds.ATTACH, SoundSource.BLOCKS, 1.0F, 0.8F);
			discard();
		}

		return InteractionResult.SUCCESS;
	}
}
