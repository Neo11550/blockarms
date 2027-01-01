package com.blockarms.mob;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.blockarms.ModEffects;
import com.blockarms.ModItems;
import com.blockarms.ModSounds;
import com.blockarms.play.Goals;
import com.blockarms.play.Spots;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The final boss. 1000 health in three phases:
 * <ol>
 * <li>machine gun, mortar strikes, ground slam, and thugs called in;</li>
 * <li>at two thirds he hides behind a shield until his guards are dead, then fights with a battle rifle;</li>
 * <li>at one third a second shield, then he is enraged: faster, more shots, more mortars.</li>
 * </ol>
 * He can only lose so much health in a second, so no gun skips the fight.
 */
public class WarlordMob extends SoldierMob {
	/** Marks everyone he calls in. */
	public static final String MINION_TAG = "blockarms_minion";
	/** Most health one hit can take, and most that can be lost per second. */
	public static final float MOST_PER_HIT = 20.0F;
	public static final float MOST_PER_SECOND = 25.0F;
	public static final int ARRIVAL_TICKS = 60;
	private static final int MORTAR_WARNING = 30;
	private static final int SLAM_WARNING = 20;
	private static final int FORGET_TICKS = 300;

	private static final Skill MACHINE_GUN = new Skill(0.32F, 2.0F, 14, 10, 30, 14.0F, 0.6F);
	private static final Skill RIFLE = new Skill(0.35F, 1.0F, 9, 4, 20, 12.0F, 0.9F);
	private static final Skill ENRAGED = new Skill(0.35F, 1.5F, 7, 16, 22, 10.0F, 0.8F);

	private static final class Strike {
		final Vec3 at;
		int ticks = MORTAR_WARNING;

		Strike(Vec3 at) {
			this.at = at;
		}
	}

	private int phase = 1;
	private boolean shielded;
	private final List<UUID> guards = new ArrayList<>();
	private final List<UUID> minions = new ArrayList<>();
	private final List<Strike> strikes = new ArrayList<>();
	private int arrival;
	private int summonIn = 100;
	private int attackIn = 120;
	private int slam;
	private int unseen;
	/** World time of the last moment he was fighting. Kept in the save, so leaving the area counts too. */
	private long lastFought;
	private int loading;
	/** Damage he can still take; refills over a second. */
	private float allowance = MOST_PER_SECOND;
	private int allowanceTick;

	public WarlordMob(EntityType<? extends SoldierMob> type, Level level) {
		super(type, level, Rank.WARLORD);
		this.xpReward = 500;
		setPersistenceRequired();
	}

	/** The space he needs, at his full size. */
	static AABB room(Vec3 at) {
		return ModMobs.WARLORD.getDimensions().scale(1.5F).makeBoundingBox(at);
	}

	public int phase() {
		return this.phase;
	}

	public boolean shielded() {
		return this.shielded;
	}

	@Override
	public Skill skill() {
		return this.phase == 1 ? MACHINE_GUN : this.phase == 2 ? RIFLE : ENRAGED;
	}

	@Override
	public boolean holdFire() {
		return this.arrival > 0 || this.slam > 0;
	}

	@Override
	public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason,
			@Nullable SpawnGroupData data) {
		SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data);
		this.arrival = ARRIVAL_TICKS;
		return result;
	}

	/** Below this, the current phase is over. */
	private float floor() {
		return this.phase == 1 ? getMaxHealth() * 2 / 3 : this.phase == 2 ? getMaxHealth() / 3 : 0;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		// /kill and the void still work.
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return super.hurtServer(level, source, amount);
		}

		if (this.arrival > 0 || source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_DROWNING)) {
			return false;
		}

		if (this.shielded) {
			if (source.getEntity() instanceof ServerPlayer player) {
				player.sendOverlayMessage(Component.translatable("message.blockarms.warlord.shielded"));
				level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.8, getZ(), 6, 0.6, 0.8, 0.6, 0.05);
			}

			return false;
		}

		// Turrets, bodyguards and traps only half count: he is meant to be fought.
		if (!(source.getEntity() instanceof Player)) {
			amount *= 0.5F;
		}

		this.allowance = Math.min(MOST_PER_SECOND, this.allowance + (this.tickCount - this.allowanceTick) * MOST_PER_SECOND / 20.0F);
		this.allowanceTick = this.tickCount;
		float taken = Math.min(amount, Math.min(MOST_PER_HIT, this.allowance));
		// Never past the end of a phase, so no shield is ever skipped.
		float floor = floor();

		if (floor > 0) {
			taken = Math.min(taken, Math.max(0, getHealth() - floor));
		}

		if (taken <= 0 || !super.hurtServer(level, source, taken)) {
			return false;
		}

		this.lastFought = level.getGameTime();

		this.allowance -= taken;

		if (floor > 0 && isAlive() && getHealth() <= floor + 0.5F) {
			raiseShield(level);
		}

		return true;
	}

	@Override
	public boolean canBeAffected(MobEffectInstance effect) {
		// Nothing slows, weakens, bleeds or knocks out the Warlord.
		if (effect.is(MobEffects.SLOWNESS) || effect.is(MobEffects.WEAKNESS) || effect.is(MobEffects.POISON) || effect.is(MobEffects.WITHER)
				|| effect.is(ModEffects.BLEEDING) || effect.is(ModEffects.KNOCKED_OUT) || effect.is(ModEffects.FLASHED)) {
			return false;
		}

		return super.canBeAffected(effect);
	}

	private void announce(ServerLevel level, String key) {
		for (ServerPlayer player : level.players()) {
			if (player.distanceToSqr(this) < 80 * 80) {
				player.sendSystemMessage(Component.translatable(key));
			}
		}
	}

	private void roar(float pitch) {
		level().playSound(null, getX(), getY(), getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 3.0F, pitch);
	}

	private void raiseShield(ServerLevel level) {
		this.phase++;
		this.shielded = true;
		this.strikes.clear();
		this.slam = 0;
		this.guards.clear();
		List<EntityType<SoldierMob>> wanted = this.phase == 2
				? List.of(ModMobs.MERCENARY, ModMobs.MERCENARY, ModMobs.RAIDER, ModMobs.RAIDER)
				: List.of(ModMobs.JUGGERNAUT, ModMobs.MERCENARY, ModMobs.MERCENARY);

		for (EntityType<SoldierMob> type : wanted) {
			SoldierMob guard = callIn(level, type);

			if (guard != null) {
				// Glowing, so they can be picked out and hunted down.
				guard.addEffect(new MobEffectInstance(MobEffects.GLOWING, MobEffectInstance.INFINITE_DURATION, 0, false, false));
				this.guards.add(guard.getUUID());
			}
		}

		roar(0.7F);
		announce(level, "message.blockarms.warlord.guards");
		updateBar(guardsStanding(level));
	}

	private void dropShield(ServerLevel level) {
		this.shielded = false;
		this.guards.clear();
		roar(1.1F);
		announce(level, "message.blockarms.warlord.broken");

		if (this.phase == 3) {
			announce(level, "message.blockarms.warlord.rage");
		}

		setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(this.phase == 2 ? ModItems.SCAR_H : ModItems.M249_SAW));
		setDropChance(EquipmentSlot.MAINHAND, 0.0F);
		updateBar(0);
	}

	private void updateBar(int guardsLeft) {
		if (this.bar == null) {
			return;
		}

		if (this.shielded) {
			this.bar.setName(Component.translatable("boss.blockarms.warlord.shield", guardsLeft));
			this.bar.setColor(BossEvent.BossBarColor.BLUE);
		} else {
			this.bar.setName(Component.translatable(this.phase == 3 ? "boss.blockarms.warlord.rage" : "entity.blockarms.warlord"));
			this.bar.setColor(this.phase == 3 ? BossEvent.BossBarColor.PURPLE : BossEvent.BossBarColor.RED);
		}
	}

	private @Nullable SoldierMob callIn(ServerLevel level, EntityType<SoldierMob> type) {
		Vec3 at = null;

		for (int attempt = 0; attempt < 16 && at == null; attempt++) {
			double angle = getRandom().nextDouble() * Math.PI * 2;
			double distance = 2.5 + getRandom().nextDouble() * 4.0;
			at = Spots.standing(level, getX() + Math.cos(angle) * distance, getY(), getZ() + Math.sin(angle) * distance,
					spot -> type.getDimensions().makeBoundingBox(spot));
		}

		SoldierMob mob = type.spawn(level, BlockPos.containing(at == null ? position() : at), EntitySpawnReason.EVENT);

		if (mob != null) {
			mob.addTag(MINION_TAG);
			mob.worthLittle();
			mob.setPersistenceRequired();
			mob.setTarget(getTarget());
			level.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getY() + 1.0, mob.getZ(), 16, 0.3, 0.7, 0.3, 0.02);
		}

		return mob;
	}

	/** How many of these are still up; the dead are forgotten. Stragglers are brought back to him. */
	private int standing(ServerLevel level, List<UUID> ids) {
		ids.removeIf(id -> !(level.getEntity(id) instanceof SoldierMob mob) || !mob.isAlive());
		int up = 0;

		for (UUID id : ids) {
			SoldierMob mob = (SoldierMob) level.getEntity(id);

			// Someone out cold does not count, but is still cleared away with him.
			if (mob.hasEffect(ModEffects.KNOCKED_OUT)) {
				continue;
			}

			up++;

			if (mob.distanceToSqr(this) > 40 * 40) {
				mob.snapTo(getX(), getY(), getZ(), mob.getYRot(), mob.getXRot());
			}

			if (mob.getTarget() == null) {
				mob.setTarget(getTarget());
			}
		}

		return up;
	}

	private int guardsStanding(ServerLevel level) {
		return standing(level, this.guards);
	}

	private void summon(ServerLevel level) {
		int room = (this.phase == 3 ? 8 : 6) - standing(level, this.minions);
		List<EntityType<SoldierMob>> wave = this.phase == 1 ? List.of(ModMobs.THUG, ModMobs.THUG, ModMobs.RAIDER)
				: this.phase == 2 ? List.of(ModMobs.RAIDER, ModMobs.RAIDER, ModMobs.MERCENARY)
						: List.of(ModMobs.MERCENARY, ModMobs.MERCENARY, ModMobs.RAIDER);

		if (room <= 0) {
			return;
		}

		for (EntityType<SoldierMob> type : wave.subList(0, Math.min(room, wave.size()))) {
			SoldierMob mob = callIn(level, type);

			if (mob != null) {
				this.minions.add(mob.getUUID());
			}
		}

		level.playSound(null, getX(), getY(), getZ(), ModSounds.RADIO_IN, SoundSource.HOSTILE, 3.0F, 0.6F);
	}

	private void callMortars(ServerLevel level, LivingEntity target) {
		int shells = this.phase == 1 ? 2 : this.phase == 2 ? 4 : 6;

		for (int i = 0; i < shells; i++) {
			// The first lands where you are; the rest cut off the way out.
			double angle = getRandom().nextDouble() * Math.PI * 2;
			double distance = i == 0 ? 0 : 3.0 + getRandom().nextDouble() * 4.0;
			this.strikes.add(new Strike(target.position().add(Math.cos(angle) * distance, 0, Math.sin(angle) * distance)));
		}

		level.playSound(null, target.getX(), target.getY(), target.getZ(), ModSounds.RADIO_IN, SoundSource.HOSTILE, 2.0F, 1.6F);
	}

	/** Everyone he is fighting: survival players and their bodyguards. */
	private List<LivingEntity> foes(ServerLevel level, Vec3 at, double radius) {
		return level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(radius), other -> other.isAlive()
				&& (other instanceof BodyguardMob || other instanceof Player player && !player.isSpectator() && !player.hasInfiniteMaterials())
				&& other.position().distanceToSqr(at) <= radius * radius);
	}

	private void knock(LivingEntity living, Vec3 from, double strength, double lift) {
		Vec3 away = living.position().subtract(from).multiply(1, 0, 1);
		away = away.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : away.normalize();
		living.push(away.x * strength, lift, away.z * strength);

		if (living instanceof ServerPlayer player) {
			player.connection.send(new ClientboundSetEntityMotionPacket(player));
		}
	}

	private void tickStrikes(ServerLevel level) {
		List<Strike> due = new ArrayList<>();

		for (Strike strike : this.strikes) {
			strike.ticks--;

			if (strike.ticks <= 0) {
				due.add(strike);
			} else if (strike.ticks % 4 == 0) {
				// A red-hot ring shows where it will land, with a streak coming down.
				for (int i = 0; i < 16; i++) {
					double angle = i * Math.PI / 8;
					level.sendParticles(ParticleTypes.FLAME, strike.at.x + Math.cos(angle) * 3.0, strike.at.y + 0.15,
							strike.at.z + Math.sin(angle) * 3.0, 1, 0, 0, 0, 0);
				}

				level.sendParticles(ParticleTypes.LARGE_SMOKE, strike.at.x, strike.at.y + strike.ticks * 0.4, strike.at.z, 3, 0.1, 0.2, 0.1, 0);
			}
		}

		for (Strike strike : due) {
			this.strikes.remove(strike);
			level.sendParticles(ParticleTypes.EXPLOSION, strike.at.x, strike.at.y + 0.5, strike.at.z, 8, 1.2, 0.6, 1.2, 0);
			level.playSound(null, strike.at.x, strike.at.y, strike.at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 3.0F, 1.0F);

			// No blocks are broken; only people are hurt.
			for (LivingEntity foe : foes(level, strike.at, 3.2)) {
				if (foe.hurtServer(level, level.damageSources().explosion(this, this), 12.0F)) {
					knock(foe, strike.at, 0.6, 0.35);
				}
			}
		}
	}

	private void slamDown(ServerLevel level) {
		for (int i = 0; i < 48; i++) {
			double angle = i * Math.PI / 24;

			for (double radius = 2.0; radius <= 8.0; radius += 2.0) {
				level.sendParticles(ParticleTypes.CLOUD, getX() + Math.cos(angle) * radius, getY() + 0.2, getZ() + Math.sin(angle) * radius,
						1, 0, 0, 0, 0.02);
			}
		}

		level.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 3.0F, 0.5F);

		// Jump at the right moment and the wave passes under you.
		for (LivingEntity foe : foes(level, position(), 8.0)) {
			if (foe.onGround() && Math.abs(foe.getY() - getY()) < 2.5 && foe.hurtServer(level, level.damageSources().mobAttack(this), 10.0F)) {
				knock(foe, position(), 1.6, 0.6);
			}
		}
	}

	/** Gets to someone who is hiding or out of reach. */
	private void flank(ServerLevel level, LivingEntity target) {
		for (int attempt = 0; attempt < 24; attempt++) {
			double angle = getRandom().nextDouble() * Math.PI * 2;
			double distance = 5.0 + getRandom().nextDouble() * 4.0;
			Vec3 at = Spots.standing(level, target.getX() + Math.cos(angle) * distance, target.getY(),
					target.getZ() + Math.sin(angle) * distance, WarlordMob::room);

			if (at != null) {
				level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.5, getZ(), 40, 0.6, 1.0, 0.6, 0.05);
				getNavigation().stop();
				snapTo(at.x, at.y, at.z, getYRot(), getXRot());
				level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 1.5, at.z, 40, 0.6, 1.0, 0.6, 0.05);
				roar(1.3F);
				return;
			}
		}
	}

	/** Back to full strength, ready for another try. */
	private void recover(ServerLevel level) {
		dismiss(level);
		this.phase = 1;
		this.shielded = false;
		this.strikes.clear();
		this.slam = 0;
		this.summonIn = 100;
		this.attackIn = 120;
		setHealth(getMaxHealth());
		setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.M249_SAW));
		setDropChance(EquipmentSlot.MAINHAND, 0.0F);
		updateBar(0);
		announce(level, "message.blockarms.warlord.reset");
	}

	private void dismiss(ServerLevel level) {
		for (List<UUID> ids : List.of(this.guards, this.minions)) {
			for (UUID id : ids) {
				Entity mob = level.getEntity(id);

				if (mob != null && mob.isAlive()) {
					level.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getY() + 1.0, mob.getZ(), 16, 0.3, 0.7, 0.3, 0.02);
					mob.discard();
				}
			}

			ids.clear();
		}
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);

		// He cannot be carted off in a boat or minecart.
		if (isPassenger()) {
			stopRiding();
		}

		if (this.arrival > 0) {
			arrive(level);
			this.lastFought = level.getGameTime();
			return;
		}

		// Left alone too long - you died or ran - and he is whole again. Checked before he looks for anyone.
		if (level.getGameTime() - this.lastFought > FORGET_TICKS && (getHealth() < getMaxHealth() || this.phase > 1)) {
			recover(level);
		}

		if (this.tickCount % 10 == 0 && (getTarget() == null || !getTarget().isAlive())) {
			// He knows where you are, seen or not.
			foes(level, position(), 48.0).stream().min((a, b) -> Double.compare(distanceToSqr(a), distanceToSqr(b))).ifPresent(this::setTarget);
		}

		LivingEntity target = getTarget();

		if (target != null && (target.level() != level || distanceToSqr(target) > 64 * 64
				|| target instanceof Player player && (player.hasInfiniteMaterials() || player.isSpectator()))) {
			setTarget(null);
			target = null;
		}

		if (this.loading > 0) {
			this.loading--;
		}

		if (this.shielded) {
			if (this.tickCount % 10 == 0 && this.loading == 0) {
				int left = guardsStanding(level);

				if (left == 0) {
					dropShield(level);
				} else {
					updateBar(left);
				}
			}

			if (this.tickCount % 3 == 0) {
				double angle = this.tickCount * 0.2;

				for (int i = 0; i < 3; i++) {
					double turn = angle + i * Math.PI * 2 / 3;
					level.sendParticles(ParticleTypes.END_ROD, getX() + Math.cos(turn) * 1.2, getY() + 0.4 + (this.tickCount % 30) * 0.08,
							getZ() + Math.sin(turn) * 1.2, 1, 0, 0, 0, 0);
				}
			}
		}

		tickStrikes(level);

		if (target == null || !target.isAlive()) {
			this.slam = 0;
			return;
		}

		this.lastFought = level.getGameTime();

		if (this.phase == 3 && this.tickCount % 20 == 0) {
			addEffect(new MobEffectInstance(MobEffects.SPEED, 40, 1, false, false));
		}

		if (--this.summonIn <= 0) {
			this.summonIn = this.phase == 1 ? 500 : this.phase == 2 ? 400 : 300;
			summon(level);
		}

		if (this.slam > 0) {
			getNavigation().stop();

			if (--this.slam == 0) {
				slamDown(level);
			} else if (this.slam % 4 == 0) {
				level.sendParticles(ParticleTypes.ANGRY_VILLAGER, getX(), getY() + 3.0, getZ(), 4, 0.6, 0.2, 0.6, 0);
			}

			return;
		}

		// Hiding behind cover only works for so long.
		this.unseen = getSensing().hasLineOfSight(target) && distanceTo(target) < 40 ? 0 : this.unseen + 1;

		if (this.unseen >= 120) {
			this.unseen = 0;
			flank(level, target);
		}

		if (--this.attackIn <= 0) {
			this.attackIn = this.phase == 1 ? 160 : this.phase == 2 ? 120 : 80;

			if (distanceTo(target) < 7.0 && getRandom().nextFloat() < 0.75F) {
				this.slam = SLAM_WARNING;
				roar(1.0F);

				if (target instanceof ServerPlayer player) {
					player.sendOverlayMessage(Component.translatable("message.blockarms.warlord.slam"));
				}
			} else {
				callMortars(level, target);
			}
		}
	}

	/** The entrance: smoke and fire, and nothing can touch him yet. */
	private void arrive(ServerLevel level) {
		if (this.arrival == ARRIVAL_TICKS) {
			level.playSound(null, getX(), getY(), getZ(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0F, 0.8F);
			announce(level, "message.blockarms.warlord.arrive");
		}

		this.arrival--;
		getNavigation().stop();

		for (int i = 0; i < 4; i++) {
			double angle = this.arrival * 0.35 + i * Math.PI / 2;
			double radius = 0.8 + this.arrival * 0.03;
			level.sendParticles(ParticleTypes.FLAME, getX() + Math.cos(angle) * radius, getY() + (ARRIVAL_TICKS - this.arrival) * 0.05,
					getZ() + Math.sin(angle) * radius, 2, 0.05, 0.05, 0.05, 0.01);
		}

		level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.0, getZ(), 3, 0.5, 1.0, 0.5, 0.02);

		if (this.arrival == 0) {
			roar(0.8F);
		}
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);

		if (level() instanceof ServerLevel level) {
			dismiss(level);
			this.strikes.clear();
			announce(level, "message.blockarms.warlord.dead");

			// Everyone who was in the fight gets the credit.
			for (ServerPlayer player : level.players()) {
				if (player.distanceToSqr(this) < 64 * 64 && !player.isSpectator()) {
					Goals.award(player, "warlord");
				}
			}
		}
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Phase", this.phase);
		output.putInt("Shielded", this.shielded ? 1 : 0);
		output.putString("Guards", join(this.guards));
		output.putString("Minions", join(this.minions));
		output.putLong("LastFought", this.lastFought);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.phase = input.getIntOr("Phase", 1);
		this.shielded = input.getIntOr("Shielded", 0) == 1;
		split(input.getStringOr("Guards", ""), this.guards);
		split(input.getStringOr("Minions", ""), this.minions);
		this.lastFought = input.getLongOr("LastFought", 0);
		// Give his guards time to load before counting them.
		this.loading = 100;
		updateBar(this.guards.size());
	}

	private static String join(List<UUID> ids) {
		return String.join(",", ids.stream().map(UUID::toString).toList());
	}

	private static void split(String saved, List<UUID> ids) {
		ids.clear();

		for (String id : saved.split(",")) {
			if (!id.isEmpty()) {
				ids.add(UUID.fromString(id));
			}
		}
	}
}
