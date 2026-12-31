package com.blockarms.client.defense;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;

import com.blockarms.client.gun.Draw;
import com.blockarms.client.gun.GunShapes;
import com.blockarms.defense.CannonEntity;
import com.blockarms.defense.DefenseEntity;
import com.blockarms.defense.TurretEntity;
import com.blockarms.defense.TurretType;

import org.joml.Matrix4f;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;

/** Draws turrets and the cannon: a fixed base with a swivelling gun on top. Barrels point along +z. */
public class DefenseRenderer<T extends DefenseEntity> extends EntityRenderer<T, DefenseRenderer.State> {
	public static class State extends EntityRenderState {
		float yaw;
		float pitch;
		boolean cannon;
		boolean hostile;
		TurretType kind;
	}

	public DefenseRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 0.5F;
	}

	/** A box in model pixels, given as two corners. */
	private static GunShapes.Box box(float x1, float y1, float z1, float x2, float y2, float z2) {
		return new GunShapes.Box(x1, y1, z1, x2, y2, z2);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(T machine, State state, float partial) {
		super.extractRenderState(machine, state, partial);
		state.yaw = machine.aimYaw();
		state.pitch = machine.aimPitch();
		state.cannon = machine instanceof CannonEntity;

		if (machine instanceof TurretEntity turret) {
			state.hostile = turret.hostile();
			state.kind = turret.kind();
		}
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.cannon) {
			cannon(state, poseStack, collector);
		} else {
			turret(state, poseStack, collector);
		}

		super.submit(state, poseStack, collector, camera);
	}

	private static void draw(State state, PoseStack poseStack, SubmitNodeCollector collector, String material, GunShapes.Box... boxes) {
		Draw.boxes(poseStack, collector, state.lightCoords, material, List.of(boxes));
	}

	private static void swivel(State state, PoseStack poseStack, float pivot) {
		poseStack.translate(0.0F, pivot, 0.0F);
		poseStack.mulPose(new Matrix4f().rotateY((float) Math.toRadians(-state.yaw)).rotateX((float) Math.toRadians(state.pitch)));
	}

	private static void turret(State state, PoseStack poseStack, SubmitNodeCollector collector) {
		String body = state.kind == TurretType.SENTRY ? "olive" : state.kind == TurretType.GATLING ? "tan" : "black";

		// Feet and post.
		draw(state, poseStack, collector, "metal", box(-7, 0, -1, 7, 1.5F, 1), box(-1, 0, -7, 1, 1.5F, 7), box(-1.5F, 1.5F, -1.5F, 1.5F, 12, 1.5F));
		draw(state, poseStack, collector, "black", box(-2.5F, 10, -2.5F, 2.5F, 12.5F, 2.5F));

		poseStack.pushPose();
		swivel(state, poseStack, TurretEntity.PIVOT);
		String lamp = state.hostile ? "red" : "yellow";

		switch (state.kind) {
			case SENTRY -> {
				draw(state, poseStack, collector, body, box(-3, -2.5F, -4, 3, 3, 3));
				draw(state, poseStack, collector, "black", box(-0.8F, -0.5F, 3, 0.8F, 1.1F, 11));
				draw(state, poseStack, collector, lamp, box(-1, 3, -1, 1, 4.2F, 1));
			}
			case GATLING -> {
				draw(state, poseStack, collector, body, box(-4, -3, -5, 4, 3.5F, 3));
				draw(state, poseStack, collector, "olive", box(4, -4, -4, 8, 1, 1));
				draw(state, poseStack, collector, "black", box(-2, 0.6F, 3, -0.7F, 1.9F, 13), box(0.7F, 0.6F, 3, 2, 1.9F, 13),
						box(-2, -1.9F, 3, -0.7F, -0.6F, 13), box(0.7F, -1.9F, 3, 2, -0.6F, 13));
				draw(state, poseStack, collector, "steel", box(-2.6F, -2.5F, 9, 2.6F, 2.5F, 10.2F));
				draw(state, poseStack, collector, lamp, box(-1, 3.5F, -2, 1, 4.7F, 0));
			}
			case SIEGE -> {
				draw(state, poseStack, collector, body, box(-6, -4, -7, 6, 4, 2), box(-7.5F, -2.5F, -5, -6, 2.5F, 0), box(6, -2.5F, -5, 7.5F, 2.5F, 0));
				draw(state, poseStack, collector, "metal", box(-2, -1.5F, 2, 2, 2.5F, 9), box(-1.1F, -0.6F, 9, 1.1F, 1.6F, 20));
				draw(state, poseStack, collector, "black", box(-2, -1.5F, 20, 2, 2.5F, 23));
				draw(state, poseStack, collector, "glass", box(2.5F, 4, -2, 5, 6, 1));
				draw(state, poseStack, collector, "silver", box(-6.2F, 3, -7.2F, 6.2F, 4.3F, -6));
				draw(state, poseStack, collector, lamp, box(-4, 4, -3, -2, 5.5F, -1));
			}
		}

		poseStack.popPose();
	}

	private static void cannon(State state, PoseStack poseStack, SubmitNodeCollector collector) {
		poseStack.pushPose();
		poseStack.mulPose(new Matrix4f().rotateY((float) Math.toRadians(-state.yaw)));

		// Two spoked wheels and a wooden carriage trailing behind.
		for (float x : new float[] {-8.5F, 6.5F}) {
			draw(state, poseStack, collector, "darkwood", box(x, 0, -4, x + 2, 2, 4), box(x, 12, -4, x + 2, 14, 4),
					box(x, 3, -7, x + 2, 11, -5), box(x, 3, 5, x + 2, 11, 7), box(x, 1, -6, x + 2, 4, -3), box(x, 1, 3, x + 2, 4, 6),
					box(x, 10, -6, x + 2, 13, -3), box(x, 10, 3, x + 2, 13, 6), box(x + 0.5F, 6, -5, x + 1.5F, 8, 5), box(x + 0.5F, 2, -1, x + 1.5F, 12, 1));
			draw(state, poseStack, collector, "metal", box(x - 0.3F, 5.5F, -1.5F, x + 2.3F, 8.5F, 1.5F));
		}

		draw(state, poseStack, collector, "wood", box(-6.5F, 5, -5, 6.5F, 8, 4), box(-3, 0, -15, 3, 3, -8), box(-3, 2, -10, 3, 6, -4));
		poseStack.popPose();

		poseStack.pushPose();
		swivel(state, poseStack, CannonEntity.PIVOT);
		draw(state, poseStack, collector, "black", box(-4, -4, -9, 4, 4, 2), box(-3.2F, -3.2F, 2, 3.2F, 3.2F, 17), box(-1.5F, -1.5F, -11.5F, 1.5F, 1.5F, -9));
		draw(state, poseStack, collector, "metal", box(-4.4F, -4.4F, -6, 4.4F, 4.4F, -4.5F), box(-3.8F, -3.8F, 15, 3.8F, 3.8F, 17.5F),
				box(-3.6F, -3.6F, 6, 3.6F, 3.6F, 7.2F));
		draw(state, poseStack, collector, "void", box(-2, -2, 17.5F, 2, 2, 17.7F));
		poseStack.popPose();
	}
}
