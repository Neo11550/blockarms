package com.blockarms;

import java.util.Set;

import com.blockarms.mob.Gunner;
import com.blockarms.mob.SoldierMob;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Where a bullet landed and what that does to the target. */
public final class Combat {
	public enum Part {
		HEAD, BODY, ARM, LEG
	}

	public static final int KNOCKOUT_TICKS = 400;

	/** Two arms, two legs, stands upright. */
	private static final Set<String> HUMANOIDS = Set.of("player", "zombie", "husk", "drowned", "zombie_villager",
			"skeleton", "stray", "wither_skeleton", "bogged", "parched", "piglin", "piglin_brute", "zombified_piglin",
			"villager", "wandering_trader", "pillager", "vindicator", "evoker", "illusioner", "witch", "enderman",
			"iron_golem", "mannequin", "warden", "giant", "copper_golem",
			"thug", "bandit", "raider", "mercenary", "marksman", "breacher", "heavy_gunner", "juggernaut", "warlord", "bodyguard", "field_medic");
	/** Too big to kill or knock out with one head shot. */
	private static final Set<String> BOSSES = Set.of("wither", "ender_dragon", "elder_guardian");

	public static Part part(LivingEntity target, Vec3 from, Vec3 motion) {
		// Someone lying down is just one big target.
		if (target.getPose() == Pose.SWIMMING || target.getPose() == Pose.SLEEPING) {
			return Part.BODY;
		}

		AABB box = target.getBoundingBox();
		Vec3 point = hitPoint(target, from, motion);

		double height = (point.y - box.minY) / box.getYsize();
		double yaw = Math.toRadians(target.yBodyRot);
		double dx = point.x - target.getX();
		double dz = point.z - target.getZ();
		String type = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()).getPath();

		if (HUMANOIDS.contains(type)) {
			if (height >= (type.equals("enderman") ? 0.82 : type.equals("warden") ? 0.72 : 0.75)) {
				return Part.HEAD;
			}

			if (height < 0.42) {
				return Part.LEG;
			}

			double sideways = Math.abs(dx * Math.cos(yaw) + dz * Math.sin(yaw));
			return sideways > box.getXsize() * 0.36 ? Part.ARM : Part.BODY;
		}

		if (type.equals("creeper")) {
			return height >= 0.72 ? Part.HEAD : height < 0.25 ? Part.LEG : Part.BODY;
		}

		// Animals and other shapes: the head is high up at the front.
		double forward = -dx * Math.sin(yaw) + dz * Math.cos(yaw);

		if (height >= 0.5 && forward > box.getXsize() * 0.3) {
			return Part.HEAD;
		}

		return height < 0.35 ? Part.LEG : Part.BODY;
	}

	private static Vec3 hitPoint(LivingEntity target, Vec3 from, Vec3 motion) {
		AABB box = target.getBoundingBox();
		Vec3 start = from.subtract(motion);
		Vec3 end = from.add(motion.scale(2.0));
		return box.inflate(0.05).clip(start, end)
				.or(() -> box.inflate(0.4).clip(start, end))
				.orElse(from);
	}

	/** Damages the target and, if it has blood, sprays it and leaves it bleeding. */
	private static boolean wound(ServerLevel level, DamageSource source, LivingEntity living, float damage,
			Vec3 point, Vec3 motion, int drops) {
		if (!living.hurtServer(level, source, damage)) {
			return false;
		}

		if (Blood.bleeds(living)) {
			Blood.spray(level, point, motion, drops);

			if (living.isAlive() && !living.hasEffect(ModEffects.KNOCKED_OUT)) {
				MobEffectInstance old = living.getEffect(ModEffects.BLEEDING);
				// Pellets from one blast count as one wound.
				int strength = old == null ? 0 : old.getDuration() > 150 ? old.getAmplifier() : Math.min(2, old.getAmplifier() + 1);
				living.addEffect(hidden(ModEffects.BLEEDING, 160, strength));
			}
		}

		return true;
	}

	static void hit(ServerLevel level, Entity bullet, @Nullable Entity shooter, Entity target, Vec3 from, Vec3 motion,
			float damage, float penetration) {
		DamageSource source = new DamageSource(
				level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).get(BlockArms.id("bullet")).orElseThrow(),
				bullet, shooter);

		if (!(target instanceof LivingEntity living) || target instanceof ArmorStand) {
			target.hurtServer(level, source, damage);
			return;
		}

		MobEffectInstance knockout = living.getEffect(ModEffects.KNOCKED_OUT);

		// Half a second of grace, so the rest of a burst does not finish off a fresh knockout.
		if (knockout != null && knockout.getDuration() > KNOCKOUT_TICKS - 10) {
			return;
		}

		float armour = Math.min(20, living.getArmorValue());
		float through = damage * (1.0F - armour / 20.0F * 0.5F * (1.0F - penetration));
		Part part = part(living, from, motion);
		Vec3 point = hitPoint(living, from, motion);

		switch (part) {
			case HEAD -> headShot(level, source, shooter, living, through, point, motion);
			case BODY -> wound(level, source, living, through, point, motion, 14);
			case ARM -> {
				if (wound(level, source, living, through * 0.6F, point, motion, 10) && living.isAlive() && cripples(level, shooter)) {
					living.addEffect(living instanceof Player
							? hidden(ModEffects.ARM_WOUND, 300, 0)
							: hidden(MobEffects.WEAKNESS, 300, 0));
					tell(shooter, "message.blockarms.arm");
				}
			}
			case LEG -> {
				if (wound(level, source, living, through * 0.7F, point, motion, 10) && living.isAlive() && cripples(level, shooter)) {
					living.addEffect(hidden(MobEffects.SLOWNESS, 200, 2));
					tell(shooter, "message.blockarms.leg");
				}
			}
		}
	}

	private static void headShot(ServerLevel level, DamageSource source, @Nullable Entity shooter, LivingEntity living, float through,
			Vec3 point, Vec3 motion) {
		// Mobs hit harder to the head but never finish you outright.
		if (shooter instanceof Gunner || shooter instanceof com.blockarms.defense.TurretEntity) {
			wound(level, source, living, through * 1.5F, point, motion, 20);
			return;
		}

		if (living instanceof SoldierMob soldier) {
			if (soldier.helmetStops(level)) {
				wound(level, source, living, through * 0.5F, point, motion, 4);
				tell(shooter, "message.blockarms.helmet");
				return;
			}

			if (soldier.isBoss()) {
				wound(level, source, living, through * 3.0F, point, motion, 24);
				tell(shooter, "message.blockarms.headshot");
				return;
			}
		}

		if (BOSSES.contains(BuiltInRegistries.ENTITY_TYPE.getKey(living.getType()).getPath())) {
			wound(level, source, living, through * 2.0F, point, motion, 20);
			return;
		}

		if (level.getRandom().nextFloat() < 0.9F) {
			if (wound(level, source, living, 10000.0F, point, motion, 40)) {
				tell(shooter, "message.blockarms.headshot");
			}
		} else if (wound(level, source, living, 0.5F, point, motion, 24) && living.isAlive()) {
			knockOut(living);
			tell(shooter, "message.blockarms.knockout");
		}
	}

	/** Players' shots always disable a limb they hit; mobs' shots only sometimes. */
	private static boolean cripples(ServerLevel level, @Nullable Entity shooter) {
		return !(shooter instanceof Gunner || shooter instanceof com.blockarms.defense.TurretEntity) || level.getRandom().nextFloat() < 0.3F;
	}

	/** Leaves the target alive on the floor: able to look around, unable to move or fight. */
	public static void knockOut(LivingEntity living) {
		living.setHealth(Math.max(1.0F, Math.min(living.getHealth(), 4.0F)));
		living.stopRiding();
		// Someone knocked out must not then bleed to death on the floor.
		living.removeEffect(ModEffects.BLEEDING);
		living.stopUsingItem();

		if (living instanceof Mob mob) {
			mob.setTarget(null);
			mob.getNavigation().stop();
		}

		living.addEffect(hidden(ModEffects.KNOCKED_OUT, KNOCKOUT_TICKS, 0));
	}

	/** An effect with its icon but without the swirling particles. */
	private static MobEffectInstance hidden(Holder<MobEffect> effect, int ticks, int amplifier) {
		return new MobEffectInstance(effect, ticks, amplifier, false, false, true);
	}

	private static void tell(@Nullable Entity shooter, String key) {
		if (shooter instanceof ServerPlayer player) {
			player.sendOverlayMessage(Component.translatable(key));
		}
	}

	private Combat() {
	}
}
