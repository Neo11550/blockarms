package com.blockarms.client.mixin;

import com.blockarms.BlockArms;
import com.blockarms.Robbery;
import com.blockarms.client.BrokeLook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;

import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.npc.villager.Villager;

/** Swaps in the ragged texture for a villager who has just been robbed. */
@Mixin(VillagerRenderer.class)
public abstract class BrokeVillagerMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/npc/villager/Villager;Lnet/minecraft/client/renderer/entity/state/VillagerRenderState;F)V", at = @At("TAIL"))
	private void blockarms$noteBroke(Villager villager, VillagerRenderState state, float partial, CallbackInfo ci) {
		((FabricRenderState) state).setData(BrokeLook.BROKE, Robbery.isBroke(villager));
	}

	@Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/VillagerRenderState;)Lnet/minecraft/resources/Identifier;", at = @At("HEAD"), cancellable = true)
	private void blockarms$brokeTexture(VillagerRenderState state, CallbackInfoReturnable<Identifier> cir) {
		if (((FabricRenderState) state).getDataOrDefault(BrokeLook.BROKE, false)) {
			cir.setReturnValue(BlockArms.id("textures/entity/broke_villager.png"));
		}
	}
}
