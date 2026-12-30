package com.blockarms.client.mixin;

import com.blockarms.GunItem;
import com.blockarms.client.gun.ThirdPersonPose;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

/** Anyone holding a gun, player or mob, holds it up with both arms. */
@Mixin(HumanoidModel.class)
public abstract class GunPoseMixin {
	@Shadow
	@Final
	public ModelPart head;
	@Shadow
	@Final
	public ModelPart rightArm;
	@Shadow
	@Final
	public ModelPart leftArm;

	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
	private void blockarms$holdGun(HumanoidRenderState state, CallbackInfo ci) {
		if (state.getMainHandItemStack().getItem() instanceof GunItem gun) {
			ThirdPersonPose.apply(state, gun, this.head, this.rightArm, this.leftArm);
		}
	}
}
