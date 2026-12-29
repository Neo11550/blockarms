package com.blockarms.client.gear;

import com.mojang.blaze3d.vertex.PoseStack;

import com.blockarms.gear.Gear;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.item.ItemStack;

/** Gear strapped onto other armour. */
class GearLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {
	GearLayer(RenderLayerParent<S, M> parent) {
		super(parent);
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
		if (state.isInvisible) {
			return;
		}

		for (ItemStack host : new ItemStack[] {state.headEquipment, state.chestEquipment}) {
			if (!host.isEmpty()) {
				for (ItemStack addon : Gear.attached(host)) {
					GearModels.draw(addon.getItem(), host, getParentModel(), poseStack, collector, light);
				}
			}
		}
	}
}
