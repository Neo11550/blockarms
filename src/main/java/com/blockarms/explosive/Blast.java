package com.blockarms.explosive;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The explosion of a grenade or landmine. It hurts whatever it can see and breaks no blocks. */
final class Blast {
	/** True if no block is in the way. */
	static boolean sees(ServerLevel level, Entity from, Vec3 at, Entity target) {
		for (double part : new double[] {0.9, 0.5, 0.1}) {
			Vec3 spot = new Vec3(target.getX(), target.getY() + target.getBbHeight() * part, target.getZ());

			if (level.clip(new ClipContext(at, spot, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, from)).getType() == HitResult.Type.MISS) {
				return true;
			}
		}

		return false;
	}

	static void explode(ServerLevel level, Entity bomb, Entity owner, Vec3 at, double radius, float damage) {
		level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y, at.z, 1, 0, 0, 0, 0);
		level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 30, 0.8, 0.5, 0.8, 0.08);
		level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 4.0F, 1.0F);

		for (Entity target : level.getEntities(bomb, bomb.getBoundingBox().inflate(radius), Entity::isAlive)) {
			Vec3 middle = target.position().add(0, target.getBbHeight() / 2, 0);
			double distance = Math.min(middle.distanceTo(at), target.position().distanceTo(at));

			if (distance > radius || !sees(level, bomb, at, target)) {
				continue;
			}

			// Full strength up close, about a third of it at the very edge.
			float amount = damage * (float) (1.0 - 0.65 * distance / radius);

			if (target.hurtServer(level, level.damageSources().explosion(bomb, owner), amount) && target instanceof LivingEntity living) {
				Vec3 away = middle.subtract(at).normalize().scale(1.1 * (1.0 - distance / radius));
				living.push(away.x, away.y * 0.5 + 0.2, away.z);

				if (living instanceof ServerPlayer player) {
					player.connection.send(new ClientboundSetEntityMotionPacket(player));
				}
			}
		}
	}

	private Blast() {
	}
}
