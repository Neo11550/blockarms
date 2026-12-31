package com.blockarms.mob;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.UUID;

import com.blockarms.ModEffects;
import com.blockarms.ModItems;
import com.blockarms.ModSounds;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Follows its owner and shoots whatever threatens them. */
public class BodyguardMob extends PathfinderMob implements Gunner {
	private static final Skill SKILL = new Skill(0.7F, 0.5F, 8, 3, 14, 12.0F, 0.9F);

	private @Nullable UUID owner;
	private boolean staying;

	public BodyguardMob(EntityType<? extends BodyguardMob> type, Level level) {
		super(type, level);
		setPersistenceRequired();
	}

	public static AttributeSupplier.Builder attributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 50.0)
				.add(Attributes.MOVEMENT_SPEED, 0.32)
				.add(Attributes.FOLLOW_RANGE, 48.0);
	}

	@Override
	public Skill skill() {
		return SKILL;
	}

	public @Nullable UUID ownerId() {
		return this.owner;
	}

	public @Nullable Player owner() {
		return this.owner == null ? null : level().getPlayerByUUID(this.owner);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new FollowOwnerGoal(32.0));
		this.goalSelector.addGoal(2, new GunAttackGoal(this));
		this.goalSelector.addGoal(3, new FollowOwnerGoal(5.0));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new GuardGoal());
	}

	private boolean isThreat(LivingEntity other) {
		if (other == this || !other.isAlive() || other instanceof BodyguardMob || other.hasEffect(ModEffects.KNOCKED_OUT)) {
			return false;
		}

		return !(other instanceof Player player) || !player.getUUID().equals(this.owner) && !player.hasInfiniteMaterials();
	}

	private static boolean isKind(Entity entity, String name) {
		return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath().equals(name);
	}

	/** Picks who to shoot: whoever hurt the owner, whoever the owner is fighting, then nearby monsters. */
	private class GuardGoal extends Goal {
		GuardGoal() {
			setFlags(EnumSet.of(Goal.Flag.TARGET));
		}

		@Override
		public boolean canUse() {
			return BodyguardMob.this.tickCount % 5 == 0;
		}

		@Override
		public void start() {
			BodyguardMob guard = BodyguardMob.this;
			Player boss = owner();
			LivingEntity chosen = null;

			if (boss != null) {
				LivingEntity attacker = boss.getLastHurtByMob();
				LivingEntity prey = boss.getLastHurtMob();

				if (attacker != null && isThreat(attacker) && guard.distanceTo(attacker) < 40) {
					chosen = attacker;
				} else if (prey != null && !(prey instanceof Player) && isThreat(prey) && guard.distanceTo(prey) < 40) {
					chosen = prey;
				}
			}

			if (chosen == null) {
				LivingEntity self = guard.getLastHurtByMob();

				if (self != null && isThreat(self)) {
					chosen = self;
				}
			}

			if (chosen == null) {
				chosen = guard.level().getEntitiesOfClass(Mob.class, guard.getBoundingBox().inflate(20.0, 8.0, 20.0), mob -> isThreat(mob)
								// Endermen and pig-men mind their own business until provoked.
								&& (boss != null && mob.getTarget() == boss || mob.getTarget() == guard
										|| mob instanceof Enemy && !isKind(mob, "enderman") && !(mob instanceof ZombifiedPiglin))
								&& guard.getSensing().hasLineOfSight(mob))
						.stream()
						.min(Comparator.comparingDouble(mob -> mob.distanceToSqr(guard)))
						.orElse(null);
			}

			LivingEntity current = guard.getTarget();

			// Stick with a target while it can still be seen.
			if (current == null || !isThreat(current) || guard.distanceTo(current) > 40 || !guard.getSensing().hasLineOfSight(current)) {
				guard.setTarget(chosen);
			}
		}
	}

	/** Stays near the owner; beyond {@code leash} blocks it drops everything to catch up. */
	private class FollowOwnerGoal extends Goal {
		private final double leash;

		FollowOwnerGoal(double leash) {
			this.leash = leash;
			setFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			Player boss = owner();
			return !BodyguardMob.this.staying && boss != null && !boss.isSpectator() && BodyguardMob.this.distanceTo(boss) > this.leash;
		}

		@Override
		public boolean canContinueToUse() {
			Player boss = owner();
			return !BodyguardMob.this.staying && boss != null && BodyguardMob.this.distanceTo(boss) > 3.5;
		}

		@Override
		public void tick() {
			Player boss = owner();

			if (boss == null) {
				return;
			}

			BodyguardMob guard = BodyguardMob.this;

			if (guard.distanceTo(boss) > 28 && boss.onGround()
					&& guard.level().noCollision(guard, guard.getBoundingBox().move(boss.position().subtract(guard.position())))) {
				guard.snapTo(boss.getX(), boss.getY(), boss.getZ(), guard.getYRot(), guard.getXRot());
				guard.getNavigation().stop();
			} else if (guard.tickCount % 5 == 0) {
				guard.getNavigation().moveTo(boss, 1.1);
			}
		}

		@Override
		public void stop() {
			BodyguardMob.this.getNavigation().stop();
		}
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (hand != InteractionHand.MAIN_HAND) {
			return InteractionResult.PASS;
		}

		if (!(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.SUCCESS;
		}

		if (this.owner == null) {
			this.owner = player.getUUID();
			serverPlayer.sendOverlayMessage(Component.translatable("message.blockarms.guard.hired"));
			return InteractionResult.SUCCESS;
		}

		if (!this.owner.equals(player.getUUID())) {
			return InteractionResult.PASS;
		}

		ItemStack held = player.getItemInHand(hand);

		if ((held.getItem() == ModItems.BANDAGE || held.getItem() == ModItems.MEDKIT) && getHealth() < getMaxHealth()) {
			heal(held.getItem() == ModItems.MEDKIT ? 30.0F : 10.0F);
			removeEffect(ModEffects.BLEEDING);

			if (!player.hasInfiniteMaterials()) {
				held.shrink(1);
			}

			((ServerLevel) level()).sendParticles(ParticleTypes.HEART, getX(), getY() + 2.2, getZ(), 5, 0.3, 0.2, 0.3, 0.0);
			((ServerLevel) level()).playSound(null, getX(), getY(), getZ(), ModSounds.ATTACH, SoundSource.NEUTRAL, 0.8F, 1.3F);
			return InteractionResult.SUCCESS;
		}

		this.staying = !this.staying;
		getNavigation().stop();
		serverPlayer.sendOverlayMessage(Component.translatable(
				this.staying ? "message.blockarms.guard.stay" : "message.blockarms.guard.follow",
				(int) getHealth(), (int) getMaxHealth()));
		return InteractionResult.SUCCESS;
	}

	private void wear(EquipmentSlot slot, Item item) {
		setItemSlot(slot, new ItemStack(item));
		setDropChance(slot, 0.0F);
	}

	@Override
	public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason,
			@Nullable SpawnGroupData data) {
		SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data);
		wear(EquipmentSlot.MAINHAND, ModItems.M4_CARBINE);
		wear(EquipmentSlot.HEAD, ModItems.BALLISTIC_HELMET);
		wear(EquipmentSlot.CHEST, ModItems.PLATE_CARRIER);
		wear(EquipmentSlot.LEGS, ModItems.COMBAT_PANTS);
		wear(EquipmentSlot.FEET, ModItems.COMBAT_BOOTS);
		// Whoever set it down is the boss.
		Player near = level.getNearestPlayer(this, 12.0);

		if (near != null) {
			this.owner = near.getUUID();
		}

		return result;
	}

	@Override
	public void aiStep() {
		super.aiStep();

		// Catches its breath between fights.
		if (!level().isClientSide() && isAlive() && this.tickCount % 40 == 0 && getTarget() == null) {
			heal(1.0F);
		}
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);

		if (this.owner != null) {
			output.putString("Guarding", this.owner.toString());
		}

		output.putInt("Staying", this.staying ? 1 : 0);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		String saved = input.getStringOr("Guarding", "");
		this.owner = saved.isEmpty() ? null : UUID.fromString(saved);
		this.staying = input.getIntOr("Staying", 0) == 1;
	}

	/** True if a bullet fired by {@code shooter} should pass harmlessly by {@code target}. */
	public static boolean friendly(@Nullable Entity shooter, Entity target) {
		if (shooter instanceof com.blockarms.defense.TurretEntity turret) {
			return turret.spares(target);
		}

		if (shooter instanceof SoldierMob) {
			return target instanceof SoldierMob;
		}

		if (shooter instanceof BodyguardMob guard) {
			return target instanceof BodyguardMob || target.getUUID().equals(guard.owner);
		}

		return shooter instanceof Player player && target instanceof BodyguardMob guard && player.getUUID().equals(guard.owner);
	}
}
