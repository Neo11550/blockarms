package com.blockarms.defense;

/** The three turrets, weakest first. */
public enum TurretType {
	//     health, damage, ticks between shots, range, spread, armour piercing, sound of this gun
	SENTRY(40, 3, 12, 16, 4.0F, 0.1F, "glock17"),
	GATLING(90, 3, 3, 24, 4.0F, 0.25F, "m249_saw"),
	SIEGE(200, 16, 30, 48, 0.4F, 0.7F, "awm");

	public final float health;
	public final float damage;
	public final int interval;
	public final double range;
	public final float spread;
	public final float penetration;
	public final String sound;

	TurretType(float health, float damage, int interval, double range, float spread, float penetration, String sound) {
		this.health = health;
		this.damage = damage;
		this.interval = interval;
		this.range = range;
		this.spread = spread;
		this.penetration = penetration;
		this.sound = sound;
	}
}
