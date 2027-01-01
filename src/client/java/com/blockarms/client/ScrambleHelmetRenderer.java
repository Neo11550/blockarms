package com.blockarms.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** The worn SCRAMBLE helmet, built from 3D boxes that follow the head. */
public class ScrambleHelmetRenderer implements ArmorRenderer {
	@Override
	public void render(PoseStack poseStack, SubmitNodeCollector collector, ItemStack stack, HumanoidRenderState state,
			EquipmentSlot slot, int light, HumanoidModel<HumanoidRenderState> contextModel) {
		if (slot != EquipmentSlot.HEAD) {
			return;
		}

		draw(poseStack, collector, light, contextModel.head, 1.0F);
	}

	/** The helmet on a head; {@code grow} above 1 fits it over another helmet. */
	public static void draw(PoseStack poseStack, SubmitNodeCollector collector, int light, ModelPart head, float grow) {
		poseStack.pushPose();
		head.translateAndRotate(poseStack);
		// Grown about the middle of the head, not the neck.
		poseStack.translate(0.0F, -0.25F, 0.0F);
		poseStack.scale(grow, grow, grow);
		poseStack.translate(0.0F, 0.25F, 0.0F);
		Boxes.box(poseStack, collector, light, 0xFF111215, -4.70F, -9.00F, -4.60F, 4.70F, -7.40F, 4.70F);
		Boxes.box(poseStack, collector, light, 0xFF111215, -4.70F, -7.40F, 2.60F, 4.70F, -0.60F, 4.70F);
		Boxes.box(poseStack, collector, light, 0xFF111215, 4.10F, -7.40F, -2.00F, 4.90F, -1.00F, 2.60F);
		Boxes.box(poseStack, collector, light, 0xFF111215, -4.90F, -7.40F, -2.00F, -4.10F, -1.00F, 2.60F);
		Boxes.box(poseStack, collector, light, 0xFF090A0C, 4.05F, -7.40F, -4.60F, 4.75F, -2.20F, -2.00F);
		Boxes.box(poseStack, collector, light, 0xFF090A0C, -4.75F, -7.40F, -4.60F, -4.05F, -2.20F, -2.00F);
		Boxes.box(poseStack, collector, light, 0xFF111215, 4.05F, -2.40F, -1.20F, 4.70F, -0.40F, 2.80F);
		Boxes.box(poseStack, collector, light, 0xFF111215, -4.70F, -2.40F, -1.20F, -4.05F, -0.40F, 2.80F);
		Boxes.box(poseStack, collector, light, 0xFF1F2126, -4.90F, -7.60F, -5.20F, 4.90F, -6.20F, -4.00F);
		Boxes.box(poseStack, collector, light, 0xFF3A3E46, -4.90F, -6.35F, -5.30F, 4.90F, -6.15F, -5.00F);
		Boxes.box(poseStack, collector, light, 0xFF1F2126, 2.20F, -9.45F, -4.40F, 3.00F, -9.00F, 3.60F);
		Boxes.box(poseStack, collector, light, 0xFF1F2126, -3.00F, -9.45F, -4.40F, -2.20F, -9.00F, 3.60F);
		Boxes.box(poseStack, collector, light, 0xFF1F2126, -1.20F, -9.80F, -4.20F, 1.20F, -9.00F, 4.20F);
		Boxes.box(poseStack, collector, light, 0xFF090A0C, -0.50F, -10.40F, -2.80F, 0.50F, -9.80F, 3.40F);
		Boxes.box(poseStack, collector, light, 0xFF3A3E46, -0.20F, -10.55F, -2.40F, 0.20F, -10.40F, 3.00F);
		Boxes.box(poseStack, collector, light, 0xFF1F2126, -3.00F, -5.80F, 4.70F, 3.00F, -2.20F, 5.40F);
		Boxes.box(poseStack, collector, light, 0xFF3A3E46, -2.20F, -4.20F, 5.40F, 2.20F, -3.80F, 5.55F);
		Boxes.box(poseStack, collector, light, 0xFF030304, -4.50F, -6.20F, -6.00F, 4.50F, -2.60F, -4.00F);
		Boxes.box(poseStack, collector, light, 0xFF0A0D12, -4.00F, -5.80F, -6.15F, 4.00F, -3.00F, -6.00F);
		Boxes.box(poseStack, collector, light, 0xFF3A3E46, -3.40F, -4.10F, -6.18F, -2.85F, -3.65F, -6.15F);
		Boxes.box(poseStack, collector, light, 0xFF3A3E46, -2.85F, -4.55F, -6.18F, -2.30F, -4.10F, -6.15F);
		Boxes.box(poseStack, collector, light, 0xFF3A3E46, -2.30F, -5.00F, -6.18F, -1.75F, -4.55F, -6.15F);
		Boxes.box(poseStack, collector, light, 0xFF3A3E46, -1.75F, -5.45F, -6.18F, -1.20F, -5.00F, -6.15F);
		Boxes.box(poseStack, collector, light, 0xFF1F2126, -4.60F, -2.75F, -6.20F, 4.60F, -2.45F, -5.60F);
		Boxes.box(poseStack, collector, light, 0xFF090A0C, 4.50F, -6.00F, -3.60F, 6.00F, -2.40F, 0.40F);
		Boxes.box(poseStack, collector, light, 0xFF090A0C, -6.00F, -6.00F, -3.60F, -4.50F, -2.40F, 0.40F);
		Boxes.box(poseStack, collector, light, 0xFF1F2126, 6.00F, -5.40F, -2.80F, 6.35F, -3.00F, -0.40F);
		Boxes.box(poseStack, collector, light, 0xFF1F2126, -6.35F, -5.40F, -2.80F, -6.00F, -3.00F, -0.40F);
		Boxes.box(poseStack, collector, light, 0xFF3A3E46, 6.35F, -4.60F, -2.00F, 6.50F, -3.80F, -1.20F);
		Boxes.box(poseStack, collector, light, 0xFF3A3E46, -6.50F, -4.60F, -2.00F, -6.35F, -3.80F, -1.20F);
		Boxes.box(poseStack, collector, light, 0xFF1F2126, 4.60F, -2.40F, -2.60F, 5.40F, -0.20F, -1.00F);
		Boxes.box(poseStack, collector, light, 0xFF1F2126, -5.40F, -2.40F, -2.60F, -4.60F, -0.20F, -1.00F);
		Boxes.box(poseStack, collector, light, 0xFF090A0C, 2.60F, -2.40F, -5.00F, 4.80F, -0.20F, -3.60F);
		Boxes.box(poseStack, collector, light, 0xFF090A0C, -4.80F, -2.40F, -5.00F, -2.60F, -0.20F, -3.60F);
		Boxes.box(poseStack, collector, light, 0xFF090A0C, -2.60F, -2.20F, -5.60F, 2.60F, 0.60F, -4.00F);
		Boxes.box(poseStack, collector, light, 0xFF030304, -1.80F, -1.60F, -5.85F, 1.80F, 0.00F, -5.60F);
		Boxes.box(poseStack, collector, light, 0xFF1F2126, -1.40F, -1.30F, -6.00F, 1.40F, -1.10F, -5.85F);
		Boxes.box(poseStack, collector, light, 0xFF1F2126, -1.40F, -0.90F, -6.00F, 1.40F, -0.70F, -5.85F);
		Boxes.box(poseStack, collector, light, 0xFF1F2126, -1.40F, -0.50F, -6.00F, 1.40F, -0.30F, -5.85F);
		Boxes.box(poseStack, collector, light, 0xFF1F2126, -3.00F, 0.20F, -5.40F, 3.00F, 0.70F, -4.20F);
		Boxes.box(poseStack, collector, light, 0xFF090A0C, 4.60F, -11.60F, 0.80F, 5.20F, -6.00F, 1.40F);
		Boxes.box(poseStack, collector, light, 0xFF3A3E46, 4.50F, -12.20F, 0.70F, 5.30F, -11.60F, 1.50F);
		poseStack.popPose();
	}

	@Override
	public boolean shouldRenderDefaultHeadItem(LivingEntity entity, ItemStack stack) {
		return false;
	}
}
