package com.blockarms.client.gun;

import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteSet;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/** A spent case: spins out of the gun, bounces once and lies on the ground for a bit. */
public class CasingParticle extends SingleQuadParticle {
	private float spin;
	private int bounces;
	private double fallSpeed;

	private CasingParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, TextureAtlasSprite sprite) {
		super(level, x, y, z, vx, vy, vz, sprite);
		this.xd = vx;
		this.yd = vy;
		this.zd = vz;
		this.gravity = 0.9F;
		this.hasPhysics = true;
		this.lifetime = 90 + this.random.nextInt(40);
		this.quadSize = 0.032F;
		this.spin = 0.7F + this.random.nextFloat() * 0.8F;
		setSize(0.02F, 0.02F);
	}

	@Override
	public void tick() {
		this.oRoll = this.roll;
		this.fallSpeed = this.yd;
		super.tick();

		if (this.onGround) {
			if (this.bounces < 2 && this.fallSpeed < -0.08) {
				this.bounces++;
				this.yd = -this.fallSpeed * 0.35;
				this.onGround = false;
			} else {
				this.xd = 0;
				this.zd = 0;
				this.spin = 0;
			}
		}

		this.roll += this.spin;
	}

	@Override
	protected Layer getLayer() {
		return Layer.OPAQUE;
	}

	public record Provider(FabricSpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
		@Override
		public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
				double vx, double vy, double vz, RandomSource random) {
			return new CasingParticle(level, x, y, z, vx, vy, vz, this.sprites.get(random));
		}
	}
}
