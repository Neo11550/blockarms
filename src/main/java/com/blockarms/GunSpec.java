package com.blockarms;

import net.minecraft.sounds.SoundEvent;

/**
 * Stats for one gun. Change the numbers in ModItems to rebalance.
 *
 * @param damage      torso damage per bullet (or pellet) on an unarmoured target, 20 = a full-health player
 * @param penetration 0 to 1, how much of the target's armour the bullet ignores
 * @param interval    ticks between shots (20 ticks = 1 second)
 * @param auto        true keeps firing while left-click is held
 * @param magazine    rounds per magazine
 * @param reload      reload time in ticks
 * @param range       maximum range in blocks
 * @param spread      random aim error
 * @param pellets     bullets per shot (more than 1 for shotguns)
 */
public record GunSpec(float damage, float penetration, int interval, boolean auto, int magazine, int reload,
		double range, float spread, int pellets, AmmoType ammo, SoundEvent sound) {
}
