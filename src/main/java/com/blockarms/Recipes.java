package com.blockarms;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

/** Puts every one of the mod's recipes in the recipe book, so nobody has to guess them. */
public final class Recipes {
	public static void initialize() {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> handler.getPlayer().awardRecipes(
				server.getRecipeManager().getRecipes().stream()
						.filter(recipe -> recipe.id().identifier().getNamespace().equals(BlockArms.id("any").getNamespace()))
						.toList()));
	}

	private Recipes() {
	}
}
