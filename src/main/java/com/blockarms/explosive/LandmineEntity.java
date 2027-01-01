package com.blockarms.explosive;

import java.util.UUID;

import com.blockarms.ModSounds;
import com.blockarms.mob.BodyguardMob;

import org.jspecify.annotations.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * A mine on the ground. Two seconds after it is laid it goes off under anyone who steps on it, except
 * the one who laid it and bodyguards. Shooting it sets it off too.
 */
public class LandmineEntity extends Entity {
	public static final int ARM_TICKS = 40;
	public static final double RADIUS = 4.0;
	public static final float DAMAGE = 34.0F;

	private static final EntityDataAccessor<Boolean> ARMED = SynchedEntityData.defineId(LandmineEntity.class, EntityDataSerializers.BOOLEAN);

	private int age;
	private @Nullable UUID owner;

	public LandmineEntity(EntityType<? extends LandmineEntity> type, Level level) {
		super(type, level);
	}

	void lay(Vec3 at, Player player) {
		this.owner = player.getUUID();
		setPos(at.x, at.y, at.z);
	}

	public boolean armed() {
		return this.entityData.get(ARMED);
	}

	private boolean spares(Entity other) {
		return other.getUUID().equals(this.owner) || other instanceof BodyguardMob;
	}

	@Override
	public void tick() {
		super.tick();

		if (!(level() instanceof ServerLevel level)) {
			return;
		}

		// With the ground dug out from under it, it comes loose.
		if (this.tickCount % 5 == 0 && level.noCollision(this, getBoundingBox().move(0, -0.05, 0))) {
			pickUp(level, null);
			return;
		}

		if (!armed()) {
			if (++this.age >= ARM_TICKS) {
				this.entityData.set(ARMED, true);
				level.playSound(null, getX(), getY(), getZ(), ModSounds.EMPTY, SoundSource.BLOCKS, 0.8F, 1.4F);
			}

			return;
		}

		boolean stepped = !level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().expandTowards(0, 0.2, 0),
				living -> living.isAlive() && !living.isSpectator() && !spares(living) && !(living instanceof ArmorStand)
						&& !(living instanceof Player player && player.hasInfiniteMaterials())).isEmpty();

		if (stepped) {
			goOff(level);
		}
	}

	private void goOff(ServerLevel level) {
		if (isRemoved()) {
			return;
		}

		// Gone before the blast, so a row of mines sets each other off just once.
		discard();
		Entity layer = this.owner == null ? null : level.getEntity(this.owner);
		Blast.explode(level, this, layer == null ? this : layer, position().add(0, 0.3, 0), RADIUS, DAMAGE);
	}

	private void pickUp(ServerLevel level, @Nullable Player player) {
		ItemStack item = new ItemStack(Explosives.LANDMINE);

		if (player == null || !player.getInventory().add(item)) {
			spawnAtLocation(level, item);
		}

		level.playSound(null, getX(), getY(), getZ(), ModSounds.ATTACH, SoundSource.BLOCKS, 1.0F, 0.8F);
		discard();
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		Entity direct = source.getDirectEntity();

		// Bullets and blasts set it off; a stray punch does nothing.
		boolean shot = source.typeHolder().unwrapKey().map(key -> key.identifier().getPath().equals("bullet")).orElse(false);

		if (isRemoved() || !(shot || source.is(DamageTypeTags.IS_EXPLOSION)) || direct == this) {
			return false;
		}

		goOff(level);
		return true;
	}

	/** Sneak and right-click your own mine to take it back. */
	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
		if (hand != InteractionHand.MAIN_HAND || !player.isShiftKeyDown()) {
			return InteractionResult.PASS;
		}

		if (level() instanceof ServerLevel level) {
			if (this.owner != null && !this.owner.equals(player.getUUID())) {
				player.sendSystemMessage(Component.translatable("message.blockarms.mine_not_yours"));
				return InteractionResult.FAIL;
			}

			pickUp(level, player);
		}

		return InteractionResult.SUCCESS;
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
		return new ItemStack(Explosives.LANDMINE);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(ARMED, false);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		this.age = input.getIntOr("Age", 0);
		this.entityData.set(ARMED, this.age >= ARM_TICKS);
		String saved = input.getStringOr("Owner", "");
		this.owner = saved.isEmpty() ? null : UUID.fromString(saved);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		output.putInt("Age", this.age);
		output.putString("Owner", this.owner == null ? "" : this.owner.toString());
	}
}
