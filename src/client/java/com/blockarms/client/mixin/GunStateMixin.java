package com.blockarms.client.mixin;

import com.blockarms.client.gun.ThirdPersonPose;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.entity.LivingEntity;

/** Carries "is this one reloading?" over to the model. */
@Mixin(ArmedEntityRenderState.class)
public abstract class GunStateMixin {
	@Inject(method = "extractArmedEntityRenderState", at = @At("TAIL"))
	private static void blockarms$extract(LivingEntity entity, ArmedEntityRenderState state, ItemModelResolver resolver,
			float partial, CallbackInfo ci) {
		ThirdPersonPose.extract(entity, state, partial);
	}
}
