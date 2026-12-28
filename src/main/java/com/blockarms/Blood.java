package com.blockarms;

import java.util.Set;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class Blood {
	/** Bones, metal, fire and slime do not bleed. */
	private static final Set<String> BLOODLESS = Set.of("skeleton", "stray", "wither_skeleton", "bogged", "parched",
			"skeleton_horse", "iron_golem", "snow_golem", "copper_golem", "blaze", "breeze", "vex", "slime",
			"magma_cube", "sulfur_cube", "creaking", "wither", "armor_stand");

	public static boolean bleeds(LivingEntity entity) {
		return !BLOODLESS.contains(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath());
	}

	/** A burst from the wound, most of it carried on in the direction of the bullet. */
	static void spray(ServerLevel level, Vec3 point, Vec3 motion, int drops) {
		level.sendParticles(ModParticles.BLOOD, true, true, point.x, point.y, point.z, drops, 0.05, 0.05, 0.05, 0.07);
		Vec3 along = motion.normalize();
		RandomSource random = level.getRandom();

		// With a count of 0 the "spread" values are used as the velocity.
		for (int i = 0; i < drops / 2; i++) {
			level.sendParticles(ModParticles.BLOOD, true, true, point.x, point.y, point.z, 0,
					along.x + (random.nextDouble() - 0.5) * 0.6,
					along.y + random.nextDouble() * 0.4,
					along.z + (random.nextDouble() - 0.5) * 0.6,
					0.15 + random.nextDouble() * 0.2);
		}
	}

	static void drip(ServerLevel level, LivingEntity entity, int drops) {
		RandomSource random = level.getRandom();
		double width = entity.getBbWidth() * 0.3;
		level.sendParticles(ModParticles.BLOOD, true, false,
				entity.getX(), entity.getY() + entity.getBbHeight() * (0.3 + random.nextDouble() * 0.4), entity.getZ(),
				drops, width, 0.05, width, 0.01);
	}

	private Blood() {
	}
}
