package com.blockarms.client.gun;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;

import com.blockarms.BlockArms;
import com.blockarms.GunItem;
import com.blockarms.ModEffects;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

/** The gun as you see it: held in two hands, kicking when fired, taken apart when reloaded. */
public final class GunViewModel {
	private static final Identifier FLASH = BlockArms.id("textures/misc/muzzle_flash.png");

	/** How far along aiming is, stepped every tick. */
	private static float aim;
	private static float oldAim;

	static void tick(LocalPlayer player) {
		boolean aiming = player.isUsingItem() && player.getUseItem().getItem() instanceof GunItem;
		oldAim = aim;
		aim = Mth.clamp(aim + (aiming ? 0.34F : -0.34F), 0, 1);
	}

	/** 0 before {@code from}, 1 after {@code to}, smooth in between. */
	private static float ramp(float p, float from, float to) {
		float t = Mth.clamp((p - from) / (to - from), 0, 1);
		return t * t * (3 - 2 * t);
	}

	/** Rises between a and b, holds, falls between c and d. */
	private static float pulse(float p, float a, float b, float c, float d) {
		return ramp(p, a, b) - ramp(p, c, d);
	}

	/** Everything that moves in one frame, in model pixels. */
	private static final class Motion {
		final Vector3f mag = new Vector3f();
		boolean magShown = true;
		float magSwing;
		final Vector3f act = new Vector3f();
		/** Rotation of the moving part: about the barrel for bolts, about z for levers. */
		float actRoll;
		float actPitch;
		/** Where the hands are, starting on their normal grips. */
		final Vector3f leftHand = new Vector3f();
		final Vector3f rightHand = new Vector3f();
		/** A round or clip carried in the left hand. */
		String carried;
		float gunRoll;
		float gunPitch;
		float gunLift;
	}

	private static void towards(Vector3f hand, Vector3f target, float amount) {
		hand.lerp(target, amount);
	}

	public static void render(PoseStack poseStack, SubmitNodeCollector collector, int light, LocalPlayer player,
			ItemStack stack, float partial, float equip) {
		GunItem item = (GunItem) stack.getItem();
		GunShapes.Gun gun = GunShapes.get(item.gunName());

		if (gun == null) {
			return;
		}

		float now = GunAnim.now(partial);
		GunAnim.State state = GunAnim.state(player.getId());
		boolean sameGun = state.gun == item;
		float sinceShot = sameGun ? now - state.shot : 1000;
		float reload = sameGun ? state.reloadProgress(now) : -1;
		float side = player.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
		float aiming = reload >= 0 ? 0 : Mth.lerp(partial, oldAim, aim);
		boolean shortGun = gun.isShort();

		Motion m = new Motion();
		m.leftHand.set(shortGun ? gun.gripX() + 1.0F : gun.foreX(), shortGun ? gun.gripY() - 1.0F : gun.foreY() - 1.0F, 8 - (shortGun ? 2.2F : 1.8F));
		m.rightHand.set(gun.gripX(), gun.gripY(), 8.6F);
		cycle(gun, m, sinceShot);

		if (gun.action().equals("slide") && GunItem.loaded(stack) == 0 && reload < 0) {
			m.act.x = -2.6F; // slide locked back on an empty pistol
		}

		if (reload >= 0) {
			reload(gun, m, reload);
		}

		// Where the whole gun sits, in camera space.
		// Close to the camera, so the back of the gun runs off the screen. It moves out a little to reload.
		float held = reload >= 0 ? m.gunLift : 0;
		float scale = Mth.lerp(Math.max(aiming, held), shortGun ? 0.66F : 0.68F, shortGun ? 0.6F : 0.63F);
		Vector3f hip = shortGun ? new Vector3f(0.31F, -0.34F, -0.58F) : new Vector3f(0.374F, -0.413F, -0.51F);

		if (!shortGun) {
			// Tall sights and scopes sit lower, so they do not fill the view.
			hip.y -= Math.max(0, gun.body().maxY() - gun.gripY() - 7.5F) * scale / 16;
		}

		hip.lerp(shortGun ? new Vector3f(0.24F, -0.27F, -0.68F) : new Vector3f(0.27F, -0.28F, -0.76F), held);
		hip.x *= side;
		Vector3f sights = new Vector3f(0, -(gun.sight() - gun.gripY()) * scale / 16, -(gun.eye() + 3) * scale / 16);
		Vector3f place = hip.lerp(sights, aiming);

		float kick = 0;

		if (sinceShot >= 0 && sinceShot < 8) {
			float fade = 1 - Math.min(1, sinceShot / (3 + gun.recoil() * 0.7F));
			kick = fade * fade * ramp(sinceShot, -0.6F, 0.5F);
		}

		float push = Math.min(1.6F, 0.45F + gun.recoil() * 0.18F);
		float climb = gun.recoil() * (shortGun ? 3.2F : 1.3F) * (1 - aiming * 0.6F);
		Matrix4f transform = new Matrix4f()
				.translate(place)
				.translate(0, -equip * 0.7F, 0)
				.translate(-0.07F * m.gunLift * side, m.gunLift * 0.14F, kick * push * 0.07F)
				// At the hip the gun sits low on one side with the muzzle angled in to the crosshair, as in most shooters.
				.rotateY((shortGun ? 9.0F : Mth.lerp(held, 2.0F, 20.0F)) * (1 - aiming) * side * Mth.DEG_TO_RAD)
				.rotateX((shortGun ? 6.0F : 7.0F) * (1 - aiming) * Mth.DEG_TO_RAD)
				.rotateZ((shortGun ? -4.0F : -5.0F) * (1 - aiming) * side * Mth.DEG_TO_RAD)
				.rotateX(kick * climb * Mth.DEG_TO_RAD)
				.rotateZ(-m.gunRoll * side * Mth.DEG_TO_RAD)
				.rotateX(m.gunPitch * Mth.DEG_TO_RAD);

		if (player.hasEffect(ModEffects.ARM_WOUND)) {
			float t = now / 20;
			transform.translate(Mth.sin(t * 41) * 0.008F + Mth.sin(t * 9) * 0.014F, Mth.sin(t * 33) * 0.009F, 0);
		}

		// The gun is modelled pointing along +x; turn it to point away from the camera.
		transform.rotateY(Mth.HALF_PI).scale(scale).translate(-gun.gripX() / 16, -gun.gripY() / 16, -0.5F);

		poseStack.pushPose();
		poseStack.mulPose(transform);
		Draw.part(poseStack, collector, light, gun.body());

		if (m.magShown) {
			poseStack.pushPose();
			poseStack.translate(m.mag.x / 16, m.mag.y / 16, m.mag.z / 16);

			if (m.magSwing != 0) {
				rotate(poseStack, gun.gripX() + 2, 9, 8, new Matrix4f().rotateX(m.magSwing * Mth.DEG_TO_RAD));
			}

			Draw.part(poseStack, collector, light, gun.mag());
			poseStack.popPose();
		}

		poseStack.pushPose();
		poseStack.translate(m.act.x / 16, m.act.y / 16, m.act.z / 16);

		if (m.actRoll != 0) {
			rotate(poseStack, gun.act().minX(), 10.6F, 8, new Matrix4f().rotateX(-m.actRoll * Mth.DEG_TO_RAD));
		}

		if (m.actPitch != 0) {
			rotate(poseStack, 7.2F, 7.6F, 8, new Matrix4f().rotateZ(-m.actPitch * Mth.DEG_TO_RAD));
		}

		Draw.part(poseStack, collector, light, gun.act());
		poseStack.popPose();

		if (m.carried != null) {
			Vector3f h = m.leftHand;
			boolean shell = m.carried.equals("shell");
			Draw.boxes(poseStack, collector, light, shell ? "red" : "brass",
					List.of(new GunShapes.Box(h.x - 0.2F, h.y + 0.6F, h.z + 0.9F, h.x + (shell ? 2.4F : 1.4F), h.y + (shell ? 1.8F : 2.6F), h.z + 2.0F)));
		}

		if (sinceShot >= -0.5F && sinceShot < 1.3F) {
			flash(poseStack, collector, gun, state.shots);
		}

		poseStack.popPose();

		// Arms last, reaching for wherever the hands ended up.
		Vector3f right = transform.transformPosition(new Vector3f(m.rightHand).div(16));
		Vector3f left = transform.transformPosition(new Vector3f(m.leftHand).div(16));
		Vector3f rightShoulder = new Vector3f(0.62F, -0.85F, 0.02F).lerp(new Vector3f(0.36F, -0.72F, 0.08F), aiming);
		Vector3f leftShoulder = new Vector3f(shortGun ? -0.08F : 0.14F, shortGun ? -0.85F : -0.9F, shortGun ? -0.15F : -0.4F).lerp(new Vector3f(-0.4F, -0.68F, -0.12F), aiming);
		rightShoulder.x *= side;
		leftShoulder.x *= side;
		rightShoulder.y -= equip * 0.6F;
		leftShoulder.y -= equip * 0.6F;
		Arms.arm(poseStack, collector, light, player, side > 0, rightShoulder, right);
		Arms.arm(poseStack, collector, light, player, side < 0, leftShoulder, left);
	}

	private static void rotate(PoseStack poseStack, float x, float y, float z, Matrix4f rotation) {
		poseStack.translate(x / 16, y / 16, z / 16);
		poseStack.mulPose(rotation);
		poseStack.translate(-x / 16, -y / 16, -z / 16);
	}

	/** What the action does right after a shot. */
	private static void cycle(GunShapes.Gun gun, Motion m, float sinceShot) {
		int[] timing = GunShapes.cycle(gun.action());
		float k = (sinceShot - timing[0]) / timing[1];

		if (k <= 0 || k >= 1) {
			return;
		}

		switch (gun.action()) {
			case "slide" -> m.act.x = -2.6F * pulse(k, 0, 0.3F, 0.5F, 1);
			case "bolt" -> m.act.x = -1.9F * pulse(k, 0, 0.45F, 0.5F, 1);
			case "hammer" -> m.act.x = 0.5F * pulse(k, 0, 0.2F, 0.5F, 1);
			case "pump" -> {
				float back = -4.2F * pulse(k, 0.05F, 0.45F, 0.55F, 0.95F);
				m.act.x = back;
				m.leftHand.x += back;
			}
			case "lever" -> {
				float open = pulse(k, 0.05F, 0.4F, 0.55F, 0.95F);
				m.actPitch = 38 * open;
				m.rightHand.add(0.6F * open, -2.4F * open, 0);
				m.gunPitch -= 5 * open;
			}
			case "boltaction" -> {
				float up = pulse(k, 0.08F, 0.22F, 0.78F, 0.92F);
				float back = pulse(k, 0.22F, 0.44F, 0.54F, 0.76F);
				m.actRoll = 55 * up;
				m.act.x = -3.4F * back;
				Vector3f knob = new Vector3f(gun.act().minX() + 1.0F + m.act.x, 8.8F + 2.0F * up, 11.6F);
				towards(m.rightHand, knob, pulse(k, 0, 0.12F, 0.86F, 1));
				m.gunRoll -= 9 * pulse(k, 0, 0.2F, 0.8F, 1);
			}
			default -> {
			}
		}
	}

	private static void reload(GunShapes.Gun gun, Motion m, float p) {
		float held = pulse(p, 0, 0.11F, 0.9F, 1);
		Vector3f rest = new Vector3f(m.leftHand);
		Vector3f pouch = new Vector3f(gun.gripX() + 1, -13, 1);
		GunShapes.Part mag = gun.mag();
		Vector3f magPoint = new Vector3f((mag.minX() + mag.maxX()) / 2, mag.minY() + 1.0F, 7);
		Vector3f charge = new Vector3f((gun.act().minX() + gun.act().maxX()) / 2, gun.act().maxY(), 7.5F);
		m.gunLift = held;
		m.gunPitch += 9 * held;

		switch (gun.reload()) {
			case "mag", "pistol", "top" -> {
				boolean top = gun.reload().equals("top");
				boolean pistol = gun.reload().equals("pistol");
				// A pistol magazine slides down the angle of the grip.
				Vector3f out = top ? new Vector3f(-2, 11, -3) : pistol ? new Vector3f(-4, -13, 0) : new Vector3f(2, -13, -1);
				m.gunRoll += (top ? 16 : 30) * held;
				towards(m.leftHand, magPoint, ramp(p, 0.08F, 0.18F));

				if (p < 0.38F) {
					m.mag.set(out).mul(ramp(p, 0.2F, 0.38F));
					m.leftHand.add(m.mag);
				} else if (p < 0.44F) {
					m.magShown = false;
					m.leftHand.set(magPoint).add(out).lerp(pouch, ramp(p, 0.38F, 0.44F));
				} else if (p < 0.6F) {
					m.mag.set(out).mul(1 - ramp(p, 0.46F, 0.58F) * 0.9F - ramp(p, 0.56F, 0.6F) * 0.1F);
					Vector3f carried = new Vector3f(magPoint).add(m.mag);
					m.leftHand.set(pouch).lerp(carried, ramp(p, 0.44F, 0.48F));
				} else {
					m.leftHand.set(magPoint);
					m.leftHand.y += 1.2F * pulse(p, 0.6F, 0.66F, 0.66F, 0.7F);
					towards(m.leftHand, charge, ramp(p, 0.7F, 0.79F));
					float pull = -3.0F * pulse(p, 0.79F, 0.83F, 0.85F, 0.88F);
					m.act.x += pull;
					m.leftHand.x += pull;
					towards(m.leftHand, rest, ramp(p, 0.89F, 0.98F));
				}
			}
			case "belt" -> {
				m.gunRoll += 14 * held;
				Vector3f out = new Vector3f(-2, -14, -4);
				Vector3f lid = new Vector3f(10, 13.5F, 7);
				towards(m.leftHand, lid, pulse(p, 0.03F, 0.09F, 0.12F, 0.18F));
				towards(m.leftHand, magPoint, ramp(p, 0.15F, 0.22F));

				if (p < 0.38F) {
					m.mag.set(out).mul(ramp(p, 0.24F, 0.38F));
					m.leftHand.add(m.mag);
				} else if (p < 0.55F) {
					m.magShown = p > 0.4F;
					m.mag.set(out).mul(1 - ramp(p, 0.42F, 0.53F));
					m.leftHand.set(magPoint).add(m.mag);
				} else {
					m.leftHand.set(magPoint).lerp(lid, ramp(p, 0.58F, 0.66F));
					towards(m.leftHand, charge, ramp(p, 0.78F, 0.87F));
					float pull = -3.0F * pulse(p, 0.87F, 0.9F, 0.92F, 0.95F);
					m.act.x += pull;
					m.leftHand.x += pull;
					towards(m.leftHand, rest, ramp(p, 0.94F, 1));
				}
			}
			case "shell" -> {
				m.gunRoll += 24 * held;
				m.gunPitch += 6 * held;
				Vector3f port = new Vector3f(gun.gripX() + 5, 7.0F, 7);

				for (int i = 0; i < 5; i++) {
					float at = 0.16F + i * 0.12F;

					if (p >= at - 0.09F && p < at + 0.03F) {
						float in = ramp(p, at - 0.09F, at);
						m.leftHand.set(pouch).lerp(port, in);
						m.leftHand.x += 1.5F * ramp(p, at, at + 0.03F);
						m.carried = p < at + 0.01F ? "shell" : null;
					} else if (p >= at + 0.03F && p < at + 0.04F) {
						m.leftHand.set(port);
					}
				}

				if (p >= 0.68F) {
					m.leftHand.set(port).lerp(rest, ramp(p, 0.68F, 0.78F));
					float open = pulse(p, 0.8F, 0.85F, 0.88F, 0.93F);

					if (gun.action().equals("lever")) {
						m.actPitch = 38 * open;
						m.rightHand.add(0.6F * open, -2.4F * open, 0);
					} else {
						m.act.x += -4.0F * open;

						if (gun.action().equals("pump")) {
							m.leftHand.x += -4.0F * open;
						}
					}
				}
			}
			case "clip" -> {
				m.gunRoll -= 12 * held;
				float up = pulse(p, 0.05F, 0.1F, 0.84F, 0.9F);
				float back = pulse(p, 0.12F, 0.2F, 0.74F, 0.82F);
				m.actRoll = 55 * up;
				m.act.x = -3.4F * back;
				Vector3f knob = new Vector3f(gun.act().minX() + 1.0F + m.act.x, 8.8F + 2.0F * up, 11.6F);
				towards(m.rightHand, knob, pulse(p, 0.02F, 0.07F, 0.2F, 0.3F) + pulse(p, 0.66F, 0.73F, 0.9F, 0.98F));
				Vector3f loading = new Vector3f(gun.gripX() + 6, 12.6F, 6.5F);

				if (p > 0.24F && p < 0.64F) {
					m.leftHand.set(rest).lerp(pouch, ramp(p, 0.24F, 0.3F)).lerp(loading, ramp(p, 0.32F, 0.42F));
					m.leftHand.y -= 2.2F * ramp(p, 0.5F, 0.6F);
					m.carried = p > 0.3F && p < 0.58F ? "clip" : null;
				} else if (p >= 0.64F) {
					m.leftHand.set(loading).lerp(rest, ramp(p, 0.64F, 0.74F));
				}
			}
			case "revolver" -> {
				float open = pulse(p, 0.1F, 0.18F, 0.82F, 0.86F);
				m.gunRoll -= 26 * held;
				m.gunPitch += 28 * pulse(p, 0.24F, 0.3F, 0.36F, 0.44F);
				m.mag.set(0, -1.0F * open, -3.2F * open);
				Vector3f cylinder = new Vector3f(gun.gripX() + 4, 9, 3.5F);

				if (p < 0.4F) {
					towards(m.leftHand, cylinder, ramp(p, 0.06F, 0.14F));
				} else if (p < 0.7F) {
					Vector3f behind = new Vector3f(cylinder).add(-3.5F, 0, 0);
					m.leftHand.set(cylinder).lerp(pouch, ramp(p, 0.4F, 0.45F)).lerp(behind, ramp(p, 0.47F, 0.56F));
					m.carried = p > 0.46F && p < 0.64F ? "clip" : null;
				} else {
					m.leftHand.set(cylinder).lerp(rest, ramp(p, 0.86F, 0.97F));
				}
			}
			default -> {
			}
		}
	}

	private static void flash(PoseStack poseStack, SubmitNodeCollector collector, GunShapes.Gun gun, int shots) {
		float x = gun.muzzleX() / 16;
		float y = gun.muzzleY() / 16;
		float size = (2.4F + gun.recoil() * 0.45F + (shots % 3) * 0.35F) / 16;
		float length = size * 2.6F;

		poseStack.pushPose();
		poseStack.translate(x, y, 0.5F);
		poseStack.mulPose(new Matrix4f().rotateX(shots * 1.9F));
		collector.submitCustomGeometry(poseStack, RenderTypes.eyes(FLASH), (pose, buffer) -> {
			int light = 0xF000F0;
			// A star facing the shooter, and two long tongues of flame.
			Draw.quad(pose, buffer, light, -1, 0, 0, 0, 0, 1, 1, 0.02F, -size, -size, 0.02F, size, -size, 0.02F, size, size, 0.02F, -size, size);
			Draw.quad(pose, buffer, light, 0, 0, 1, 0, 0, 1, 1, 0, -size, 0, 0, size, 0, length, size, 0, length, -size, 0);
			Draw.quad(pose, buffer, light, 0, 1, 0, 0, 0, 1, 1, 0, 0, -size, 0, 0, size, length, 0, size, length, 0, -size);
		});
		poseStack.popPose();
	}

	private GunViewModel() {
	}
}
