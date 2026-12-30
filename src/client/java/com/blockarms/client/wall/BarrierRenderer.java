package com.blockarms.client.wall;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;

import com.blockarms.client.gun.Draw;
import com.blockarms.client.gun.GunShapes;
import com.blockarms.wall.BarrierEntity;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;

/** A bolted steel barrier with a viewing slit and hazard stripes, rising out of the ground. */
public class BarrierRenderer extends EntityRenderer<BarrierEntity, BarrierRenderer.State> {
	public static class State extends EntityRenderState {
		boolean alongX;
		float damage;
		float age;
	}

	/** Boxes in model pixels, the wall running along x and centred on the origin. */
	private static final List<String> MATERIALS = List.of("steel", "black", "metal", "brass", "silver");
	private static final List<List<GunShapes.Box>> BOXES = build();

	public BarrierRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 0.0F;
	}

	private static void add(List<List<GunShapes.Box>> boxes, String material, float x1, float y1, float z1, float x2, float y2, float z2) {
		boxes.get(MATERIALS.indexOf(material)).add(new GunShapes.Box(x1, y1, z1, x2, y2, z2));
	}

	private static List<List<GunShapes.Box>> build() {
		List<List<GunShapes.Box>> boxes = new ArrayList<>();

		for (int i = 0; i < MATERIALS.size(); i++) {
			boxes.add(new ArrayList<>());
		}

		// Three armour plates, a slit cut across the middle one at eye height.
		for (int i = 0; i < 3; i++) {
			float x = -24 + i * 16;

			if (i == 1) {
				add(boxes, "steel", x + 0.5F, 2, -2, x + 15.5F, 24, 2);
				add(boxes, "steel", x + 0.5F, 27, -2, x + 15.5F, 39, 2);
				add(boxes, "steel", x + 0.5F, 24, -2, x + 3, 27, 2);
				add(boxes, "steel", x + 13, 24, -2, x + 15.5F, 27, 2);
				add(boxes, "black", x + 3, 23.2F, -2.6F, x + 13, 24, 2.6F);
				add(boxes, "black", x + 3, 27, -2.6F, x + 13, 27.8F, 2.6F);
			} else {
				add(boxes, "steel", x + 0.5F, 2, -2, x + 15.5F, 39, 2);
			}

			// Raised ribs and corner bolts on both faces.
			for (int side = -1; side <= 1; side += 2) {
				float z1 = side > 0 ? 2 : -2.6F;
				add(boxes, "metal", x + 2, 6, z1, x + 14, 7.5F, z1 + 0.6F);
				add(boxes, "metal", x + 2, 33, z1, x + 14, 34.5F, z1 + 0.6F);

				for (float bx : new float[] {x + 1.6F, x + 12.9F}) {
					for (float by : new float[] {3.5F, 36}) {
						add(boxes, "silver", bx, by, z1, bx + 1.5F, by + 1.5F, z1 + 0.6F);
					}
				}
			}
		}

		// Posts between and beside the plates, feet, and a striped top rail.
		for (float x : new float[] {-24.0F, -8.75F, 7.25F, 22.5F}) {
			add(boxes, "black", x, 0, -3, x + 1.5F, 40, 3);
			add(boxes, "metal", x - 0.5F, 0, -7, x + 2, 2, 7);
		}

		for (int i = 0; i < 12; i++) {
			float x = -24 + i * 4;
			add(boxes, i % 2 == 0 ? "brass" : "black", x, 39, -2.4F, x + 4, 40, 2.4F);
		}

		return boxes;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(BarrierEntity wall, State state, float partial) {
		super.extractRenderState(wall, state, partial);
		state.alongX = wall.alongX();
		state.damage = 1.0F - wall.health() / BarrierEntity.MAX_HEALTH;
		state.age = wall.tickCount + partial;
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		poseStack.pushPose();
		// Rise out of the ground over the first few ticks.
		float up = Math.min(1.0F, state.age / 6.0F);
		poseStack.scale(1.0F, 0.15F + 0.85F * up, 1.0F);

		if (!state.alongX) {
			poseStack.mulPose(new org.joml.Matrix4f().rotateY((float) (Math.PI / 2)));
		}

		for (int i = 0; i < MATERIALS.size(); i++) {
			Draw.boxes(poseStack, collector, state.lightCoords, MATERIALS.get(i), BOXES.get(i));
		}

		// Battle scars show how close it is to giving way.
		List<GunShapes.Box> scars = new ArrayList<>();

		for (int i = 0; i < (int) (state.damage * 14); i++) {
			float x = -21 + (i * 17) % 42;
			float y = 5 + (i * 11) % 31;
			scars.add(new GunShapes.Box(x, y, -2.75F, x + 1.2F, y + 3.5F, 2.75F));
			scars.add(new GunShapes.Box(x - 1.5F, y + 1.5F, -2.75F, x + 2.5F, y + 2.3F, 2.75F));
		}

		if (!scars.isEmpty()) {
			Draw.boxes(poseStack, collector, state.lightCoords, "black", scars);
		}

		poseStack.popPose();
		super.submit(state, poseStack, collector, camera);
	}
}
