package com.blockarms.client.gun;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.blockarms.GunEventPayload;
import com.blockarms.GunItem;
import com.blockarms.ModParticles;
import com.blockarms.ModSounds;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Remembers, for every shooter nearby, when it last fired and whether it is reloading. */
public final class GunAnim {
	public static final class State {
		float shot = -1000;
		int shots;
		float reloadStart;
		int reloadTicks;
		SoundInstance sound;
		GunItem gun;

		/** 0 to 1 while reloading, otherwise -1. */
		float reloadProgress(float now) {
			if (this.reloadTicks <= 0) {
				return -1;
			}

			float p = (now - this.reloadStart) / this.reloadTicks;
			return p >= 1 ? -1 : Math.max(0, p);
		}
	}

	private record Casing(float due, int entity, SimpleParticleType type) {
	}

	private static final Map<Integer, State> STATES = new HashMap<>();
	private static final List<Casing> CASINGS = new ArrayList<>();
	private static int ticks;
	/** Camera kick still to be given back, in degrees. */
	private static float recover;

	/** Client time in ticks. */
	public static float now(float partial) {
		return ticks + partial;
	}

	static State state(int entity) {
		return STATES.computeIfAbsent(entity, id -> new State());
	}

	public static float reloadProgress(int entity, float partial) {
		State state = STATES.get(entity);
		return state == null ? -1 : state.reloadProgress(now(partial));
	}

	public static void initialize() {
		GunShapes.load();
		ClientPlayNetworking.registerGlobalReceiver(GunEventPayload.TYPE, (payload, context) -> receive(payload));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			STATES.clear();
			CASINGS.clear();
			recover = 0;
		});
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.isPaused()) {
				return;
			}

			ticks++;
			LocalPlayer player = client.player;

			if (player == null) {
				return;
			}

			GunViewModel.tick(player);
			HitMarker.tick();

			if (recover > 0.01F) {
				float back = recover * 0.3F;
				player.setXRot(Math.min(90, player.getXRot() + back));
				recover -= back;
			}

			CASINGS.removeIf(casing -> {
				if (casing.due() > ticks) {
					return false;
				}

				eject(client, casing);
				return true;
			});
		});
	}

	private static void receive(GunEventPayload payload) {
		Minecraft client = Minecraft.getInstance();

		if (payload.kind() == GunEventPayload.HIT) {
			HitMarker.show(payload.value() == 1);
			client.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.HIT, payload.value() == 1 ? 0.7F : 1.0F));
			return;
		}

		if (client.level == null || !(client.level.getEntity(payload.entity()) instanceof LivingEntity shooter)) {
			return;
		}

		State state = state(payload.entity());

		if (payload.kind() == GunEventPayload.RELOAD_CANCEL) {
			stopReload(state);
			return;
		}

		if (!(shooter.getMainHandItem().getItem() instanceof GunItem gun)) {
			return;
		}

		state.gun = gun;

		if (payload.kind() == GunEventPayload.RELOAD) {
			stopReload(state);
			state.reloadStart = ticks;
			state.reloadTicks = payload.value();
			state.sound = new EntityBoundSoundInstance(gun.reloadSound(), SoundSource.PLAYERS, 1.0F, 1.0F, shooter,
					shooter.getRandom().nextLong());
			client.getSoundManager().play(state.sound);
			return;
		}

		stopReload(state);
		state.shot = ticks;
		state.shots++;
		fired(client, shooter, gun, state);
	}

	private static void stopReload(State state) {
		if (state.sound != null && state.reloadProgress(ticks) >= 0) {
			Minecraft.getInstance().getSoundManager().stop(state.sound);
		}

		state.sound = null;
		state.reloadTicks = 0;
	}

	private static void fired(Minecraft client, LivingEntity shooter, GunItem gun, State state) {
		GunShapes.Gun shape = GunShapes.get(gun.gunName());

		if (shape == null) {
			return;
		}

		// Revolvers keep their cases until the reload.
		if (!shape.action().equals("hammer")) {
			int[] cycle = GunShapes.cycle(shape.action());
			float delay = cycle[0] == 0 ? 0 : cycle[0] + cycle[1] * 0.4F;
			CASINGS.add(new Casing(ticks + delay, shooter.getId(),
					shape.kind().equals("shotgun") ? ModParticles.SHELL_CASING : ModParticles.CASING));
		}

		if (shooter == client.player) {
			// The muzzle climbs; most of it comes back by itself.
			float kick = shape.recoil() * (client.player.isUsingItem() ? 0.3F : 0.45F);
			client.player.setXRot(Math.max(-90, client.player.getXRot() - kick));
			client.player.setYRot(client.player.getYRot() + (shooter.getRandom().nextFloat() - 0.5F) * kick * 0.5F);
			recover += kick * 0.7F;
		} else {
			// Other people's muzzle flash, seen from outside.
			Vec3 look = shooter.getViewVector(1.0F);
			Vec3 at = shooter.getEyePosition().add(look.scale(1.1)).add(0, -0.28, 0);
			client.level.addParticle(ParticleTypes.SMALL_FLAME, at.x, at.y, at.z, look.x * 0.05, look.y * 0.05, look.z * 0.05);
			client.level.addParticle(ParticleTypes.SMOKE, at.x, at.y, at.z, look.x * 0.03, 0.02, look.z * 0.03);
		}
	}

	private static void eject(Minecraft client, Casing casing) {
		if (client.level == null || !(client.level.getEntity(casing.entity()) instanceof Entity shooter)) {
			return;
		}

		Vec3 look = shooter.getViewVector(1.0F);
		Vec3 right = new Vec3(-Mth.cos(shooter.getYRot() * Mth.DEG_TO_RAD), 0, -Mth.sin(shooter.getYRot() * Mth.DEG_TO_RAD));
		Vec3 at = shooter.getEyePosition().add(look.scale(0.55)).add(right.scale(0.22)).add(0, -0.2, 0);
		Vec3 velocity = right.scale(0.1).add(0, 0.11, 0).add(look.scale(-0.02)).add(shooter.getDeltaMovement().scale(0.8));
		client.level.addParticle(casing.type(), at.x, at.y, at.z, velocity.x, velocity.y, velocity.z);
	}

	private GunAnim() {
	}
}
