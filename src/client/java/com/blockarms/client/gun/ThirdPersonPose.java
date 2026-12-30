package com.blockarms.client.gun;

import com.blockarms.GunItem;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;

/** How a gun is held, seen from outside. */
public final class ThirdPersonPose {
	private static final RenderStateDataKey<Float> RELOAD = RenderStateDataKey.create();

	public static void extract(LivingEntity entity, ArmedEntityRenderState state, float partial) {
		state.setData(RELOAD, GunAnim.reloadProgress(entity.getId(), partial));
	}

	public static void apply(HumanoidRenderState state, GunItem item, ModelPart head, ModelPart rightArm, ModelPart leftArm) {
		GunShapes.Gun gun = GunShapes.get(item.gunName());

		if (gun == null || state.hasPose(Pose.SWIMMING)) {
			return;
		}

		boolean rightHanded = state.mainArm == HumanoidArm.RIGHT;
		float side = rightHanded ? 1 : -1;
		ModelPart trigger = rightHanded ? rightArm : leftArm;
		ModelPart support = rightHanded ? leftArm : rightArm;
		boolean shortGun = gun.isShort();

		trigger.xRot = -Mth.HALF_PI + head.xRot + 0.14F;
		trigger.yRot = head.yRot - (shortGun ? 0.22F : 0.33F) * side;
		trigger.zRot = 0;
		support.xRot = -Mth.HALF_PI + head.xRot + (shortGun ? 0.14F : 0.2F);
		support.yRot = head.yRot + (shortGun ? 0.45F : 0.6F) * side;
		support.zRot = 0;

		Float reload = state.getData(RELOAD);

		if (reload != null && reload >= 0) {
			// Gun comes down and across while the free hand works the magazine.
			float held = Math.min(1, Math.min(reload * 8, (1 - reload) * 8));
			trigger.xRot = Mth.lerp(held, trigger.xRot, -0.85F);
			support.xRot = Mth.lerp(held, support.xRot, -0.95F + Mth.sin(reload * Mth.TWO_PI * 3) * 0.3F);
			support.yRot = Mth.lerp(held, support.yRot, 0.5F * side);
		}
	}

	private ThirdPersonPose() {
	}
}
