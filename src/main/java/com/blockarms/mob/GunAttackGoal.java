package com.blockarms.mob;

import java.util.EnumSet;

import com.blockarms.BulletEntity;
import com.blockarms.GunEventPayload;
import com.blockarms.GunEvents;
import com.blockarms.GunItem;
import com.blockarms.GunSpec;
import com.blockarms.ModEffects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/** Keep a good distance, keep the target in sight, fire in bursts, reload when empty. */
class GunAttackGoal extends Goal {
	private final Mob mob;
	private final Gunner gunner;
	private int seen;
	private int cooldown;
	private int burstLeft;
	private int rounds = -1;
	private int reloading;
	private int strafe = 1;
	private GunItem loadedGun;

	GunAttackGoal(Gunner gunner) {
		this.gunner = gunner;
		this.mob = gunner.self();
		setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		LivingEntity target = this.mob.getTarget();
		return target != null && target.isAlive() && this.mob.getMainHandItem().getItem() instanceof GunItem
				&& !this.mob.hasEffect(ModEffects.KNOCKED_OUT) && !this.gunner.holdFire() && !this.mob.hasEffect(ModEffects.FLASHED);
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void start() {
		this.seen = 0;
		this.burstLeft = this.gunner.skill().burst();
		this.mob.setAggressive(true);
	}

	@Override
	public void stop() {
		this.mob.setAggressive(false);
		this.mob.getNavigation().stop();
		this.mob.getMoveControl().strafe(0, 0);
	}

	@Override
	public void tick() {
		LivingEntity target = this.mob.getTarget();

		if (target == null || !(this.mob.getMainHandItem().getItem() instanceof GunItem gun)) {
			return;
		}

		Gunner.Skill skill = this.gunner.skill();
		GunSpec spec = gun.spec();
		boolean sees = this.mob.getSensing().hasLineOfSight(target);
		this.seen = sees ? this.seen + 1 : Math.max(0, this.seen - 2);
		double distance = this.mob.distanceTo(target);
		this.mob.getLookControl().setLookAt(target, 40.0F, 40.0F);

		if (!sees || distance > skill.distance() + 4) {
			this.mob.getNavigation().moveTo(target, 1.0);
		} else {
			this.mob.getNavigation().stop();

			if (this.mob.tickCount % 40 == 0 && this.mob.getRandom().nextBoolean()) {
				this.strafe = -this.strafe;
			}

			// Side-step, backing off if the target gets too close.
			this.mob.getMoveControl().strafe(distance < skill.distance() * 0.5 ? -0.7F : 0.0F, 0.35F * this.strafe);
			this.mob.lookAt(target, 30.0F, 30.0F);
		}

		// A different gun starts full.
		if (gun != this.loadedGun) {
			this.loadedGun = gun;
			this.rounds = -1;
			this.reloading = 0;
		}

		if (this.rounds < 0) {
			this.rounds = spec.magazine();
		}

		if (this.cooldown > 0) {
			this.cooldown--;
		}

		if (this.reloading > 0) {
			if (--this.reloading == 0) {
				this.rounds = spec.magazine();
			}

			return;
		}

		if (sees && this.seen >= skill.reaction() && this.cooldown <= 0 && distance <= Math.min(spec.range(), 48)) {
			fire((ServerLevel) this.mob.level(), gun, target, skill);
			this.rounds--;

			if (--this.burstLeft <= 0) {
				this.burstLeft = skill.burst();
				this.cooldown = skill.pause();
			} else {
				this.cooldown = Math.max(2, spec.interval());
			}

			if (this.rounds <= 0) {
				this.reloading = spec.reload() + 10;
				GunEvents.broadcast(this.mob, GunEventPayload.RELOAD, spec.reload());
			}
		}
	}

	private void fire(ServerLevel level, GunItem gun, LivingEntity target, Gunner.Skill skill) {
		GunSpec spec = gun.spec();
		Vec3 eye = this.mob.getEyePosition().add(0, -0.15, 0);
		// Mostly centre of mass, now and then the head.
		double height = this.mob.getRandom().nextFloat() < 0.1F ? 0.88 : 0.6;
		Vec3 point = target.position().add(0, target.getBbHeight() * height, 0);
		double flight = eye.distanceTo(point) / BulletEntity.SPEED;
		point = point.add(target.getDeltaMovement().multiply(1, 0, 1).scale(flight * skill.lead()));
		Vec3 direction = point.subtract(eye).normalize();

		for (int i = 0; i < spec.pellets(); i++) {
			BulletEntity bullet = new BulletEntity(level, this.mob, spec.damage() * skill.damage(), spec.penetration(), spec.range());
			bullet.setPos(eye.x, eye.y, eye.z);
			bullet.shoot(direction.x, direction.y, direction.z, BulletEntity.SPEED, spec.spread() + skill.spread());
			level.addFreshEntity(bullet);
		}

		level.playSound(null, this.mob.getX(), this.mob.getY(), this.mob.getZ(), gun.shotSound(), SoundSource.HOSTILE,
				spec.range() >= 128 ? 3.0F : 2.0F, 0.94F + this.mob.getRandom().nextFloat() * 0.1F);
		GunEvents.broadcast(this.mob, GunEventPayload.FIRE, 0);
	}
}
