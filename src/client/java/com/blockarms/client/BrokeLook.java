package com.blockarms.client;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

/** Whether the villager being drawn has been robbed. */
public final class BrokeLook {
	public static final RenderStateDataKey<Boolean> BROKE = RenderStateDataKey.create(() -> "blockarms broke villager");

	private BrokeLook() {
	}
}
