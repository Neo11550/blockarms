package com.blockarms.mob;

import net.minecraft.world.entity.Mob;

/** A mob that fights with one of the guns. */
public interface Gunner {
	/**
	 * How well it shoots.
	 *
	 * @param damage   share of the gun's damage its bullets do
	 * @param spread   extra inaccuracy on top of the gun's own
	 * @param reaction ticks between seeing you and the first shot
	 * @param burst    shots before it pauses
	 * @param pause    ticks between bursts
	 * @param distance how far away it likes to fight from
	 * @param lead     how much it aims ahead of a moving target (0 to 1)
	 */
	record Skill(float damage, float spread, int reaction, int burst, int pause, float distance, float lead) {
	}

	Skill skill();

	/** True while it is busy with something else and must not shoot. */
	default boolean holdFire() {
		return false;
	}

	default Mob self() {
		return (Mob) this;
	}
}
