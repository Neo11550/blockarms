package com.blockarms.client.explosive;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;

import com.blockarms.client.gun.Draw;
import com.blockarms.client.gun.GunShapes;
import com.blockarms.explosive.LandmineEntity;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;

/** A squat round mine with a pressure plate and a light that blinks once it is armed. */
public class LandmineRenderer extends EntityRenderer<LandmineEntity, LandmineRenderer.State> {
	public static class State extends EntityRenderState {
		boolean armed;
	}

	public LandmineRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 0.3F;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(LandmineEntity mine, State state, float partial) {
		super.extractRenderState(mine, state, partial);
		state.armed = mine.armed();
	}

	private static GunShapes.Box box(float x1, float y1, float z1, float x2, float y2, float z2) {
		return new GunShapes.Box(x1, y1, z1, x2, y2, z2);
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		Draw.boxes(poseStack, collector, state.lightCoords, "olive",
				List.of(box(-5, 0, -3.5F, 5, 1.6F, 3.5F), box(-3.5F, 0, -5, 3.5F, 1.6F, 5)));
		Draw.boxes(poseStack, collector, state.lightCoords, "black", List.of(box(-2.8F, 1.6F, -2.8F, 2.8F, 2.2F, 2.8F)));
		Draw.boxes(poseStack, collector, state.lightCoords, "metal", List.of(box(-1.4F, 2.2F, -1.4F, 1.4F, 2.8F, 1.4F),
				box(-5.4F, 0, -0.6F, -5, 1.2F, 0.6F), box(5, 0, -0.6F, 5.4F, 1.2F, 0.6F)));

		if (state.armed && (int) (state.ageInTicks / 10) % 2 == 0) {
			Draw.boxes(poseStack, collector, 0xF000F0, "red", List.of(box(-0.6F, 2.8F, -0.6F, 0.6F, 3.3F, 0.6F)));
		}

		super.submit(state, poseStack, collector, camera);
	}
}
