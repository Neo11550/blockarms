package com.blockarms.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Pose;

/** Lays a knocked-out mob face down. Players already have their own crawl animation. */
@Mixin(LivingEntityRenderer.class)
public abstract class LyingMobMixin {
	@Inject(method = "setupRotations", at = @At("TAIL"))
	private void blockarms$lieDown(CallbackInfo ci, @Local(argsOnly = true) LivingEntityRenderState state,
			@Local(argsOnly = true) PoseStack poseStack) {
		if (state.hasPose(Pose.SWIMMING) && !(state instanceof AvatarRenderState) && !state.isInWater) {
			poseStack.translate(0.0F, 0.25F, state.boundingBoxHeight * 0.5F);
			poseStack.mulPose(new Matrix4f().rotateX((float) (-Math.PI / 2)));
		}
	}
}
