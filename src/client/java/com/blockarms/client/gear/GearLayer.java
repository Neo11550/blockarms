package com.blockarms.client.gear;

import com.mojang.blaze3d.vertex.PoseStack;

import com.blockarms.gear.AttachmentItem;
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

		for (ItemStack host : new ItemStack[] {state.headEquipment, state.chestEquipment, state.legsEquipment, state.feetEquipment}) {
			if (!host.isEmpty()) {
				// The mod's own pieces are drawn close to the body; other armour is bulkier.
				boolean over = !(host.getItem() instanceof AttachmentItem);

				for (ItemStack addon : Gear.attached(host)) {
					GearModels.draw(addon.getItem(), host, getParentModel(), poseStack, collector, light, over);
				}
			}
		}
	}
}
