package com.blockarms.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** The worn SCRAMBLE helmet, built from 3D boxes that follow the head. */
class ScrambleHelmetRenderer implements ArmorRenderer {
	@Override
	public void render(PoseStack poseStack, SubmitNodeCollector collector, ItemStack stack, HumanoidRenderState state,
			EquipmentSlot slot, int light, HumanoidModel<HumanoidRenderState> contextModel) {
		if (slot != EquipmentSlot.HEAD) {
			return;
		}

		poseStack.pushPose();
		contextModel.head.translateAndRotate(poseStack);
		Boxes.box(poseStack, collector, light, 0xFF3A4048, -4.70F, -9.00F, -4.60F, 4.70F, -7.40F, 4.70F);
		Boxes.box(poseStack, collector, light, 0xFF3A4048, -4.70F, -7.40F, 2.60F, 4.70F, -0.60F, 4.70F);
		Boxes.box(poseStack, collector, light, 0xFF3A4048, -4.90F, -7.40F, -2.00F, -4.10F, -1.00F, 2.60F);
		Boxes.box(poseStack, collector, light, 0xFF3A4048, 4.10F, -7.40F, -2.00F, 4.90F, -1.00F, 2.60F);
		Boxes.box(poseStack, collector, light, 0xFF565E69, -4.90F, -7.60F, -5.00F, 4.90F, -6.20F, -4.00F);
		Boxes.box(poseStack, collector, light, 0xFF565E69, -1.20F, -9.80F, -4.00F, 1.20F, -9.00F, 4.20F);
		Boxes.box(poseStack, collector, light, 0xFF23272D, -0.50F, -10.30F, -2.50F, 0.50F, -9.80F, 3.00F);
		Boxes.box(poseStack, collector, light, 0xFF565E69, -3.00F, -5.80F, 4.70F, 3.00F, -2.20F, 5.40F);
		Boxes.box(poseStack, collector, light, 0xFF050607, -4.50F, -6.20F, -6.00F, 4.50F, -2.60F, -4.00F);
		Boxes.box(poseStack, collector, light, 0xFF0C1620, -3.60F, -5.50F, -6.25F, -0.60F, -3.30F, -6.00F);
		Boxes.box(poseStack, collector, light, 0xFF0C1620, 0.60F, -5.50F, -6.25F, 3.60F, -3.30F, -6.00F);
		Boxes.box(poseStack, collector, light, 0xFF565E69, -0.60F, -5.60F, -6.30F, 0.60F, -3.20F, -6.00F);
		Boxes.box(poseStack, collector, Boxes.FULL_BRIGHT, 0xFFFFD83D, -4.30F, -6.20F, -6.15F, 4.30F, -5.95F, -6.00F);
		Boxes.box(poseStack, collector, Boxes.FULL_BRIGHT, 0xFFFFD83D, -4.30F, -2.85F, -6.15F, 4.30F, -2.60F, -6.00F);
		Boxes.box(poseStack, collector, light, 0xFF23272D, -6.00F, -6.00F, -3.60F, -4.50F, -2.40F, 0.40F);
		Boxes.box(poseStack, collector, Boxes.FULL_BRIGHT, 0xFFFFD83D, -6.30F, -4.60F, -2.60F, -6.00F, -3.80F, -1.80F);
		Boxes.box(poseStack, collector, light, 0xFF565E69, -5.40F, -2.40F, -2.60F, -4.60F, -0.20F, -1.00F);
		Boxes.box(poseStack, collector, light, 0xFF23272D, -4.80F, -2.40F, -5.00F, -2.60F, -0.20F, -3.60F);
		Boxes.box(poseStack, collector, light, 0xFF23272D, 4.50F, -6.00F, -3.60F, 6.00F, -2.40F, 0.40F);
		Boxes.box(poseStack, collector, Boxes.FULL_BRIGHT, 0xFFFFD83D, 6.00F, -4.60F, -2.60F, 6.30F, -3.80F, -1.80F);
		Boxes.box(poseStack, collector, light, 0xFF565E69, 4.60F, -2.40F, -2.60F, 5.40F, -0.20F, -1.00F);
		Boxes.box(poseStack, collector, light, 0xFF23272D, 2.60F, -2.40F, -5.00F, 4.80F, -0.20F, -3.60F);
		Boxes.box(poseStack, collector, light, 0xFF23272D, -2.60F, -2.20F, -5.60F, 2.60F, 0.60F, -4.00F);
		Boxes.box(poseStack, collector, light, 0xFF050607, -1.80F, -1.60F, -5.85F, 1.80F, 0.00F, -5.60F);
		Boxes.box(poseStack, collector, light, 0xFF565E69, -1.40F, -1.20F, -6.00F, 1.40F, -1.00F, -5.85F);
		Boxes.box(poseStack, collector, light, 0xFF565E69, -1.40F, -0.60F, -6.00F, 1.40F, -0.40F, -5.85F);
		Boxes.box(poseStack, collector, light, 0xFF23272D, 4.60F, -11.60F, 0.80F, 5.20F, -6.00F, 1.40F);
		Boxes.box(poseStack, collector, Boxes.FULL_BRIGHT, 0xFFFFD83D, 4.50F, -12.20F, 0.70F, 5.30F, -11.60F, 1.50F);
		Boxes.box(poseStack, collector, light, 0xFF23272D, -4.75F, -7.40F, -4.60F, -4.05F, -2.20F, -2.00F);
		Boxes.box(poseStack, collector, light, 0xFF23272D, 4.05F, -7.40F, -4.60F, 4.75F, -2.20F, -2.00F);
		Boxes.box(poseStack, collector, light, 0xFF3A4048, -4.70F, -2.40F, -1.20F, -4.05F, -0.40F, 2.80F);
		Boxes.box(poseStack, collector, light, 0xFF3A4048, 4.05F, -2.40F, -1.20F, 4.70F, -0.40F, 2.80F);
		poseStack.popPose();
	}

	@Override
	public boolean shouldRenderDefaultHeadItem(LivingEntity entity, ItemStack stack) {
		return false;
	}
}
