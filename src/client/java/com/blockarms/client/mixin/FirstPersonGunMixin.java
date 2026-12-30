package com.blockarms.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;

import com.blockarms.GunItem;
import com.blockarms.client.gun.GunViewModel;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/** Draws guns held in two hands instead of the usual one-handed item. */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonGunMixin {
	@Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
	private void blockarms$gun(PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState handsState, float first,
			float second, InteractionHand hand, float attack, ItemStack stack, float equip, PoseStack poseStack,
			SubmitNodeCollector collector, int light, CallbackInfo ci) {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;

		if (player == null || player.isInvisible() || player.isScoping()) {
			return;
		}

		if (hand == InteractionHand.MAIN_HAND && stack.getItem() instanceof GunItem) {
			float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
			GunViewModel.render(poseStack, collector, light, player, stack, partial, equip);
			ci.cancel();
		} else if (hand == InteractionHand.OFF_HAND && player.getMainHandItem().getItem() instanceof GunItem) {
			ci.cancel(); // both hands are busy with the gun
		}
	}
}
