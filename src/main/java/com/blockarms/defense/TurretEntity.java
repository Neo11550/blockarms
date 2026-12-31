package com.blockarms.defense;

import org.jspecify.annotations.Nullable;

import com.blockarms.BlockArms;
import com.blockarms.BulletEntity;
import com.blockarms.GunItem;
import com.blockarms.ModItems;
import com.blockarms.ModSounds;
import com.blockarms.mob.BodyguardMob;
import com.blockarms.mob.SoldierMob;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Turns to its nearest enemy and shoots. A friendly one guards its owner, a hostile one hunts players. */
public class TurretEntity extends DefenseEntity {
	/** Height of the swivel. */
	public static final float PIVOT = 1.0F;
	private static final EntityDataAccessor<Boolean> HOSTILE = SynchedEntityData.defineId(TurretEntity.class, EntityDataSerializers.BOOLEAN);

	private final TurretType kind;
	private @Nullable LivingEntity target;
	private int cooldown = 20;

	public TurretEntity(EntityType<? extends TurretEntity> type, Level level, TurretType kind) {
		super(type, level);
		this.kind = kind;
	}

	public TurretType kind() {
		return this.kind;
	}

	@Override
	public float maxHealth() {
		return this.kind.health;
	}

	public boolean hostile() {
		return this.entityData.get(HOSTILE);
	}

	public void setHostile(boolean hostile) {
		this.entityData.set(HOSTILE, hostile);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(HOSTILE, false);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		setHostile(input.getBooleanOr("Hostile", false));
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("Hostile", hostile());
	}

	/** Whether this turret wants to shoot that. */
	private boolean isEnemy(LivingEntity living) {
		if (!living.isAlive()) {
			return false;
		}

		if (living instanceof Player player && (player.isCreative() || player.isSpectator())) {
			return false;
		}

		if (hostile()) {
			return living instanceof Player || living instanceof BodyguardMob;
		}

		// Looking at an enderman down a barrel only makes it angry.
		if (living instanceof Enemy && !BuiltInRegistries.ENTITY_TYPE.getKey(living.getType()).getPath().equals("enderman")) {
			return true;
		}

		// Another player is only a target after hurting the owner.
		Player keeper = this.owner == null ? null : level().getPlayerByUUID(this.owner);
		return keeper != null && living != keeper && living instanceof Player && keeper.getLastHurtByMob() == living;
	}

	/** True if this turret's bullets should pass harmlessly by. */
	public boolean spares(Entity other) {
		if (other == this) {
			return true;
		}

		if (hostile()) {
			return other instanceof SoldierMob || other instanceof TurretEntity turret && turret.hostile();
		}

		if (other instanceof Player) {
			return other != this.target;
		}

		return other instanceof BodyguardMob || other instanceof DefenseEntity && !(other instanceof TurretEntity turret && turret.hostile());
	}

	private Vec3 pivot() {
		return position().add(0, PIVOT, 0);
	}

	private boolean canSee(LivingEntity living) {
		return level().clip(new ClipContext(pivot(), living.getBoundingBox().getCenter(), ClipContext.Block.COLLIDER,
				ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
	}

	private boolean inReach(LivingEntity living) {
		return living.position().distanceTo(position()) <= this.kind.range && isEnemy(living) && canSee(living);
	}

	@Override
	public void tick() {
		super.tick();

		if (!(level() instanceof ServerLevel level)) {
			return;
		}

		if (this.tickCount % 10 == 0 || this.target != null && !this.target.isAlive()) {
			this.target = level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(this.kind.range), this::inReach).stream()
					.min(java.util.Comparator.comparingDouble(this::distanceToSqr))
					.orElse(null);
		}

		if (this.cooldown > 0) {
			this.cooldown--;
		}

		if (this.target == null) {
			return;
		}

		Vec3 to = this.target.getBoundingBox().getCenter().subtract(pivot());
		float yaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
		float pitch = (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance()));
		float turn = Mth.wrapDegrees(yaw - aimYaw());
		aim(aimYaw() + Mth.clamp(turn, -18.0F, 18.0F), pitch);

		if (this.cooldown == 0 && Math.abs(turn) < 20 && canSee(this.target)) {
			this.cooldown = this.kind.interval;
			shoot(level, to.normalize());
		}
	}

	private void shoot(ServerLevel level, Vec3 direction) {
		Vec3 muzzle = pivot().add(direction.scale(0.8));
		BulletEntity bullet = new BulletEntity(level, this, muzzle, this.kind.damage, this.kind.penetration, this.kind.range + 4);
		bullet.shoot(direction.x, direction.y, direction.z, BulletEntity.SPEED, this.kind.spread);
		level.addFreshEntity(bullet);
		GunItem gun = (GunItem) BuiltInRegistries.ITEM.getValue(BlockArms.id(this.kind.sound));
		level.playSound(null, getX(), getY() + PIVOT, getZ(), gun.shotSound(), SoundSource.BLOCKS,
				this.kind == TurretType.GATLING ? 1.0F : 1.8F, 1.0F);
	}

	@Override
	protected void destroyed(ServerLevel level) {
		spawnAtLocation(level, new ItemStack(ModItems.GUN_PARTS, 1 + this.kind.ordinal()));
	}

	@Override
	public ItemStack getPickResult() {
		return new ItemStack(Defenses.item(this.kind));
	}

	/** Sneak and right-click your own turret with an empty hand to pack it up. */
	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
		if (hand != InteractionHand.MAIN_HAND || !player.isShiftKeyDown() || !player.getItemInHand(hand).isEmpty()) {
			return InteractionResult.PASS;
		}

		if (level() instanceof ServerLevel level) {
			if (hostile() && !player.isCreative() || !hostile() && this.owner != null && !this.owner.equals(player.getUUID())) {
				((ServerPlayer) player).sendOverlayMessage(Component.translatable("message.blockarms.not_yours"));
				return InteractionResult.FAIL;
			}

			ItemStack item = new ItemStack(Defenses.item(this.kind));

			if (!player.getInventory().add(item)) {
				spawnAtLocation(level, item);
			}

			level.playSound(null, getX(), getY() + 1, getZ(), ModSounds.ATTACH, SoundSource.BLOCKS, 1.0F, 0.8F);
			discard();
		}

		return InteractionResult.SUCCESS;
	}
}
