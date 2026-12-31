package com.blockarms.mob;

import com.blockarms.ModItems;

import org.jspecify.annotations.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.server.level.ServerBossEvent;

/** The enemies, from the easy Thug up to the Juggernaut and {@link WarlordMob the Warlord}. */
public class SoldierMob extends Monster implements Gunner {
	public enum Rank {
		THUG(20, 0.27, new Skill(0.45F, 4.0F, 22, 1, 16, 10.0F, 0.0F), 0),
		RAIDER(28, 0.33, new Skill(0.35F, 2.0F, 14, 1, 26, 6.0F, 0.3F), 0),
		MERCENARY(36, 0.29, new Skill(0.3F, 2.5F, 12, 3, 20, 16.0F, 0.7F), 1),
		JUGGERNAUT(200, 0.2, new Skill(0.3F, 3.5F, 24, 14, 40, 14.0F, 0.5F), 2),
		WARLORD(1000, 0.3, new Skill(0.32F, 2.0F, 14, 10, 30, 14.0F, 0.6F), 0);

		final int health;
		final double speed;
		final Skill skill;
		/** Head shots the helmet soaks up before it breaks. */
		final int helmet;

		Rank(int health, double speed, Skill skill, int helmet) {
			this.health = health;
			this.speed = speed;
			this.skill = skill;
			this.helmet = helmet;
		}

		public AttributeSupplier.Builder attributes() {
			AttributeSupplier.Builder builder = Monster.createMonsterAttributes()
					.add(Attributes.MAX_HEALTH, this.health)
					.add(Attributes.MOVEMENT_SPEED, this.speed)
					.add(Attributes.FOLLOW_RANGE, 48.0);
			if (this == WARLORD) {
				// Half as big again as a person, and able to step straight over a block.
				return builder.add(Attributes.FOLLOW_RANGE, 64.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.ARMOR, 16.0)
						.add(Attributes.SCALE, 1.5).add(Attributes.STEP_HEIGHT, 1.2);
			}

			return this == JUGGERNAUT ? builder.add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.ARMOR, 4.0) : builder;
		}
	}

	private final Rank rank;
	private int helmetLeft;
	protected final @Nullable ServerBossEvent bar;

	public SoldierMob(EntityType<? extends SoldierMob> type, Level level, Rank rank) {
		super(type, level);
		this.rank = rank;
		this.helmetLeft = rank.helmet;
		this.xpReward = rank == Rank.JUGGERNAUT ? 80 : 5 + rank.ordinal() * 4;
		this.bar = isBoss()
				? new ServerBossEvent(getUUID(),
						Component.translatable("entity.blockarms." + (rank == Rank.WARLORD ? "warlord" : "juggernaut")),
						BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10)
				: null;
		// Goals were registered by the parent before the rank was known.
		this.goalSelector.addGoal(2, new GunAttackGoal(this));
	}

	@Override
	public Skill skill() {
		return this.rank.skill;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, SoldierMob.class).setAlertOthers());
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, BodyguardMob.class, true));
	}

	/** Called for a head shot. True if the helmet took it. */
	public boolean helmetStops(ServerLevel level) {
		if (this.helmetLeft <= 0 || getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
			return false;
		}

		if (--this.helmetLeft == 0) {
			setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
			level.playSound(null, getX(), getEyeY(), getZ(), SoundEvents.ITEM_BREAK.value(), SoundSource.HOSTILE, 1.2F, 0.8F);
		} else {
			level.playSound(null, getX(), getEyeY(), getZ(), SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 0.4F, 1.8F);
		}

		return true;
	}

	/** A called-in helper is not worth farming. */
	void worthLittle() {
		this.xpReward = 3;
	}

	/** A boss is never finished by one head shot. */
	public boolean isBoss() {
		return this.rank == Rank.JUGGERNAUT || this.rank == Rank.WARLORD;
	}

	private void wear(EquipmentSlot slot, Item item) {
		setItemSlot(slot, new ItemStack(item));
		setDropChance(slot, 0.0F);
	}

	private void equip() {
		switch (this.rank) {
			case THUG -> wear(EquipmentSlot.MAINHAND, ModItems.GLOCK17);
			case RAIDER -> {
				wear(EquipmentSlot.MAINHAND, ModItems.REMINGTON_870);
				wear(EquipmentSlot.LEGS, ModItems.COMBAT_PANTS);
				wear(EquipmentSlot.FEET, ModItems.COMBAT_BOOTS);
			}
			case MERCENARY, JUGGERNAUT -> {
				wear(EquipmentSlot.MAINHAND, this.rank == Rank.MERCENARY ? ModItems.AK47 : ModItems.M249_SAW);
				wear(EquipmentSlot.HEAD, ModItems.BALLISTIC_HELMET);
				wear(EquipmentSlot.CHEST, ModItems.PLATE_CARRIER);
				wear(EquipmentSlot.LEGS, ModItems.COMBAT_PANTS);
				wear(EquipmentSlot.FEET, ModItems.COMBAT_BOOTS);
			}
			// No armour pieces, so his own coat and beret show; his toughness is built in.
			case WARLORD -> wear(EquipmentSlot.MAINHAND, ModItems.M249_SAW);
		}
	}

	/** They stay where they are, however far away the players go. */
	@Override
	public boolean removeWhenFarAway(double distanceSquared) {
		return false;
	}

	@Override
	public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason,
			@Nullable SpawnGroupData data) {
		SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data);
		equip();

		if (this.rank == Rank.JUGGERNAUT) {
			setPersistenceRequired();
		}

		return result;
	}

	@Override
	protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
		super.dropCustomDeathLoot(level, source, recentlyHit);

		// The Warlord's helpers drop nothing, or he would be a loot farm.
		if (entityTags().contains(WarlordMob.MINION_TAG)) {
			return;
		}

		float luck = getRandom().nextFloat();

		switch (this.rank) {
			case THUG -> {
				spawnAtLocation(level, new ItemStack(ModItems.SMALL_ROUNDS, 4 + getRandom().nextInt(10)));
				if (luck < 0.08F) spawnAtLocation(level, new ItemStack(ModItems.GLOCK17));
			}
			case RAIDER -> {
				spawnAtLocation(level, new ItemStack(ModItems.SHOTGUN_SHELLS, 3 + getRandom().nextInt(8)));
				if (luck < 0.08F) spawnAtLocation(level, new ItemStack(ModItems.REMINGTON_870));
				else if (luck < 0.35F) spawnAtLocation(level, new ItemStack(ModItems.BANDAGE, 2));
			}
			case MERCENARY -> {
				spawnAtLocation(level, new ItemStack(ModItems.RIFLE_ROUNDS, 8 + getRandom().nextInt(16)));
				if (luck < 0.06F) spawnAtLocation(level, new ItemStack(ModItems.AK47));
				else if (luck < 0.16F) spawnAtLocation(level, new ItemStack(ModItems.PLATE_CARRIER));
				else if (luck < 0.45F) spawnAtLocation(level, new ItemStack(ModItems.MEDKIT));
			}
			case JUGGERNAUT -> {
				spawnAtLocation(level, new ItemStack(ModItems.M249_SAW));
				spawnAtLocation(level, new ItemStack(ModItems.RIFLE_ROUNDS, 64));
				spawnAtLocation(level, new ItemStack(ModItems.MEDKIT, 2));
				spawnAtLocation(level, new ItemStack(luck < 0.5F ? ModItems.NIGHT_VISION_GOGGLES : ModItems.PLATE_CARRIER));
			}
			case WARLORD -> {
				spawnAtLocation(level, new ItemStack(ModItems.ECLIPSE));
				spawnAtLocation(level, new ItemStack(Items.DIAMOND, 16));
				spawnAtLocation(level, new ItemStack(Items.NETHERITE_INGOT, 2));
				spawnAtLocation(level, new ItemStack(Items.EMERALD, 32));
				spawnAtLocation(level, new ItemStack(ModItems.MEDKIT, 3));
			}
		}
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);

		if (this.bar != null) {
			this.bar.addPlayer(player);
		}
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);

		if (this.bar != null) {
			this.bar.removePlayer(player);
		}
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);

		if (this.bar != null) {
			this.bar.setProgress(Mth.clamp(getHealth() / getMaxHealth(), 0.0F, 1.0F));
		}
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Helmet", this.helmetLeft);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.helmetLeft = input.getIntOr("Helmet", this.rank.helmet);
	}
}
