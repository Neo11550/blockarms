package com.blockarms.play;

import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Finds somewhere solid to stand something. */
public final class Spots {
	/** The first free place with ground under it, looking from a little above the given height downwards. */
	public static @Nullable Vec3 standing(ServerLevel level, double x, double y, double z, Function<Vec3, AABB> box) {
		for (int lift = 3; lift >= -5; lift--) {
			Vec3 at = new Vec3(x, Math.floor(y + 0.01) + lift, z);
			AABB space = box.apply(at);

			if (level.noCollision(space) && !level.noCollision(space.move(0, -0.2, 0))) {
				return at;
			}
		}

		return null;
	}

	private Spots() {
	}
}
