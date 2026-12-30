package com.blockarms.client.play;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;

import com.blockarms.client.gun.Draw;
import com.blockarms.client.gun.GunShapes;
import com.blockarms.play.TargetEntity;

import org.joml.Matrix4f;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;

/** Red and white rings on a wooden post. */
public class TargetRenderer extends EntityRenderer<TargetEntity, TargetRenderer.State> {
	public static class State extends EntityRenderState {
		float facing;
	}

	public TargetRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 0.3F;
	}

	/** A round disc made of thin strips, in model pixels, facing +z. */
	private static List<GunShapes.Box> disc(float radius, float front) {
		List<GunShapes.Box> strips = new ArrayList<>();
		float middle = TargetEntity.CENTRE * 16;

		for (float y = -radius; y < radius - 0.01F; y += 0.5F) {
			float half = (float) Math.sqrt(Math.max(0, radius * radius - (y + 0.25F) * (y + 0.25F)));
			strips.add(new GunShapes.Box(-half, middle + y, -1, half, middle + y + 0.5F, front));
		}

		return strips;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(TargetEntity target, State state, float partial) {
		super.extractRenderState(target, state, partial);
		state.facing = target.facing();
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		poseStack.pushPose();
		poseStack.mulPose(new Matrix4f().rotateY((float) Math.toRadians(-state.facing)));

		Draw.boxes(poseStack, collector, state.lightCoords, "wood", List.of(
				new GunShapes.Box(-1, 0, -1, 1, 16, 0.5F),
				new GunShapes.Box(-5, 0, -4, 5, 1.2F, 3)));

		// Each ring sits a hair in front of the one outside it.
		float outer = TargetEntity.RADIUS * 16;
		String[] colours = {"silver", "red", "silver", "red", "brass"};

		for (int i = 0; i < colours.length; i++) {
			float radius = i == colours.length - 1 ? 1.2F : outer * (1 - i * 0.22F);
			Draw.boxes(poseStack, collector, state.lightCoords, colours[i], disc(radius, 0.6F + i * 0.08F));
		}

		poseStack.popPose();
		super.submit(state, poseStack, collector, camera);
	}
}
