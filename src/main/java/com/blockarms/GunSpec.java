package com.blockarms;

import net.minecraft.sounds.SoundEvent;

/**
 * Stats for one gun. Change the numbers in ModItems to rebalance.
 *
 * @param damage   damage per bullet (or per pellet), 2 = one heart
 * @param interval ticks between shots (20 ticks = 1 second)
 * @param auto     true keeps firing while right-click is held
 * @param magazine rounds per magazine
 * @param reload   reload time in ticks
 * @param range    maximum range in blocks
 * @param spread   random aim error in degrees
 * @param pellets  bullets per shot (more than 1 for shotguns)
 */
public record GunSpec(float damage, int interval, boolean auto, int magazine, int reload,
		double range, float spread, int pellets, AmmoType ammo, SoundEvent sound) {
}
