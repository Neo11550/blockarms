package com.blockarms.mixin;

import com.blockarms.ModEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;

/** A knocked-out player stays in the crawling pose. */
@Mixin(Player.class)
public abstract class PlayerPoseMixin {
	@Inject(method = "updatePlayerPose", at = @At("HEAD"), cancellable = true)
	private void blockarms$crawl(CallbackInfo ci) {
		Player player = (Player) (Object) this;

		if (player.hasEffect(ModEffects.KNOCKED_OUT)) {
			player.setPose(Pose.SWIMMING);
			ci.cancel();
		}
	}
}
