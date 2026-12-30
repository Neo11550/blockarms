package com.blockarms.client.mixin;

import com.blockarms.client.BrokeLook;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;

import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A broke villager loses their job clothes and hat too. */
@Mixin(VillagerProfessionLayer.class)
public abstract class BrokeClothesMixin {
	@Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;FF)V",
			at = @At("HEAD"), cancellable = true)
	private void blockarms$noClothes(CallbackInfo ci, @Local(argsOnly = true) LivingEntityRenderState state) {
		if (((FabricRenderState) state).getDataOrDefault(BrokeLook.BROKE, false)) {
			ci.cancel();
		}
	}
}
