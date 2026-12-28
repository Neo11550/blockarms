package com.blockarms.client.mixin;

import com.blockarms.GunItem;
import com.blockarms.ModEffects;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;

/** Makes the gun in your hands tremble while your arm is wounded. */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class GunShakeMixin {
	@Inject(method = "submitArmWithItem", at = @At("HEAD"))
	private void blockarms$startShake(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack) {
		var player = Minecraft.getInstance().player;
		poseStack.pushPose();

		if (player != null && player.hasEffect(ModEffects.ARM_WOUND) && player.getMainHandItem().getItem() instanceof GunItem) {
			double time = System.currentTimeMillis() / 1000.0;
			poseStack.translate(Math.sin(time * 41) * 0.015 + Math.sin(time * 9) * 0.02, Math.sin(time * 33) * 0.015, 0.0);
		}
	}

	@Inject(method = "submitArmWithItem", at = @At("RETURN"))
	private void blockarms$endShake(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack) {
		poseStack.popPose();
	}
}
