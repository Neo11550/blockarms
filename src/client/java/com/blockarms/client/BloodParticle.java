package com.blockarms.client;

import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteSet;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/** A drop of blood that falls, then stays on the ground as a flat splat for a while. */
class BloodParticle extends SingleQuadParticle {
	private static final FacingCameraMode FLAT = (rotation, camera, partialTick) -> rotation.rotationX((float) (-Math.PI / 2));

	private float fullSize;
	private boolean landed;

	private BloodParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, TextureAtlasSprite sprite) {
		super(level, x, y, z, vx, vy, vz, sprite);
		this.xd = vx;
		this.yd = vy;
		this.zd = vz;
		this.gravity = 1.0F;
		this.hasPhysics = true;
		this.lifetime = 160 + this.random.nextInt(100);
		this.fullSize = 0.03F + this.random.nextFloat() * 0.035F;
		this.quadSize = this.fullSize;
		setSize(0.02F, 0.02F);
	}

	@Override
	public void tick() {
		super.tick();

		if (this.onGround) {
			this.xd = 0;
			this.zd = 0;

			if (!this.landed) {
				this.landed = true;
				this.fullSize *= 2.0F;
				// Lift just off the floor so it does not flicker.
				this.y += 0.004 + this.random.nextFloat() * 0.006;
				this.yo = this.y;
			}
		}

		this.quadSize = this.fullSize * Math.min(1.0F, (this.lifetime - this.age) / 40.0F);
	}

	@Override
	public FacingCameraMode getFacingCameraMode() {
		return this.landed ? FLAT : super.getFacingCameraMode();
	}

	@Override
	protected Layer getLayer() {
		return Layer.OPAQUE;
	}

	record Provider(FabricSpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
		@Override
		public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
				double vx, double vy, double vz, RandomSource random) {
			return new BloodParticle(level, x, y, z, vx, vy, vz, this.sprites.get(random));
		}
	}
}
